package dequelite.auzonix.zoosystem.au_manadger.monkey_test.run;

import dequelite.auzonix.zoosystem.app_analyzer.dto.AnalyzedAppPageDto;
import dequelite.auzonix.zoosystem.au_manadger.monkey_test.run.dto.MonkeyTestSpec;
import dequelite.auzonix.zoosystem.error_collector.dto.TestErrorDto;
import dequelite.auzonix.zoosystem.scenario_manadger.dto.ChSStepDto;
import dequelite.auzonix.zoosystem.scenario_manadger.dto.ChaosScenarioDto;
import lombok.extern.log4j.Log4j2;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class MonkeyTestState {
    private final List<ChSStepDto> stepsToExecute;
    private final List<ChSStepDto> executedSteps = new ArrayList<>();

    private AnalyzedAppPageDto currentPageAnalysis;

    private final List<TestErrorDto> errors = new ArrayList<>();
    private final AtomicInteger currentStepNumber = new AtomicInteger(0);

    private final AtomicBoolean isNavigated = new AtomicBoolean(false);

    private final long scenarioStart = System.currentTimeMillis();

    public MonkeyTestState(
            MonkeyTestSpec spec,
            AnalyzedAppPageDto currentPageAnalysis
    ) {
        this.stepsToExecute = new ArrayList<>(spec.scenario().steps());
        this.currentPageAnalysis = currentPageAnalysis;
    }

    public List<ChSStepDto> getStepsToExecute() {
        return stepsToExecute;
    }

    public List<ChSStepDto> getExecutedSteps() {
        return executedSteps;
    }

    public AnalyzedAppPageDto getCurrentPageAnalysis() {
        return currentPageAnalysis;
    }

    public List<TestErrorDto> getErrors() {
        return errors;
    }

    public AtomicInteger getCurrentStepNumber() {
        return currentStepNumber;
    }

    public long getScenarioStart() {
        return scenarioStart;
    }

    public void setCurrentPageAnalysis(AnalyzedAppPageDto currentPageAnalysis) {
        this.currentPageAnalysis = currentPageAnalysis;
    }

    public AtomicBoolean getIsNavigated() {
        return isNavigated;
    }
}

