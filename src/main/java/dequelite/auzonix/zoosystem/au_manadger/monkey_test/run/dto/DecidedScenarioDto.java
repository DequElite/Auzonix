package dequelite.auzonix.zoosystem.au_manadger.monkey_test.run.dto;

import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.dto.PageTreeDto;
import dequelite.auzonix.zoosystem.app_analyzer.dto.AnalyzedAppPageDto;
import dequelite.auzonix.zoosystem.scenario_manadger.dto.ChSIntermediateStepDto;
import dequelite.auzonix.zoosystem.scenario_manadger.dto.IntermediateScenarioDto;

public record DecidedScenarioDto(
        PageTreeDto analyzedAppPage,
        IntermediateScenarioDto intermediateScenario
) {
}
