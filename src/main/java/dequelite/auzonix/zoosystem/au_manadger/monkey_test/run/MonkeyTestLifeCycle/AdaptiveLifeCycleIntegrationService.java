package dequelite.auzonix.zoosystem.au_manadger.monkey_test.run.MonkeyTestLifeCycle;

import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AnalyzeBrowserDiscoveryService;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.CompareAnalyzedPagesService;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.dto.ComparedPagesDto;
import dequelite.auzonix.zoosystem.app_analyzer.dto.AnalyzedAppIdeaDto;
import dequelite.auzonix.zoosystem.app_analyzer.dto.AnalyzedAppPageDto;
import dequelite.auzonix.zoosystem.app_analyzer.dto.PageDto;
import dequelite.auzonix.zoosystem.app_analyzer.dto.Role;
import dequelite.auzonix.zoosystem.au_manadger.au_types.dto.AuTypeDto;
import dequelite.auzonix.zoosystem.au_manadger.monkey_test.run.RunMonkeyTestService;
import dequelite.auzonix.zoosystem.au_manadger.monkey_test.run.dto.DecidedScenarioDto;
import dequelite.auzonix.zoosystem.browser_manadger.dto.BrowserSettings;
import dequelite.auzonix.zoosystem.event.disparcher.EventDispatcher;
import dequelite.auzonix.zoosystem.event.dto.SystemEventDto;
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
            BrowserSettings browserSettings,
            PageDto pageDto,
            AnalyzedAppPageDto prevAnalyze,
            UUID testId,
            UUID scenarioId,
            int currentStepNumber,
            AnalyzedAppIdeaDto appIdeaAnalysis,
            AuTypeDto auType,
            ChaosScenarioDto prevScenario
    ) {
        publishEvent(new MonkeyTestActionDto(
                "INFO [SCENARIO]  DECIDING NEXT STEP id=%s steps=%d"
                        .formatted(
                                scenarioId,
                                currentStepNumber
                        ),
                testId,
                TestActionType.DECIDING_NEXT_STEP,
                scenarioId,
                currentStepNumber
        ));

        AnalyzedAppPageDto newAnalyzedPage = this.analyzeBrowserDiscoveryService.analyze(pageDto, browserSettings);

        publishEvent(
                null,
                "[SCENARIO] Browser discovery completed. Scenario: %s, step: %d."
                        .formatted(scenarioId, currentStepNumber)
        );

        boolean elementsCountChanged = !prevAnalyze.elementsCount().equals(newAnalyzedPage.elementsCount());

        Map<Role, Integer> changedElementsCountByRoles = new HashMap<>();

        for(Map.Entry<Role, Integer> entry : prevAnalyze.elementsCountByRoles().entrySet()) {
            Role role = entry.getKey();
            Integer count = entry.getValue();

            Integer newAnalyzeElementCountByRole = newAnalyzedPage.elementsCountByRoles().get(role);
            if(!newAnalyzeElementCountByRole.equals(count)) {
                changedElementsCountByRoles.put(role, newAnalyzeElementCountByRole - count);
            }
        }

        publishEvent(
                null,
                "[SCENARIO] Page comparison statistics. Scenario: %s, step: %d. Total elements changed: %s, changed roles: %s."
                        .formatted(
                                scenarioId,
                                currentStepNumber,
                                elementsCountChanged,
                                changedElementsCountByRoles
                        )
        );


        if(elementsCountChanged || !changedElementsCountByRoles.isEmpty()) {
            publishEvent(
                    null,
                    "[SCENARIO] Page changes detected. Generating intermediate scenario step. Scenario: %s, step: %d."
                            .formatted(scenarioId, currentStepNumber)
            );

            ComparedPagesDto comparedPagesDto = this.compareAnalyzedPagesService.compare(
                    prevAnalyze,
                    newAnalyzedPage,
                    changedElementsCountByRoles
            );

            publishEvent(
                    null,
                    "[SCENARIO] Page comparison completed. Scenario: %s, step: %d."
                            .formatted(scenarioId, currentStepNumber)
            );


            publishEvent(new MonkeyTestActionDto(
                    "INFO [SCENARIO] DECIDED NEW NEXT STEP id=%s steps=%d"
                            .formatted(
                                    scenarioId,
                                    currentStepNumber
                            ),
                    testId,
                    TestActionType.DECIDED_NEW_NEXT_STEP,
                    scenarioId,
                    currentStepNumber
            ));

            publishEvent(
                    null,
                    "[SCENARIO] Intermediate step generated successfully. Scenario: %s, step: %d."
                            .formatted(scenarioId, currentStepNumber)
            );

            return Optional.of(new DecidedScenarioDto(
                    newAnalyzedPage,
                    this.generateScenarioIntermediateStepService.generate(
                            appIdeaAnalysis,
                            prevAnalyze,
                            comparedPagesDto,
                            auType,
                            prevScenario,
                            currentStepNumber
                    )
            ));

        }

        publishEvent(new MonkeyTestActionDto(
                "INFO [SCENARIO]  NEW NEXT STEP CANCELED id=%s steps=%d"
                        .formatted(
                                scenarioId,
                                currentStepNumber
                        ),
                testId,
                TestActionType.NEW_NEXT_STEP_CANCELED,
                scenarioId,
                currentStepNumber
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
