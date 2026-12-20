package dequelite.auzonix.zoosystem.au_manadger.monkey_test.run.MonkeyTestLifeCycle;

import com.microsoft.playwright.Page;
import dequelite.auzonix.zoosystem.ai.GenerateNewPageScenarioPrompt;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.AnalyzePageTree;
import dequelite.auzonix.zoosystem.app_analyzer.dto.PageDto;
import dequelite.auzonix.zoosystem.au_manadger.monkey_test.run.MonkeyTestState;
import dequelite.auzonix.zoosystem.au_manadger.monkey_test.run.dto.MonkeyTestSpec;
import dequelite.auzonix.zoosystem.scenario_manadger.dto.ChaosScenarioDto;
import dequelite.auzonix.zoosystem.scenario_manadger.dto.NewPageChSDto;
import dequelite.auzonix.zoosystem.scenario_manadger.generating.GenerateNewPageScenarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NavigationLifeCycleIntegrationService {

    private final AnalyzePageTree analyzePageTree;
    private final GenerateNewPageScenarioService generateNewPageScenarioService;

    public void applyNavigation(
            MonkeyTestState state,
            MonkeyTestSpec spec,
            Page page
    ) {
        state.setCurrentPageAnalysis(
                this.analyzePageTree.analyzePage(
                        page,
                        new PageDto(
                                page.title(),
                                "",
                                page.url()
                        )
                )
        );

        NewPageChSDto newPageScenario = this.generateNewPageScenarioService
                .generate(
                        state.getCurrentPageAnalysis(),
                        spec.appIdea(),
                        spec.auType(),
                        state.getScenario(),
                        state.getCurrentStepNumber().get(),
                        spec.analyzedTasksDto()
                );

        state.getStepsToExecute().clear();
        state.getStepsToExecute().addAll(state.getExecutedSteps());
        state.getStepsToExecute().addAll(newPageScenario.steps());

        ChaosScenarioDto newScenario =  new ChaosScenarioDto(
                state.getScenario().id(),
                state.getScenario().name(),
                newPageScenario.changeGoal() ? newPageScenario.goal() : state.getScenario().goal(),
                spec.auType().type(),
                newPageScenario.targetUrl(),
                state.getStepsToExecute()
        );
        state.setScenario(
              newScenario
        );
    }
}