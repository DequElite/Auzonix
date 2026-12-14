package dequelite.auzonix.zoosystem.scenario_manadger.dto;

import com.microsoft.playwright.options.AriaRole;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.dto.PageTreeElementAttributeDto;
import dequelite.auzonix.zoosystem.app_analyzer.dto.AttributesDto;
import dequelite.auzonix.zoosystem.app_analyzer.dto.Role;

import java.util.List;

public record ChSTargetElementDto(
        AriaRole role,
        String name,
        List<PageTreeElementAttributeDto> attributes
) {
}
