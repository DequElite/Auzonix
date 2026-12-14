package dequelite.auzonix.zoosystem.scenario_manadger.generating;

import dequelite.auzonix.zoosystem.ai.GenerateScenarioIntermediateStepPrompt;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.dto.CompareTreesDto;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.dto.PageTreeDto;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.dto.PageTreeElementDto;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.dto.PageTreeElementKeyDto;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AriaAnalyzers.dto.ComparedPagesDto;
import dequelite.auzonix.zoosystem.app_analyzer.dto.AnalyzedAppIdeaDto;
import dequelite.auzonix.zoosystem.app_analyzer.dto.AnalyzedAppPageDto;
import dequelite.auzonix.zoosystem.app_analyzer.dto.PageElementDto;
import dequelite.auzonix.zoosystem.au_manadger.au_types.dto.AuTypeDto;
import dequelite.auzonix.zoosystem.scenario_manadger.dto.*;
import dequelite.auzonix.zoosystem.text_formatters.PageTreeFormatterService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class GenerateScenarioIntermediateStepService {
    private final GenerateScenarioIntermediateStepPrompt generateScenarioIntermediateStepPrompt;

    private final PageTreeFormatterService pageTreeFormatterService;

    public ChSIntermediateStepDto generate(
            AnalyzedAppIdeaDto appIdeaAnalysis,
            PageTreeDto prevAnalyze,
            PageTreeDto currentAnalyze,
            CompareTreesDto comparedTreesDto,
            AuTypeDto auType,
            ChaosScenarioDto prevScenario,
            Integer currentStepNum
    ) {
        RawChSIntermediateStepDto rawStep = this.generateScenarioIntermediateStepPrompt
                .generate(
                        appIdeaAnalysis,
                        this.pageTreeFormatterService.format(prevAnalyze),
                        comparedTreesDto.notExistingElements(),
                        comparedTreesDto.newElements(),
                        comparedTreesDto.modifiedElements(),
                        prevScenario,
                        currentStepNum,
                        auType.id(),
                        auType.name(),
                        auType.domainKnowledge(),
                        auType.profileBehavior(),
                        auType.rules(),
                        auType.completionRule()
                );

        Map<PageTreeElementKeyDto, PageTreeElementDto> pageElements = new HashMap<>();
        for(PageTreeElementDto el : currentAnalyze.getElements()) {
            pageElements.put(
                    new PageTreeElementKeyDto(
                            el.getRole(),
                            el.getName()
                    ),
                    el
            );
        }

        PageTreeElementDto foundEl = pageElements.get(
                new PageTreeElementKeyDto(
                        rawStep.step().targetElement().role(),
                        rawStep.step().targetElement().name()
                )
        );

        return new ChSIntermediateStepDto(
                rawStep.cutScenario(),
                new ChSStepDto(
                        rawStep.step().stepNumber(),
                        rawStep.step().purpose(),
                        rawStep.step().action(),
                        rawStep.step().fillValue(),
                        new ChSTargetElementDto(
                                foundEl.getRole(),
                                foundEl.getName(),
                                foundEl.getAttributes()
                        )
                )
        );
    }
}
