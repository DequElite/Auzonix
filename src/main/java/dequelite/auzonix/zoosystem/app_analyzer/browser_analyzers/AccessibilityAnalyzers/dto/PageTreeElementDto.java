package dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.dto;

import com.microsoft.playwright.options.AriaRole;
import dequelite.auzonix.zoosystem.app_analyzer.dto.Role;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class PageTreeElementDto {
    //info: there we need to use AriaRole instead of the custom Role, `cause access. tree can have different roles
    private AriaRole role;
    private String name;
    private String ref;
    private List<PageTreeElementAttributeDto> attributes;
    private List<PageTreeElementDto> children;
}
