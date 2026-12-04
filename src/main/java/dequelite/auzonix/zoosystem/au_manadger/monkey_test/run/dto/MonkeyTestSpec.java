package dequelite.auzonix.zoosystem.au_manadger.monkey_test.run.dto;

import dequelite.auzonix.zoosystem.app_analyzer.ai_analyzers.dto.AnalyzedTasksDto;
import dequelite.auzonix.zoosystem.app_analyzer.dto.AnalyzedAppIdeaDto;
import dequelite.auzonix.zoosystem.app_analyzer.dto.PageDto;
import dequelite.auzonix.zoosystem.au_manadger.au_types.dto.AuTypeDto;
import dequelite.auzonix.zoosystem.browser_manadger.dto.BrowserSettings;
import dequelite.auzonix.zoosystem.scenario_manadger.dto.ChaosScenarioDto;

import java.util.UUID;

public record MonkeyTestSpec (
        UUID testId,
        ChaosScenarioDto scenario,
        BrowserSettings browserSettings,
        PageDto pageDto,
        AnalyzedAppIdeaDto appIdea,
        AuTypeDto auType,
        AnalyzedTasksDto analyzedTasksDto
) {
}
