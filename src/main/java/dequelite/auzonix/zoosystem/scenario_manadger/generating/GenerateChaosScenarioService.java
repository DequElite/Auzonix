package dequelite.auzonix.zoosystem.scenario_manadger.generating;

import dequelite.auzonix.zoosystem.ai.GenerateChaosScenarioPrompt;
import dequelite.auzonix.zoosystem.app_analyzer.ai_analyzers.dto.AnalyzedPagesDto;
import dequelite.auzonix.zoosystem.app_analyzer.ai_analyzers.dto.AnalyzedTasksDto;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.dto.PageTreeDto;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.dto.PageTreeElementDto;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.dto.PageTreeElementKeyDto;
import dequelite.auzonix.zoosystem.app_analyzer.dto.AnalyzedAppIdeaDto;
import dequelite.auzonix.zoosystem.app_analyzer.dto.AnalyzedAppPageDto;
import dequelite.auzonix.zoosystem.app_analyzer.dto.PageElementDto;
import dequelite.auzonix.zoosystem.au_manadger.au_types.FirstAuLevelType;
import dequelite.auzonix.zoosystem.au_manadger.au_types.SecondAuLevelType;
import dequelite.auzonix.zoosystem.au_manadger.au_types.dto.AuTypeDto;
import dequelite.auzonix.zoosystem.event.disparcher.EventDispatcher;
import dequelite.auzonix.zoosystem.event.dto.SystemEventDto;
import dequelite.auzonix.zoosystem.scenario_manadger.CollectPageTreeElementsService;
import dequelite.auzonix.zoosystem.scenario_manadger.dto.*;
import dequelite.auzonix.zoosystem.text_formatters.PageTreeFormatterService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class GenerateChaosScenarioService {
    private final GenerateChaosScenarioPrompt generateChaosScenarioPrompt;

    private final SecondAuLevelType secondAuLevelType;
    private final FirstAuLevelType firstAuLevelType;

    private final Random random = new Random();

    private final EventDispatcher eventDispatcher;

    private final PageTreeFormatterService pageTreeFormatterService;
    private final CollectPageTreeElementsService collectPageTreeElementsService;

    private final ExecutorService executorService = Executors.newFixedThreadPool(4);

    public List<ChaosScenarioDto> generateChaosScenariosAsync(
            PageTreeDto pageTreeDto,
            AnalyzedAppIdeaDto analyzedAppIdeaDto,
            AnalyzedTasksDto analyzedAppTasksDto,
            Integer auCount
    ) {
        List<AuTypeDto> auTypes = List.of(
                firstAuLevelType.getAuType(),
                secondAuLevelType.getAuType()
        );

        List<AuTypeDto> auTypesMap = new ArrayList<>(auCount);

        for (int i = 0; i < auCount; i++) {
            int randomIndex = this.random.nextInt(auTypes.size());

            auTypesMap.add(auTypes.get(randomIndex));
        }

        eventDispatcher.publish(
                new SystemEventDto<>(
                        GenerateChaosScenarioService.class,
                        null,
                        "Selected AU types: %s".formatted(auTypesMap)
                )
        );

        List<CompletableFuture<ChaosScenarioDto>> futures = auTypesMap.stream()
                .map(auType ->
                            CompletableFuture.supplyAsync(() -> {
                                ChaosScenarioDto scenario = this.generateChaosScenario(
                                        pageTreeDto,
                                        analyzedAppIdeaDto,
                                        analyzedAppTasksDto,
                                        auType
                                );

                                return scenario;
                            }, executorService)
                        ).toList();

        CompletableFuture.allOf(futures.toArray(new CompletableFuture<?>[0])).join();

        return futures.stream()
                .map(CompletableFuture::join)
                .collect(Collectors.toList());
    }


    public ChaosScenarioDto generateChaosScenario(
            PageTreeDto pageTreeDto,
            AnalyzedAppIdeaDto appIdeaAnalysis,
            AnalyzedTasksDto appTasksAnalysis,
            AuTypeDto auType
    ) {
        long startTime = System.currentTimeMillis();

        try {
            String formattedPageTree = this.pageTreeFormatterService.format(pageTreeDto);

            RawChSDto rawScenario = this.generateChaosScenarioPrompt.analyze(
                    appIdeaAnalysis,
                    appTasksAnalysis.tasks(),
                    formattedPageTree,
                    auType.id(),
                    auType.name(),
                    auType.domainKnowledge(),
                    auType.profileBehavior(),
                    auType.rules(),
                    auType.completionRule()
            );

            Map<PageTreeElementKeyDto, PageTreeElementDto> pageElements = new HashMap<>();

            this.collectPageTreeElementsService.collectPageElements(pageTreeDto.getElements(), pageElements);

            List<ChSStepDto> chsSteps = rawScenario.steps().stream()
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

            ChaosScenarioDto scenario = new ChaosScenarioDto(
                    UUID.randomUUID(),
                    rawScenario.name(),
                    rawScenario.goal(),
                    rawScenario.auType(),
                    rawScenario.targetUrl(),
                    chsSteps
            );
            return scenario;

        } catch (Exception e) {
            log.error(
                    "[CHAOS SCENARIO] Generation failed. AU type: id={}, name={}, duration: {} ms",
                    auType.id(),
                    auType.name(),
                    System.currentTimeMillis() - startTime,
                    e
            );

            throw e;
        }
    }

}
