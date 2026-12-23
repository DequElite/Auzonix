package dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers;

import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaSnapshotMode;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.dto.PageTreeDto;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.dto.PageTreeElementAttributeDto;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.dto.PageTreeElementDto;
import dequelite.auzonix.zoosystem.app_analyzer.dto.PageDto;
import dequelite.auzonix.zoosystem.browser_manadger.dto.BrowserSession;
import dequelite.auzonix.zoosystem.browser_manadger.dto.BrowserSettings;
import dequelite.auzonix.zoosystem.browser_manadger.factory.BrowserFactory;
import dequelite.auzonix.zoosystem.common.AccessibilityRoleMapper;
import dequelite.auzonix.zoosystem.error_collector.ErrorCollectorService;
import dequelite.auzonix.zoosystem.error_collector.dto.SystemErrorDto;
import dequelite.auzonix.zoosystem.event.disparcher.EventDispatcher;
import dequelite.auzonix.zoosystem.event.dto.SystemEventDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.yaml.snakeyaml.Yaml;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnalyzePageTree {
    private final Yaml yaml;

    private final BrowserFactory browserFactory;

    private final EventDispatcher eventDispatcher;
    private final ErrorCollectorService errorCollectorService;

    public PageTreeDto analyze(PageDto pageDto, BrowserSettings browserSettings) {
        PageTreeDto analyzedPage = new PageTreeDto();

        try (BrowserSession browserSession = browserFactory.createSession(browserSettings)) {
            BrowserContext browserContext = browserSession.context();

            try (Page page = browserContext.newPage()) {
                page.navigate(pageDto.url());
                page.waitForLoadState();
                analyzedPage = this.analyzePage(page, pageDto);
            }

            publishEvent(null, "INFO Browser has been discovered: %s"
                    .formatted(analyzedPage));

            return analyzedPage;

        } catch (Exception e) {
            String reason = e.getMessage();

            this.errorCollectorService.addSystemError(
                    new SystemErrorDto(
                            AnalyzePageTree.class,
                            "ERROR [SCENARIO] FAILED at Browser Discovery| reason: %s"
                                    .formatted(
                                            reason
                                    ),
                            e
                    )
            );

            return analyzedPage;
        }
    }

    public PageTreeDto analyzePage(Page page, PageDto pageDto) {
        PageTreeDto analyzedPage = new PageTreeDto();
        analyzedPage.setUrl(pageDto.url());

        String accessibilityTree = page.locator("body").ariaSnapshot(
            new Locator.AriaSnapshotOptions().setMode(AriaSnapshotMode.AI)
        );

        List<PageTreeElementDto> pageElements = this.analyzePageTreeElements(accessibilityTree);
        analyzedPage.setElements(pageElements);

        return analyzedPage;
    }

    private List<PageTreeElementDto> analyzePageTreeElements(String accessibilityTree) {
        Object rawTree = this.yaml.load(accessibilityTree);

        List<PageTreeElementDto> pageElements = new ArrayList<>();

        if(rawTree instanceof Map<?, ?> treeMap) {
            parseMap(treeMap, pageElements);
        } else if(rawTree instanceof List<?> treeList) {
            parseList(treeList, pageElements);
        }

        return pageElements;
    }

    private void parseList(List<?> list, List<PageTreeElementDto> elements) {
        for (Object item : list) {
            if (item == null) {
                continue;
            }
            if (item instanceof Map<?, ?> treeMap) {
                this.parseMap(treeMap, elements);
            } else {
                PageTreeElementDto element = this.parseDescription(String.valueOf(item));
                element.setChildren(new ArrayList<>());
                elements.add(element);
            }
        }
    }

    private void parseMap(Map<?, ?> treeMap, List<PageTreeElementDto> elements){
        for(Map.Entry<?, ?> entry : treeMap.entrySet()) {
            PageTreeElementDto element = this.parseMapElement(entry);

            elements.add(element);
        }
    }

    private PageTreeElementDto parseMapElement(Map.Entry<?, ?> entry) {
        String desc = String.valueOf(entry.getKey());
        Object value = entry.getValue();

        PageTreeElementDto element = this.parseDescription(desc);
        List<PageTreeElementDto> children = new ArrayList<>();

        this.parseValue(value, element, children);

        element.setChildren(children);
        return element;
    }

    private void parseString(String string, PageTreeElementDto element) {
        element.setName(string);
    }

    private void parseValue(Object value, PageTreeElementDto element, List<PageTreeElementDto> children) {
        if(value instanceof List<?> rawChildrenList) {
            this.parseList(rawChildrenList, children);
        }
         else {
            String textValue = value.toString();
            this.parseString(textValue, element);
        }
    }

    private PageTreeElementDto parseDescription(String desc) {
        PageTreeElementDto element = new PageTreeElementDto();

        String[] parts = desc.split(" ", 2);

        String rawRole = parts[0].toUpperCase();
        element.setRole(AccessibilityRoleMapper.mapWithDetails(rawRole).resolvedRole());

        if(parts.length < 2) {
            element.setName(null);
            element.setAttributes(List.of());
            return element;
        }

        String remaining = parts[1];

        List<PageTreeElementAttributeDto> attrs = this.parseAttrs(remaining);

        element.setRef(parseRef(attrs));

        attrs.removeIf(attr -> "ref".equals(attr.getName()));
        element.setAttributes(attrs);

        String rawName = remaining.replaceAll("\\s*\\[[^\\]]*]", "").trim();
        element.setName(extractName(rawName));

        return element;
    }

    private String parseRef(List<PageTreeElementAttributeDto> attributes) {
        return attributes.stream()
                .filter(attr -> "ref".equals(attr.getName()))
                .map(PageTreeElementAttributeDto::getValue)
                .findFirst()
                .orElse(null);
    }

    private String extractName(String rawName){
        Matcher matcher = Pattern.compile("\"([^\"]*)\"").matcher(rawName);

        if(matcher.find()) {
            return matcher.group(1);
        }

        if (rawName.isBlank()) {
            return null;
        }

        return rawName.split("\\s+", 2)[0];
    }

    private List<PageTreeElementAttributeDto> parseAttrs(String rawAttrs) {
        List<PageTreeElementAttributeDto> attrs = new ArrayList<>();

        Matcher matcher = Pattern.compile("\\[([^\\]]+)]").matcher(rawAttrs);

        while (matcher.find()) {
            String rawAttr = matcher.group(1);

            String[] attrParts = rawAttr.split("[=:]", 2);

            PageTreeElementAttributeDto attribute = new PageTreeElementAttributeDto();
            attribute.setName(attrParts[0].trim());
            attribute.setValue(
                    attrParts.length > 1
                        ? attrParts[1].trim().replaceAll("^\"|\"$", "")
                        : null
            );

            attrs.add(attribute);
        }

        return attrs;
    }

    private <T> void publishEvent(T data, String message) {
        eventDispatcher.publish(
                new SystemEventDto<>(
                        AnalyzePageTree.class,
                        data,
                        message
                )
        );
    }
}
