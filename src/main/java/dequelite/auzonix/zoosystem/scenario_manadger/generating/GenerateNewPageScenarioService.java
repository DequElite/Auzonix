package dequelite.auzonix.zoosystem.scenario_manadger.generating;

import dequelite.auzonix.zoosystem.ai.GenerateNewPageScenarioPrompt;
import dequelite.auzonix.zoosystem.app_analyzer.ai_analyzers.dto.AnalyzedTasksDto;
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
public class GenerateNewPageScenarioService {
    private final GenerateNewPageScenarioPrompt generateNewPageScenarioPrompt;

    private final PageTreeFormatterService pageTreeFormatterService;
    private final CollectPageTreeElementsService collectPageTreeElementsService;

    public NewPageChSDto generate(
            PageTreeDto pageTreeDto,
            AnalyzedAppIdeaDto appIdeaAnalysis,
            AuTypeDto auType,
            ChaosScenarioDto prevScenario,
            Integer currentStepNum,
            AnalyzedTasksDto analyzedTasksDto
    ) {
        RawNewPageChSDto rawScenario = this.generateNewPageScenarioPrompt
                .generate(
                        auType.id(),
                        auType.name(),
                        auType.domainKnowledge(),
                        auType.profileBehavior(),
                        auType.rules(),
                        auType.completionRule(),

                        appIdeaAnalysis,
                        analyzedTasksDto.tasks(),
                        this.pageTreeFormatterService.format(pageTreeDto),

                        prevScenario,
                        currentStepNum
                );

        Map<PageTreeElementKeyDto, PageTreeElementDto> pageElements = new HashMap<>();

        this.collectPageTreeElementsService.collectPageElements(pageTreeDto.getElements(), pageElements);

        List<ChSStepDto> steps = rawScenario.steps().stream()
                .map(rawChSS -> {
                    PageTreeElementKeyDto elementKey = new PageTreeElementKeyDto(
                            rawChSS.targetElement().role(),
                            rawChSS.targetElement().name()
                    );

                    PageTreeElementDto foundEl = pageElements.get(elementKey);

                    if (foundEl == null) {
                        throw new IllegalStateException(
                                "Target element not found for step " + rawChSS.stepNumber()
                                        + ": " + elementKey
                        );
                    }

                    return new ChSStepDto(
                            rawChSS.stepNumber(),
                            rawChSS.purpose(),
                            rawChSS.action(),
                            rawChSS.fillValue(),
                            new ChSTargetElementDto(
                                    foundEl.getRole(),
                                    foundEl.getName(),
                                    foundEl.getAttributes()
                            )
                    );
                })
                .toList();

        return new NewPageChSDto(
                rawScenario.changeGoal(),
                rawScenario.name(),
                rawScenario.goal(),
                rawScenario.targetUrl(),
                steps
        );
    }
}
