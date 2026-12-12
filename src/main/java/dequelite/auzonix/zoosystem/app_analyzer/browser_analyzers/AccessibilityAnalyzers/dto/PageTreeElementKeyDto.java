package dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.dto;

import com.microsoft.playwright.options.AriaRole;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PageTreeElementKeyDto {
    private AriaRole role;
    private String name;
}
