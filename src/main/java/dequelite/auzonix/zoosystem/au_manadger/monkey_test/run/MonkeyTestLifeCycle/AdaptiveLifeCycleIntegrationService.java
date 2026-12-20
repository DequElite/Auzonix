package dequelite.auzonix.zoosystem.au_manadger.monkey_test.run.MonkeyTestLifeCycle;

import com.microsoft.playwright.Page;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.AnalyzePageTree;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.CompareAnalyzedPagesTreesService;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.dto.CompareTreesDto;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.dto.PageTreeDto;
import dequelite.auzonix.zoosystem.au_manadger.monkey_test.run.MonkeyTestState;
import dequelite.auzonix.zoosystem.au_manadger.monkey_test.run.RunMonkeyTestService;
import dequelite.auzonix.zoosystem.au_manadger.monkey_test.run.dto.DecidedScenarioDto;
import dequelite.auzonix.zoosystem.au_manadger.monkey_test.run.dto.MonkeyTestSpec;
import dequelite.auzonix.zoosystem.event.disparcher.EventDispatcher;
import dequelite.auzonix.zoosystem.event.dto.SystemEventDto;
import dequelite.auzonix.zoosystem.scenario_manadger.dto.ChSIntermediateStepDto;
import dequelite.auzonix.zoosystem.scenario_manadger.dto.ChSStepDto;
import dequelite.auzonix.zoosystem.scenario_manadger.dto.IntermediateScenarioDto;
import dequelite.auzonix.zoosystem.scenario_manadger.generating.GenerateIntermediateScenarioService;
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

    private final AnalyzePageTree analyzePageTree;
    private final CompareAnalyzedPagesTreesService compareAnalyzedPagesTreesService;
    private final GenerateIntermediateScenarioService generateIntermediateScenarioService;

    public void applyNextSteps(
            DecidedScenarioDto decidedScenarioDto,
            List<ChSStepDto> stepsToExecute,
            List<ChSStepDto> executedSteps
    ) {
        if(decidedScenarioDto.intermediateScenario().cutScenario()) {
            stepsToExecute.clear();
            stepsToExecute.addAll(executedSteps);
            stepsToExecute.addAll(decidedScenarioDto.intermediateScenario().steps());
        } else {
            int insertIndex = executedSteps.size();

            List<ChSStepDto> newSteps = decidedScenarioDto.intermediateScenario().steps();

            stepsToExecute.addAll(insertIndex, newSteps);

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
    }

    public DecidedScenarioDto decideNextStep(
            MonkeyTestSpec spec,
            MonkeyTestState state,
            Page page
    ) {
        publishEvent(new MonkeyTestActionDto(
                "INFO [SCENARIO]  DECIDING NEXT STEP id=%s step=%d"
                        .formatted(
                                state.getScenario().id(),
                                state.getCurrentStepNumber().get()
                        ),
                spec.testId(),
                TestActionType.DECIDING_NEXT_STEP,
                state.getScenario().id(),
                state.getCurrentStepNumber().get()
        ));

        PageTreeDto newAnalyzedPage =
                this.analyzePageTree.analyzePage(
                        page,
                        spec.pageDto()
                );

        CompareTreesDto comparedPagesDto = this.compareAnalyzedPagesTreesService.compare(
                state.getCurrentPageAnalysis(),
                newAnalyzedPage
        );

        if(!comparedPagesDto.notExistingElements().isEmpty() || !comparedPagesDto.newElements().isEmpty() || !comparedPagesDto.modifiedElements().isEmpty()) {
            publishEvent(new MonkeyTestActionDto(
                    "INFO [SCENARIO] DECIDING NEW NEXT STEP id=%s steps=%d"
                            .formatted(
                                    state.getScenario().id(),
                                    state.getCurrentStepNumber().get()
                            ),
                    spec.testId(),
                    TestActionType.DECIDING_NEW_NEXT_STEP,
                    state.getScenario().id(),
                    state.getCurrentStepNumber().get()
            ));

            IntermediateScenarioDto intermediateScenarioDto = this.generateIntermediateScenarioService.generate(
                    spec.appIdea(),
                    state.getCurrentPageAnalysis(),
                    newAnalyzedPage,
                    comparedPagesDto,
                    spec.auType(),
                    state.getScenario(),
                    state.getCurrentStepNumber().get()
            );

            publishEvent(
                    null,
                    "[SCENARIO] Intermediate step generated successfully: " + intermediateScenarioDto
            );

            return new DecidedScenarioDto(
                    newAnalyzedPage,
                    intermediateScenarioDto
            );
        }

        publishEvent(new MonkeyTestActionDto(
                "INFO [SCENARIO]  NEW NEXT STEP CANCELED id=%s steps=%d"
                        .formatted(
                                state.getScenario().id(),
                                state.getCurrentStepNumber().get()
                        ),
                spec.testId(),
                TestActionType.NEW_NEXT_STEP_CANCELED,
                state.getScenario().id(),
                state.getCurrentStepNumber().get()
        ));

        return new DecidedScenarioDto(
                newAnalyzedPage,
                null
        );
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
