package dequelite.auzonix.zoosystem.au_manadger.monkey_test.run;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import dequelite.auzonix.zoosystem.app_analyzer.ai_analyzers.dto.AnalyzedTasksDto;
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
import dequelite.auzonix.zoosystem.au_manadger.monkey_test.run.dto.MonkeyTestSpec;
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
import dequelite.auzonix.zoosystem.scenario_manadger.generating.GenerateChaosScenarioService;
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
    private final AnalyzeBrowserDiscoveryService analyzeBrowserDiscoveryService;
    private final GenerateChaosScenarioService generateChaosScenarioService;

    public void run(
            ChaosScenarioDto chaosScenario,
            BrowserSettings browserSettings,
            PageDto pageDto,
            AnalyzedAppPageDto analyzedAppPage,
            AnalyzedAppIdeaDto appIdeaAnalysis,
            AnalyzedTasksDto analyzedTasksDto,
            AuTypeDto auType
            ) {
        MonkeyTestSpec spec = new MonkeyTestSpec(
                UUID.randomUUID(),
                chaosScenario,
                browserSettings,
                pageDto,
                appIdeaAnalysis,
                auType,
                analyzedTasksDto
        );
        MonkeyTestState state = new MonkeyTestState(
            spec,
            new AnalyzedAppPageDto(
                    analyzedAppPage.metadata(),
                    analyzedAppPage.elementsCount(),
                    analyzedAppPage.elementsCountByRoles(),
                    analyzedAppPage.elements()
            )
        );
        publishEvent(new MonkeyTestActionDto(
                "INFO [SCENARIO] START id=%s name='%s' auType=%s"
                        .formatted(
                                chaosScenario.id(),
                                chaosScenario.name(),
                                chaosScenario.auType()
                        ),
                spec.testId(),
                TestActionType.STARTED,
                chaosScenario.id(),
                state.getCurrentStepNumber().get()
        ));

        try (BrowserSession browserSession = browserFactory.createSession(browserSettings)) {
            BrowserContext browserContext = browserSession.context();
            try (Page page = browserContext.newPage()) {
                this.browserEventListenerService.register(
                        state.getErrors(),
                        page,
                        state.getCurrentStepNumber(),
                        state.getIsNavigated()
                );

                page.navigate(chaosScenario.targetUrl());

                publishEvent(new MonkeyTestActionDto(
                        "INFO [NAV] opened %s (title='%s')"
                                .formatted(page.url(), page.title()),
                        spec.testId(),
                        TestActionType.NAVIGATED,
                        chaosScenario.id(),
                        state.getCurrentStepNumber().get()
                ));

                this.executeSteps(
                        spec,
                        state,
                        page
                );

                page.waitForTimeout(2000);

                publishEvent(new MonkeyTestActionDto(
                        "INFO [SCENARIO] FINISHED id=%s steps=%d consoleErrors=%d total=%d ms | final url=%s"
                                .formatted(
                                        chaosScenario.id(),
                                        state.getCurrentStepNumber().get(),
                                        state.getErrors().size(),
                                        System.currentTimeMillis() - state.getScenarioStart(),
                                        page.url()
                                ),
                        spec.testId(),
                        TestActionType.FINISHED,
                        spec.scenario().id(),
                        state.getCurrentStepNumber().get()
                ));

                this.errorCollectorService.addTestErrors(
                    spec.testId(),
                        new MonkeyTestErrorDto(
                                state.getErrors(),
                                chaosScenario.id()
                        )
                );
            }
        } catch (Exception e) {
            String reason = e.getMessage();

            state.getErrors().add(
                    new TestErrorDto(
                            ErrorType.PLAYWRIGHT,
                            state.getCurrentStepNumber().get(),
                            "ERROR [SCENARIO] FAILED at step %d| reason: %s"
                                    .formatted(
                                            state.getCurrentStepNumber().get(),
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
                                            state.getCurrentStepNumber().get(),
                                            System.currentTimeMillis() - state.getScenarioStart(),
                                            reason
                                    )
                    )
            );

            this.errorCollectorService.addTestErrors(
                    spec.testId(),
                    new MonkeyTestErrorDto(
                            state.getErrors(),
                            chaosScenario.id()
                    )
            );
        }
    }

    private void executeSteps(
            MonkeyTestSpec spec,
            MonkeyTestState state,
            Page page
    ) {
        for (int iteration  = 0; iteration  < state.getStepsToExecute().size(); iteration ++) {
            ChSStepDto step = state.getStepsToExecute().get(iteration);
            state.getCurrentStepNumber().set(step.stepNumber());
            state.getExecutedSteps().add(step);

            publishEvent(new MonkeyTestActionDto(
                    "INFO [STEP %d] %s | id=%s role=%s | value=%s"
                            .formatted(
                                    step.stepNumber(),
                                    step.action(),
                                    step.targetElement().id(),
                                    step.targetElement().role(),
                                    step.fillValue()
                            ),
                    spec.testId(),
                    TestActionType.STEP_STARTED,
                    spec.scenario().id(),
                    state.getCurrentStepNumber().get()
            ));

            this.elementInteractionService.interactWithElement(
                    step,
                    state,
                    spec,
                    page
            );

            if(state.getIsNavigated().getAndSet(false)) {
                publishEvent(new MonkeyTestActionDto(
                        "INFO [STEP %d] %s NAVIGATED"
                                .formatted(
                                        step.stepNumber(),
                                        step.action()
                                ),
                        spec.testId(),
                        TestActionType.NAVIGATED,
                        spec.scenario().id(),
                        state.getCurrentStepNumber().get()
                ));

                state.setCurrentPageAnalysis(
                        this.analyzeBrowserDiscoveryService.analyzePage(
                                page,
                                new PageDto(
                                        page.title(),
                                        "",
                                        page.url()
                                )
                        )
                );

                ChaosScenarioDto newScenario = this.generateChaosScenarioService
                        .generateChaosScenario(
                            state.getCurrentPageAnalysis(),
                            spec.appIdea(),
                            spec.analyzedTasksDto(),
                            spec.auType()
                        );

                state.getStepsToExecute().clear();
                state.getStepsToExecute().addAll(newScenario.steps());
                state.getExecutedSteps().clear();

                iteration = -1;

                continue;
            }

            this.adaptiveLifeCycleIntegrationService.decideNextStep(
                    spec,
                    state,
                    page
            ).ifPresent(decidedScenarioDto -> state.setCurrentPageAnalysis(this.adaptiveLifeCycleIntegrationService.applyNextStep(
                    decidedScenarioDto,
                    state.getStepsToExecute(),
                    state.getExecutedSteps()
            )));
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