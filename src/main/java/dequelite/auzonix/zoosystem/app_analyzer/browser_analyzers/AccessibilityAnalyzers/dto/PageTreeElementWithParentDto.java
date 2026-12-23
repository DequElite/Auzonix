package dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.dto;

import com.microsoft.playwright.options.AriaRole;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class PageTreeElementWithParentDto {
    private AriaRole role;
    private String name;
    private String ref;
    private List<PageTreeElementAttributeDto> attributes;
    private PageTreeElementKeyDto parent;
}

