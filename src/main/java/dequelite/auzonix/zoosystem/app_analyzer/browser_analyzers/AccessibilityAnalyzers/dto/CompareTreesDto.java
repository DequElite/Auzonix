package dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.dto;

import java.util.ArrayList;
import java.util.List;

public record CompareTreesDto(
        List<PageTreeElementWithParentDto> modifiedElements ,
        List<PageTreeElementWithParentDto> existingElements ,
        List<PageTreeElementWithParentDto> notExistingElements ,
        List<PageTreeElementWithParentDto> newElements
) {
}
