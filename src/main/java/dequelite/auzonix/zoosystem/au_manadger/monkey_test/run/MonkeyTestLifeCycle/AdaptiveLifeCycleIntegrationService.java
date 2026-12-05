package dequelite.auzonix.zoosystem.au_manadger.monkey_test.run.MonkeyTestLifeCycle;

import com.microsoft.playwright.Page;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AnalyzeBrowserDiscoveryService;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.CompareAnalyzedPagesService;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.dto.ComparedPagesDto;
import dequelite.auzonix.zoosystem.app_analyzer.dto.AnalyzedAppIdeaDto;
import dequelite.auzonix.zoosystem.app_analyzer.dto.AnalyzedAppPageDto;
import dequelite.auzonix.zoosystem.app_analyzer.dto.PageDto;
import dequelite.auzonix.zoosystem.app_analyzer.dto.Role;
import dequelite.auzonix.zoosystem.au_manadger.au_types.dto.AuTypeDto;
import dequelite.auzonix.zoosystem.au_manadger.monkey_test.run.MonkeyTestState;
import dequelite.auzonix.zoosystem.au_manadger.monkey_test.run.RunMonkeyTestService;
import dequelite.auzonix.zoosystem.au_manadger.monkey_test.run.dto.DecidedScenarioDto;
import dequelite.auzonix.zoosystem.au_manadger.monkey_test.run.dto.MonkeyTestSpec;
import dequelite.auzonix.zoosystem.browser_manadger.dto.BrowserSettings;
import dequelite.auzonix.zoosystem.event.disparcher.EventDispatcher;
import dequelite.auzonix.zoosystem.event.dto.SystemEventDto;
import dequelite.auzonix.zoosystem.scenario_manadger.dto.ChSIntermediateStepDto;
import dequelite.auzonix.zoosystem.scenario_manadger.dto.ChSStepDto;
import dequelite.auzonix.zoosystem.scenario_manadger.dto.ChaosScenarioDto;
import dequelite.auzonix.zoosystem.scenario_manadger.generating.GenerateScenarioIntermediateStepService;
import dequelite.auzonix.zoosystem.test_action_collector.dto.MonkeyTestActionDto;
import dequelite.auzonix.zoosystem.test_action_collector.dto.TestActionType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class AdaptiveLifeCycleIntegrationService {
    private final EventDispatcher eventDispatcher;

    private final AnalyzeBrowserDiscoveryService analyzeBrowserDiscoveryService;
    private final CompareAnalyzedPagesService compareAnalyzedPagesService;
    private final GenerateScenarioIntermediateStepService generateScenarioIntermediateStepService;

    public AnalyzedAppPageDto applyNextStep(
            DecidedScenarioDto decidedScenarioDto,
            List<ChSStepDto> stepsToExecute,
            List<ChSStepDto> executedSteps
    ) {

        AnalyzedAppPageDto newAnalyzedPage = decidedScenarioDto.analyzedAppPage();
        AnalyzedAppPageDto currentPageAnalyze = new AnalyzedAppPageDto(
                newAnalyzedPage.metadata(),
                newAnalyzedPage.elementsCount(),
                newAnalyzedPage.elementsCountByRoles(),
                newAnalyzedPage.elements()
        );

        if(decidedScenarioDto.chSIntermediateStep().cutScenario()) {
            stepsToExecute.clear();
            stepsToExecute.addAll(executedSteps);
            stepsToExecute.add(decidedScenarioDto.chSIntermediateStep().step());
        } else {
            int insertIndex = executedSteps.size();

            ChSStepDto newStep = decidedScenarioDto.chSIntermediateStep().step();

            stepsToExecute.add(insertIndex, newStep);

            for (int j = insertIndex; j < stepsToExecute.size(); j++) {
                ChSStepDto oldStep = stepsToExecute.get(j);

                stepsToExecute.set(
                        j,
                        new ChSStepDto(
                                j + 1,
                                oldStep.purpose(),
                                oldStep.action(),
                                oldStep.fillValue(),
                                oldStep.targetElement()
                        )
                );
            }
        }

        return currentPageAnalyze;
    }

    public Optional<DecidedScenarioDto> decideNextStep(
            MonkeyTestSpec spec,
            MonkeyTestState state,
            Page page
    ) {
        publishEvent(new MonkeyTestActionDto(
                "INFO [SCENARIO]  DECIDING NEXT STEP id=%s step=%d"
                        .formatted(
                                spec.scenario().id(),
                                state.getCurrentStepNumber().get()
                        ),
                spec.testId(),
                TestActionType.DECIDING_NEXT_STEP,
                spec.scenario().id(),
                state.getCurrentStepNumber().get()
        ));

        AnalyzedAppPageDto newAnalyzedPage =
                this.analyzeBrowserDiscoveryService.analyzePage(
                        page,
                        spec.pageDto()
                );

        publishEvent(
                null,
                "[SCENARIO] Browser discovery completed. Scenario: %s, step: %d."
                        .formatted(
                                spec.scenario().id(),
                                state.getCurrentStepNumber().get()
                        )
        );

        publishEvent(null,
                "[LIFECYCLE] PREVIOUS PAGE ANALYSIS:\n" +
                        state.getCurrentPageAnalysis());

        publishEvent(null,
                "[LIFECYCLE] NEW PAGE ANALYSIS:\n" +
                        newAnalyzedPage);

        ComparedPagesDto comparedPagesDto = this.compareAnalyzedPagesService.compare(
                state.getCurrentPageAnalysis(),
                newAnalyzedPage
        );

        publishEvent(
                null,
                "[SCENARIO] Page comparison completed. New elements: " + comparedPagesDto.newElements() + " Removed elements: " + comparedPagesDto.notExistingElements()
        );


        if(!comparedPagesDto.notExistingElements().isEmpty() || !comparedPagesDto.newElements().isEmpty()) {
            publishEvent(new MonkeyTestActionDto(
                    "INFO [SCENARIO] DECIDING NEW NEXT STEP id=%s steps=%d"
                            .formatted(
                                    spec.scenario().id(),
                                    state.getCurrentStepNumber().get()
                            ),
                    spec.testId(),
                    TestActionType.DECIDING_NEW_NEXT_STEP,
                    spec.scenario().id(),
                    state.getCurrentStepNumber().get()
            ));

            ChSIntermediateStepDto intermediateStepDto = this.generateScenarioIntermediateStepService.generate(
                    spec.appIdea(),
                    state.getCurrentPageAnalysis(),
                    comparedPagesDto,
                    spec.auType(),
                    spec.scenario(),
                    state.getCurrentStepNumber().get()
            );

            publishEvent(
                    null,
                    "[SCENARIO] Intermediate step generated successfully: " + intermediateStepDto
            );

            return Optional.of(new DecidedScenarioDto(
                    newAnalyzedPage,
                    intermediateStepDto
            ));
        }

        publishEvent(new MonkeyTestActionDto(
                "INFO [SCENARIO]  NEW NEXT STEP CANCELED id=%s steps=%d"
                        .formatted(
                                spec.scenario().id(),
                                state.getCurrentStepNumber().get()
                        ),
                spec.testId(),
                TestActionType.NEW_NEXT_STEP_CANCELED,
                spec.scenario().id(),
                state.getCurrentStepNumber().get()
        ));

        return Optional.empty();
    }

    private void publishEvent(MonkeyTestActionDto monkeyTestActionDto) {
        eventDispatcher.publish(
                new SystemEventDto<>(
                        RunMonkeyTestService.class,
                        monkeyTestActionDto,
                        monkeyTestActionDto.message()
                )
        );
    }

    private <T> void publishEvent(T data, String message) {
        eventDispatcher.publish(
                new SystemEventDto<>(
                        RunMonkeyTestService.class,
                        data,
                        message
                )
        );
    }
}
