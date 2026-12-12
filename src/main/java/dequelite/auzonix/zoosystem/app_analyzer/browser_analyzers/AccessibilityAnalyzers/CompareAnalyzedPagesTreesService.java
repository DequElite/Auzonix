package dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers;

import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.dto.*;
import dequelite.auzonix.zoosystem.app_analyzer.dto.PageElementDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CompareAnalyzedPagesTreesService {
    public void compare(
            PageTreeDto prevTree,
            PageTreeDto currentTree
    ) {
        Set<PageTreeElementWithParentDto> checkedCurrentAnalyzeElements = new HashSet<>();
        List<PageTreeElementWithParentDto> modifiedElements = new ArrayList<>();
        List<PageTreeElementWithParentDto> existingElements = new ArrayList<>();
        List<PageTreeElementWithParentDto> notExistingElements = new ArrayList<>();
        List<PageTreeElementWithParentDto> newElements = new ArrayList<>();

        Map<PageTreeElementKeyDto, PageTreeElementDto> currentElementsMap = new HashMap<>();

        for(PageTreeElementDto currentElement : currentTree.getElements()) {
            PageTreeElementKeyDto key = new PageTreeElementKeyDto();
            key.setName(currentElement.getName());
            key.setRole(currentElement.getRole());
            currentElementsMap.put(key, currentElement);
        }

        for(PageTreeElementDto prevElement : prevTree.getElements()) {
            PageTreeElementKeyDto key = new PageTreeElementKeyDto();
            key.setName(prevElement.getName());
            key.setRole(prevElement.getRole());

            PageTreeElementDto currentElement = currentElementsMap.get(key);
        }


    }

    private void check(
            PageTreeElementDto foundCurrentElement,
            PageTreeElementDto prevElement,
            PageTreeElementKeyDto parentKey,

            List<PageTreeElementWithParentDto> modifiedElements,
            List<PageTreeElementWithParentDto> existingElements,
            Set<PageTreeElementWithParentDto> checkedCurrentAnalyzeElements,
            List<PageTreeElementWithParentDto> notExistingElements
    ) {
        PageTreeElementWithParentDto prevElementWithParent = new PageTreeElementWithParentDto(
                prevElement.getRole(),
                prevElement.getName(),
                prevElement.getAttributes(),
                parentKey
        );
        if(foundCurrentElement != null) {
            PageTreeElementWithParentDto currentElement = new PageTreeElementWithParentDto(
                    foundCurrentElement.getRole(),
                    foundCurrentElement.getName(),
                    foundCurrentElement.getAttributes(),
                    parentKey
            );
            if(isAttributesMidified(foundCurrentElement, prevElement)) {
                modifiedElements.add(currentElement);
            } else {
                existingElements.add(currentElement);
            }

            checkedCurrentAnalyzeElements.add(currentElement);
        } else {
            notExistingElements.add(prevElementWithParent);
        }
    }

    private boolean isAttributesMidified(PageTreeElementDto currentElement, PageTreeElementDto prevElement) {
        return !new HashSet<>(currentElement.getAttributes())
                .equals(new HashSet<>(prevElement.getAttributes()));


    }
}
