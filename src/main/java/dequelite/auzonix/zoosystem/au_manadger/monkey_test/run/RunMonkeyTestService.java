package dequelite.auzonix.zoosystem.au_manadger.monkey_test.run;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AnalyzeBrowserDiscoveryService;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.CompareAnalyzedPagesService;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.dto.ComparedPagesDto;
import dequelite.auzonix.zoosystem.app_analyzer.dto.*;
import dequelite.auzonix.zoosystem.au_manadger.au_types.dto.AuTypeDto;
import dequelite.auzonix.zoosystem.au_manadger.monkey_test.run.ElementIntecration.ActService;
import dequelite.auzonix.zoosystem.au_manadger.monkey_test.run.ElementIntecration.ElementInteractionService;
import dequelite.auzonix.zoosystem.au_manadger.monkey_test.run.ElementIntecration.LocatorService;
import dequelite.auzonix.zoosystem.au_manadger.monkey_test.run.MonkeyTestLifeCycle.AdaptiveLifeCycleIntegrationService;
import dequelite.auzonix.zoosystem.au_manadger.monkey_test.run.dto.DecidedScenarioDto;
import dequelite.auzonix.zoosystem.browser_manadger.dto.BrowserSession;
import dequelite.auzonix.zoosystem.browser_manadger.dto.BrowserSettings;
import dequelite.auzonix.zoosystem.browser_manadger.factory.BrowserFactory;
import dequelite.auzonix.zoosystem.error_collector.ErrorCollectorService;
import dequelite.auzonix.zoosystem.error_collector.dto.ErrorType;
import dequelite.auzonix.zoosystem.error_collector.dto.MonkeyTestErrorDto;
import dequelite.auzonix.zoosystem.error_collector.dto.TestErrorDto;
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
import java.util.concurrent.atomic.AtomicInteger;

@Service
@RequiredArgsConstructor
public class RunMonkeyTestService {

    private final EventDispatcher eventDispatcher;

    private final ElementInteractionService elementInteractionService;
    private final BrowserEventListenerService browserEventListenerService;

    private final ErrorCollectorService errorCollectorService;

    private final BrowserFactory browserFactory;

    private final AdaptiveLifeCycleIntegrationService adaptiveLifeCycleIntegrationService;

