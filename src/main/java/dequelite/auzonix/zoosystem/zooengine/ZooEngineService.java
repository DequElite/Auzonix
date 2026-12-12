package dequelite.auzonix.zoosystem.zooengine;

import dequelite.auzonix.zoosystem.app_analyzer.ai_analyzers.AnalyzeAppIdeaService;
import dequelite.auzonix.zoosystem.app_analyzer.ai_analyzers.AnalyzeAppTasksService;
import dequelite.auzonix.zoosystem.app_analyzer.ai_analyzers.dto.AnalyzedTasksDto;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.AnalyzePageTree;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.dto.PageTreeDto;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AriaAnalyzers.AnalyzeBrowserDiscoveryService;
import dequelite.auzonix.zoosystem.app_analyzer.dto.AnalyzedAppIdeaDto;
import dequelite.auzonix.zoosystem.app_analyzer.dto.AnalyzedAppPageDto;
import dequelite.auzonix.zoosystem.app_analyzer.dto.PageDto;
import dequelite.auzonix.zoosystem.au_manadger.monkey_test.run.RunMonkeyTestsAsyncService;
import dequelite.auzonix.zoosystem.browser_manadger.dto.BrowserSettings;
import dequelite.auzonix.zoosystem.error_collector.ErrorCollectorService;
import dequelite.auzonix.zoosystem.event.disparcher.EventDispatcher;
import dequelite.auzonix.zoosystem.event.dto.SystemEventDto;
import dequelite.auzonix.zoosystem.scenario_manadger.dto.ChaosScenarioDto;
import dequelite.auzonix.zoosystem.scenario_manadger.generating.GenerateChaosScenarioService;
import dequelite.auzonix.zoosystem.test_action_collector.TestActionCollectorService;
import dequelite.auzonix.zoosystem.text_formatters.MarkdownTextFormatter;
import dequelite.auzonix.zoosystem.zooengine.dto.ZooEngineResponseDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class ZooEngineService {

    private final AnalyzeAppIdeaService analyzeAppIdeaService;
    private final AnalyzeAppTasksService analyzeAppTasksService;
    //private final AnalyzeUserExperienceService analyzeUserExperienceService;

    private final AnalyzeBrowserDiscoveryService analyzeBrowserDiscoveryService;

    private final GenerateChaosScenarioService generateChaosScenarioService;
    private final RunMonkeyTestsAsyncService runMonkeyTestsAsyncService;

    private final EventDispatcher eventDispatcher;

    private final ErrorCollectorService errorCollectorService;
    private final TestActionCollectorService testActionCollectorService;

    private final AnalyzePageTree analyzePageTree;

    public ZooEngineResponseDto start(
            String appDocument,
            PageDto page,
            Integer auCount,
            BrowserSettings browserSettings
    ) {
        publishEvent(null, "======== START ========");

        String formattedAppDocument = MarkdownTextFormatter.of(appDocument);

//        //WARN: тестирую анализатор аксесебилити три \ потом все вернуть
//        PageTreeDto pageTreeDto = this.analyzePageTree.analyze(page, browserSettings);
//        try {
//            String json = new ObjectMapper()
//                    .writerWithDefaultPrettyPrinter()
//                    .writeValueAsString(pageTreeDto);
//            log.info("PAGETREEEE:\n{}", json);
//        } catch (Exception e) {
//            log.error("Failed to serialize PageTreeDto to JSON", e);
//        }////////////////
//
//        return new ZooEngineResponseDto(
//                List.of(),
//                this.errorCollectorService.getErrors(),
//                Map.of()
//        );
        AnalyzedAppIdeaDto analyzedAppIdeaDto = analyzeAppIdea(formattedAppDocument);

        AnalyzedTasksDto analyzedAppTasksDto = analyzeAppTasks(
                formattedAppDocument,
                analyzedAppIdeaDto
        );

        AnalyzedAppPageDto analyzedAppPage = analyzeAppPages(
                page, browserSettings
        );

        List<ChaosScenarioDto> scenarios = generateChaosScenarios(
                analyzedAppPage,
                analyzedAppIdeaDto,
                analyzedAppTasksDto,
                auCount
        );

        this.runMonkeyTest(
                scenarios, browserSettings,
                page,
                analyzedAppPage,
                analyzedAppIdeaDto,
                analyzedAppTasksDto
        );

        publishEvent(null, "======== FINISH ========");

        return new ZooEngineResponseDto(
                scenarios,
                this.errorCollectorService.getErrors(),
                this.testActionCollectorService.getActions()
        );
    }

    private AnalyzedAppIdeaDto analyzeAppIdea(String appDocument) {
        publishEvent(null, "//Launching first step...");

        AnalyzedAppIdeaDto result = analyzeAppIdeaService.analyze(appDocument);

        publishEvent(result, "//First step completed");

        return result;
    }

    private AnalyzedTasksDto analyzeAppTasks(
            String appDocument,
            AnalyzedAppIdeaDto analyzedAppIdeaDto
    ) {
        publishEvent(null, "//Launching second step...");

        AnalyzedTasksDto result = analyzeAppTasksService.analyze(
                appDocument,
                analyzedAppIdeaDto
        );

        publishEvent(result, "//Second step completed");

        return result;
    }
    private AnalyzedAppPageDto analyzeAppPages(
            PageDto page,
            BrowserSettings browserSettings
    ) {
        publishEvent(null, "//Launching third step...");

        AnalyzedAppPageDto result = this.analyzeBrowserDiscoveryService.analyze(
                page, browserSettings

        );

        publishEvent(result, "//Third step completed");

        return result;
    }

    private List<ChaosScenarioDto> generateChaosScenarios(
            AnalyzedAppPageDto analyzedAppPage,
            AnalyzedAppIdeaDto analyzedAppIdeaDto,
            AnalyzedTasksDto analyzedAppTasksDto,
            Integer auCount
    ) {
        publishEvent(null, "//Launching fourth step...");

        List<ChaosScenarioDto> scenarios = this.generateChaosScenarioService.generateChaosScenariosAsync(
                analyzedAppPage,
                analyzedAppIdeaDto,
                analyzedAppTasksDto,
                auCount
        );

        publishEvent(
                scenarios,
                "//Fourth step completed. Generated %d scenarios".formatted(scenarios.size())
        );

        return scenarios;
    }

    private void runMonkeyTest(
            List<ChaosScenarioDto> chaosScenarios,
            BrowserSettings browserSettings,
            PageDto pageDto,
            AnalyzedAppPageDto analyzedAppPage,
            AnalyzedAppIdeaDto appIdeaAnalysis,
            AnalyzedTasksDto analyzedTasksDto
            ) {
        publishEvent(null, "//Launching fifth step...");

        this.runMonkeyTestsAsyncService.runMonkeyTestsAsync(
                chaosScenarios, browserSettings,
                pageDto,
                analyzedAppPage,
                appIdeaAnalysis,
                analyzedTasksDto
        );

        publishEvent(
                null,
                "//Fifth step completed. Executed %s scenarios".formatted(chaosScenarios.size())
        );
    }

    private <T> void publishEvent(T data, String message) {
        eventDispatcher.publish(
                new SystemEventDto<>(
                        ZooEngineService.class,
                        data,
                        message
                )
        );
    }
}