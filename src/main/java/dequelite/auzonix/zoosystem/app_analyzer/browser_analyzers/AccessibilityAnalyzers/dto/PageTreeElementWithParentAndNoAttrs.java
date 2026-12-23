package dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.dto;

import com.microsoft.playwright.options.AriaRole;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode
public class PageTreeElementWithParentAndNoAttrs {
    private AriaRole role;
    private String name;
    private String ref;
    private PageTreeElementKeyDto parent;
}