    public void run(
            ChaosScenarioDto chaosScenario,
            BrowserSettings browserSettings,
            PageDto pageDto,
            AnalyzedAppPageDto analyzedAppPage,
            AnalyzedAppIdeaDto appIdeaAnalysis,
            AuTypeDto auType
            ) {
        List<ChSStepDto> stepsToExecute = new ArrayList<>(chaosScenario.steps());
        AnalyzedAppPageDto currentPageAnalyze = new AnalyzedAppPageDto(
                analyzedAppPage.metadata(),
                analyzedAppPage.elementsCount(),
                analyzedAppPage.elementsCountByRoles(),
                analyzedAppPage.elements()
        );

        List<ChSStepDto> executedSteps = new ArrayList<>();

        List<TestErrorDto> errors = new ArrayList<>();
        UUID testId = UUID.randomUUID();

        AtomicInteger currentStepNumber = new AtomicInteger(0);
        int totalSteps = stepsToExecute.size();
        long scenarioStart = System.currentTimeMillis();

        publishEvent(new MonkeyTestActionDto(
                "INFO [SCENARIO] START id=%s name='%s' auType=%s steps=%d"
                        .formatted(
                                chaosScenario.id(),
                                chaosScenario.name(),
                                chaosScenario.auType(),
                                totalSteps
                        ),
                testId,
                TestActionType.STARTED,
                chaosScenario.id(),
                currentStepNumber.get()
        ));

        try (BrowserSession browserSession = browserFactory.createSession(browserSettings)) {
            BrowserContext browserContext = browserSession.context();
            try (Page page = browserContext.newPage()) {
                this.browserEventListenerService.register(
                        errors,
                        page,
                        currentStepNumber
                );

                page.navigate(chaosScenario.targetUrl());

                publishEvent(new MonkeyTestActionDto(
                        "INFO [NAV] opened %s (title='%s')"
                                .formatted(page.url(), page.title()),
                        testId,
                        TestActionType.NAVIGATED,
                        chaosScenario.id(),
                        currentStepNumber.get()
                ));

                this.executeSteps(
                        browserSettings,
                        pageDto,
                        testId,
                        appIdeaAnalysis,
                        auType,
                        stepsToExecute,
                        currentStepNumber,
                        executedSteps,
                        totalSteps,
                        chaosScenario,
                        page,
                        errors,
                        currentPageAnalyze
                );

                page.waitForTimeout(2000);

                publishEvent(new MonkeyTestActionDto(
                        "INFO [SCENARIO] FINISHED id=%s steps=%d/%d consoleErrors=%d total=%d ms | final url=%s"
                                .formatted(
                                        chaosScenario.id(),
                                        currentStepNumber.get(),
                                        totalSteps,
                                        errors.size(),
                                        System.currentTimeMillis() - scenarioStart,
                                        page.url()
                                ),
                        testId,
                        TestActionType.FINISHED,
                        chaosScenario.id(),
                        currentStepNumber.get()
                ));

                this.errorCollectorService.addTestErrors(
                    testId,
                        new MonkeyTestErrorDto(
                                errors,
                                chaosScenario.id()
                        )
                );
            }
        } catch (Exception e) {
            String reason = e.getMessage();

            errors.add(
                    new TestErrorDto(
                            ErrorType.PLAYWRIGHT,
                            currentStepNumber.get(),
                            "ERROR [SCENARIO] FAILED at step %d/%d| reason: %s"
                                    .formatted(
                                            currentStepNumber.get(),
                                            totalSteps,
                                            reason
                                    )
                    )
            );

            eventDispatcher.publish(
                    new SystemEventDto<>(
                            RunMonkeyTestService.class,
                            null,
                            "ERROR [SCENARIO] FAILED at step %d/%d after %d ms | reason: %s"
                                    .formatted(
                                            currentStepNumber.get(),
                                            totalSteps,
                                            System.currentTimeMillis() - scenarioStart,
                                            reason
                                    )
                    )
            );

            this.errorCollectorService.addTestErrors(
                    testId,
                    new MonkeyTestErrorDto(
                            errors,
                            chaosScenario.id()
                    )
            );
        }
    }

    private void executeSteps(
            BrowserSettings browserSettings,
            PageDto pageDto,
            UUID testId,
            AnalyzedAppIdeaDto appIdeaAnalysis,
            AuTypeDto auType,
            List<ChSStepDto> stepsToExecute,
            AtomicInteger currentStepNumber,
            List<ChSStepDto> executedSteps,
            int totalSteps,
            ChaosScenarioDto chaosScenario,
            Page page,
            List<TestErrorDto> errors,
            AnalyzedAppPageDto currentPageAnalyze
    ) {
        for (int i = 0; i < stepsToExecute.size(); i++) {
            ChSStepDto step = stepsToExecute.get(i);
            currentStepNumber.set(step.stepNumber());
            executedSteps.add(step);

            publishEvent(new MonkeyTestActionDto(
                    "INFO [STEP %d/%d] %s | id=%s role=%s | value=%s"
                            .formatted(
                                    step.stepNumber(),
                                    totalSteps,
                                    step.action(),
                                    step.targetElement().id(),
                                    step.targetElement().role(),
                                    step.fillValue()
                            ),
                    testId,
                    TestActionType.STEP_STARTED,
                    chaosScenario.id(),
                    currentStepNumber.get()
            ));

            this.elementInteractionService.interactWithElement(
                    step,
                    totalSteps,
                    page,
                    errors,
                    chaosScenario,
                    testId,
                    currentStepNumber
            );

            Optional<DecidedScenarioDto> decidedScenario = this.adaptiveLifeCycleIntegrationService.decideNextStep(
                    browserSettings,
                    pageDto,
                    currentPageAnalyze,
                    testId,
                    chaosScenario.id(),
                    currentStepNumber.get(),
                    appIdeaAnalysis,
                    auType,
                    chaosScenario
            );

            if(decidedScenario.isPresent()) {
                currentPageAnalyze = this.adaptiveLifeCycleIntegrationService.applyNextStep(
                        decidedScenario.get(),
                        stepsToExecute,
                        executedSteps
                );
            };

        }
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

}