package dequelite.auzonix.zoosystem.scenario_manadger.generating;

import dequelite.auzonix.zoosystem.ai.GenerateIntermediateScenarioPrompt;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.dto.CompareTreesDto;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.dto.PageTreeDto;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.dto.PageTreeElementDto;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.dto.PageTreeElementKeyDto;
import dequelite.auzonix.zoosystem.app_analyzer.dto.AnalyzedAppIdeaDto;
import dequelite.auzonix.zoosystem.au_manadger.au_types.dto.AuTypeDto;
import dequelite.auzonix.zoosystem.scenario_manadger.CollectPageTreeElementsService;
import dequelite.auzonix.zoosystem.scenario_manadger.dto.*;
import dequelite.auzonix.zoosystem.text_formatters.PageTreeFormatterService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GenerateIntermediateScenarioService {
    private final GenerateIntermediateScenarioPrompt generateIntermediateScenarioPrompt;

    private final PageTreeFormatterService pageTreeFormatterService;
    private final CollectPageTreeElementsService collectPageTreeElementsService;

    public IntermediateScenarioDto generate(
            AnalyzedAppIdeaDto appIdeaAnalysis,
            PageTreeDto prevAnalyze,
            PageTreeDto currentAnalyze,
            CompareTreesDto comparedTreesDto,
            AuTypeDto auType,
            ChaosScenarioDto prevScenario,
            Integer currentStepNum
    ) {
        return this.generateIntermediateScenarioPrompt
                .generate(
                        auType.id(),
                        auType.name(),
                        auType.domainKnowledge(),
                        auType.profileBehavior(),
                        auType.rules(),
                        auType.completionRule(),

                        appIdeaAnalysis,
                        this.pageTreeFormatterService.format(prevAnalyze),

                        comparedTreesDto.notExistingElements(),
                        comparedTreesDto.newElements(),
                        comparedTreesDto.modifiedElements(),
                        prevScenario,
                        currentStepNum
                );
    }
}
