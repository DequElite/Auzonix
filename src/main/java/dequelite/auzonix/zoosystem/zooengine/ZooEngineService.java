package dequelite.auzonix.zoosystem.zooengine;

import dequelite.auzonix.zoosystem.app_analyzer.ai_analyzers.AnalyzeAppIdeaService;
import dequelite.auzonix.zoosystem.app_analyzer.ai_analyzers.AnalyzeAppTasksService;
import dequelite.auzonix.zoosystem.app_analyzer.ai_analyzers.dto.AnalyzedTasksDto;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.AnalyzePageTree;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.CompareAnalyzedPagesTreesService;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.dto.CompareTreesDto;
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
    private final CompareAnalyzedPagesTreesService compareAnalyzedPagesTreesService;

    public ZooEngineResponseDto start(
            String appDocument,
            PageDto page,
            Integer auCount,
            BrowserSettings browserSettings
    ) {
        publishEvent(null, "======== START ========");

        String formattedAppDocument = MarkdownTextFormatter.of(appDocument);

        // WARN: тестирую анализатор accessibility tree и сравнение деревьев; потом вернуть боевую логику
        return this.test();
//        AnalyzedAppIdeaDto analyzedAppIdeaDto = analyzeAppIdea(formattedAppDocument);
//
//        AnalyzedTasksDto analyzedAppTasksDto = analyzeAppTasks(
//                formattedAppDocument,
//                analyzedAppIdeaDto
//        );
//
//        AnalyzedAppPageDto analyzedAppPage = analyzeAppPages(
//                page, browserSettings
//        );
//
//        List<ChaosScenarioDto> scenarios = generateChaosScenarios(
//                analyzedAppPage,
//                analyzedAppIdeaDto,
//                analyzedAppTasksDto,
//                auCount
//        );
//
//        this.runMonkeyTest(
//                scenarios, browserSettings,
//                page,
//                analyzedAppPage,
//                analyzedAppIdeaDto,
//                analyzedAppTasksDto
//        );
//
//        publishEvent(null, "======== FINISH ========");
//
//        return new ZooEngineResponseDto(
//                scenarios,
//                this.errorCollectorService.getErrors(),
//                this.testActionCollectorService.getActions()
//        );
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

    //WARN: убрать на боевой работе (все функции ниже коммента)
    private void logPrettyJson(String label, Object payload) {
        if (payload == null) {
            log.info("{}: null", label);
            return;
        }
        try {
            String json = new ObjectMapper()
                    .writerWithDefaultPrettyPrinter()
                    .writeValueAsString(payload);
            log.info("{}:\n{}", label, json);
        } catch (Exception e) {
            log.error("Failed to serialize {} to JSON", label, e);
        }
    }

    private ZooEngineResponseDto test(){
        // WARN: временные большие YAML-строки только для теста парсера и компаратора; удалить после проверки
        String prevYaml = """
        - banner "Site Header":
          - link "ZooMarket Home" [href="/"]
          - navigation "Primary Navigation":
            - link "Catalog" [href="/catalog"]
            - link "Brands" [href="/brands"]
            - link "Deals" [href="/deals"]
            - link "About Us" [href="/about"]
          - searchbox "Search products" [placeholder="What are you looking for?"] [disabled=false]
          - button "Search Submit" [type="submit"] [disabled=false]
          - link "Cart" [href="/cart"] [aria-label="Shopping cart with 2 items"]
        - region "Flash Sale Banner" [aria-live="polite"]:
          - heading "Weekend Flash Sale up to 30%" [level=2]
          - button "Close Banner" [aria-label="Close flash sale banner"]
        - main "Catalog Main":
          - complementary "Filters Sidebar" [aria-label="Product filters"]:
            - heading "Filters" [level=2]
            - group "Category":
              - checkbox "Electronics" [checked=true]
              - checkbox "Home & Garden" [checked=false]
              - checkbox "Books" [checked=false]
            - group "Price Range":
              - textbox "Min Price" [value="100"]
              - textbox "Max Price" [value="1000"]
            - button "Apply Filters" [aria-expanded=false] [disabled=false]
          - region "Search Results" [aria-label="Products list"]:
            - heading "Found 3 products" [level=1]
            - combobox "Sort By" [value="popularity"]
            - article "Product Card 1" [data-id="101"] [data-price=299] [data-stock="in_stock"]:
              - heading "Wireless Mechanical Keyboard" [level=3]
              - link "View Details" [href="/products/101"]
              - button "Add to Cart" [disabled=false]
            - article "Product Card 2" [data-id="102"] [data-price=490] [data-stock="in_stock"]:
              - heading "Ergonomic Wireless Mouse" [level=3]
              - link "View Details" [href="/products/102"]
              - button "Add to Cart" [disabled=false]
            - article "Product Card 3" [data-id="103"] [data-price=850] [data-stock="out_of_stock"]:
              - heading "27-inch IPS Monitor" [level=3]
              - button "Notify When Available" [disabled=false]
        - contentinfo "Site Footer":
          - navigation "Footer Links":
            - link "Help Center" [href="/help"]
            - link "Shipping & Returns" [href="/shipping"]
            - link "Privacy Policy" [href="/privacy"]
            - link "Terms of Service" [href="/terms"]
          - region "Newsletter Signup":
            - textbox "Newsletter Email" [placeholder="Enter your email"] [required=false]
            - button "Subscribe" [type="submit"]
          - paragraph "Support Contact":
            - text "support@zoomarket.example"
        """;

        String currentYaml = """
        - banner "Site Header":
          - link "ZooMarket Home" [href="/"]
          - navigation "Primary Navigation":
            - link "Catalog" [href="/catalog"]
            - link "Brands" [href="/brands"]
            - link "Deals" [href="/deals"]
            - link "About Us" [href="/about"]
          - searchbox "Search products" [placeholder="What are you looking for?"] [disabled=true]
          - button "Search Submit" [type="submit"] [disabled=false]
          - link "Cart" [href="/cart"] [aria-label="Shopping cart with 2 items"]
        - main "Catalog Main":
          - complementary "Filters Sidebar" [aria-label="Product filters"]:
            - heading "Filters" [level=2]
            - group "Category":
              - checkbox "Electronics" [checked=true]
              - checkbox "Home & Garden" [checked=false]
              - checkbox "Books" [checked=false]
            - group "Price Range":
              - textbox "Min Price" [value="100"]
              - textbox "Max Price" [value="1000"]
            - button "Apply Filters" [aria-expanded=true] [disabled=false]
          - region "Search Results" [aria-label="Products list"]:
            - heading "Found 3 products" [level=1]
            - combobox "Sort By" [value="popularity"]
            - article "Product Card 1" [data-id="101"] [data-price=299] [data-stock="in_stock"]:
              - heading "Wireless Mechanical Keyboard" [level=3]
              - link "View Details" [href="/products/101"]
              - button "Add to Cart" [disabled=false]
            - article "Product Card 2" [data-id="102"] [data-price=450] [data-stock="low_stock"]:
              - heading "Ergonomic Wireless Mouse" [level=3]
              - link "View Details" [href="/products/102"]
              - button "Add to Cart" [disabled=false]
            - article "Product Card 4" [data-id="104"] [data-price=199] [data-stock="in_stock"]:
              - heading "USB-C Multiport Hub" [level=3]
              - link "View Details" [href="/products/104"]
              - button "Add to Cart" [disabled=false]
        - dialog "Cookie Consent Dialog" [aria-modal="true"]:
          - heading "We value your privacy" [level=2]
          - button "Accept All" [type="button"]
          - button "Reject" [type="button"]
        - button "Support Chat Button" [aria-label="Open support chat"]
        - contentinfo "Site Footer":
          - navigation "Footer Links":
            - link "Help Center" [href="/help"]
            - link "Shipping & Returns" [href="/shipping"]
            - link "Privacy Policy" [href="/privacy"]
            - link "Terms of Service" [href="/terms"]
          - region "Newsletter Signup":
            - textbox "Newsletter Email" [placeholder="Enter your email"] [required=true]
          - paragraph "Support Contact":
            - text "support@zoomarket.example"
        """;

        PageTreeDto prevPageTree = new PageTreeDto();
        prevPageTree.setUrl(null);
        prevPageTree.setElements(this.analyzePageTree.analyzePageTreeElements(prevYaml));

        PageTreeDto currentPageTree = new PageTreeDto();
        currentPageTree.setUrl(null);
        currentPageTree.setElements(this.analyzePageTree.analyzePageTreeElements(currentYaml));

        logPrettyJson("PREV_PAGE_TREE", prevPageTree);
        logPrettyJson("CURRENT_PAGE_TREE", currentPageTree);

        log.info(
                "Starting accessibility tree comparison: prevElementsCount={}, currentElementsCount={}",
                prevPageTree.getElements() != null ? prevPageTree.getElements().size() : 0,
                currentPageTree.getElements() != null ? currentPageTree.getElements().size() : 0
        );

        CompareTreesDto compareResult = this.compareAnalyzedPagesTreesService.compare(prevPageTree, currentPageTree);

        log.info(
                "Comparison summary -> existing: {}, modified: {}, notExisting: {}, new: {}",
                compareResult.existingElements() != null ? compareResult.existingElements().size() : 0,
                compareResult.modifiedElements() != null ? compareResult.modifiedElements().size() : 0,
                compareResult.notExistingElements() != null ? compareResult.notExistingElements().size() : 0,
                compareResult.newElements() != null ? compareResult.newElements().size() : 0
        );

        this.logPrettyJson("EXISTING_ELEMENTS", compareResult.existingElements());
        this.logPrettyJson("MODIFIED_ELEMENTS", compareResult.modifiedElements());
        this.logPrettyJson("NOT_EXISTING_ELEMENTS", compareResult.notExistingElements());
        this.logPrettyJson("NEW_ELEMENTS", compareResult.newElements());

        return new ZooEngineResponseDto(
                List.of(),
                this.errorCollectorService.getErrors(),
                Map.of()
        );
    }
}