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
    public CompareTreesDto compare(
            PageTreeDto prevTree,
            PageTreeDto currentTree
    ) {
        Set<PageTreeElementWithParentAndNoAttrs> checkedCurrentAnalyzeElements = new HashSet<>();
        List<PageTreeElementWithParentDto> modifiedElements = new ArrayList<>();
        List<PageTreeElementWithParentDto> existingElements = new ArrayList<>();
        List<PageTreeElementWithParentDto> notExistingElements = new ArrayList<>();
        List<PageTreeElementWithParentDto> newElements = new ArrayList<>();

        Map<PageTreeElementKeyDto, PageTreeElementDto> currentElementsMap = this.listToMap(currentTree.getElements());

        this.checkElementsTree(
                prevTree.getElements(), currentElementsMap,
                null,

                modifiedElements,
                existingElements,
                checkedCurrentAnalyzeElements,
                notExistingElements
        );

        this.formateNewElementsList(
                newElements,

                checkedCurrentAnalyzeElements,
                currentTree
        );

        return new CompareTreesDto(
            modifiedElements,
                existingElements,
                notExistingElements,
                newElements
        );
    }

    private void formateNewElementsList(
            List<PageTreeElementWithParentDto> newElements,

            Set<PageTreeElementWithParentAndNoAttrs> checkedCurrentAnalyzeElements,
            PageTreeDto currentTree
    ) {
        for(PageTreeElementDto currentElement : currentTree.getElements()) {
            this.checkNewElement(
                    currentElement,
                    null,
                    checkedCurrentAnalyzeElements,
                    newElements
            );
        }
    }

    private void checkNewElementsTree(
            PageTreeElementDto currentElement,
            Set<PageTreeElementWithParentAndNoAttrs> checkedCurrentAnalyzeElements,
            List<PageTreeElementWithParentDto> newElements
    ) {
        for(PageTreeElementDto childrenElement : currentElement.getChildren()) {
            this.checkNewElement(
                    childrenElement,
                    new PageTreeElementKeyDto(
                            currentElement.getRole(),
                            currentElement.getName()
                    ),
                    checkedCurrentAnalyzeElements,
                    newElements
            );
        }
    }

    private void checkNewElement(
            PageTreeElementDto currentElement,
            PageTreeElementKeyDto parentKey,
            Set<PageTreeElementWithParentAndNoAttrs> checkedCurrentAnalyzeElements,
            List<PageTreeElementWithParentDto> newElements
    ) {
        PageTreeElementWithParentAndNoAttrs currentElementWithParentAndNoAttrs = new PageTreeElementWithParentAndNoAttrs(
                currentElement.getRole(),
                currentElement.getName(),
                currentElement.getRef(),
                parentKey
        );

        if(checkedCurrentAnalyzeElements.contains(currentElementWithParentAndNoAttrs)) {
            this.checkNewElementsTree(
                    currentElement,
                    checkedCurrentAnalyzeElements,
                    newElements
            );
        } else {
            PageTreeElementWithParentDto currentElementWithParent = new PageTreeElementWithParentDto(
                    currentElement.getRole(),
                    currentElement.getName(),
                    currentElement.getRef(),
                    currentElement.getAttributes(),
                    parentKey
            );
            newElements.add(currentElementWithParent);

            this.checkNewElementsTree(
                    currentElement,
                    checkedCurrentAnalyzeElements,
                    newElements
            );
        }
    }

    private void checkElementsTree(
            List<PageTreeElementDto> prevElementsTree,
            Map<PageTreeElementKeyDto, PageTreeElementDto> currentElementsTreeMap,
            PageTreeElementKeyDto parentKey,

            List<PageTreeElementWithParentDto> modifiedElements,
            List<PageTreeElementWithParentDto> existingElements,
            Set<PageTreeElementWithParentAndNoAttrs> checkedCurrentAnalyzeElements,
            List<PageTreeElementWithParentDto> notExistingElements
            ) {
        for(PageTreeElementDto prevElement : prevElementsTree) {
            PageTreeElementKeyDto prevElementKey = new PageTreeElementKeyDto();
            prevElementKey.setName(prevElement.getName());
            prevElementKey.setRole(prevElement.getRole());

            PageTreeElementDto fountCurrentElement = currentElementsTreeMap.get(prevElementKey);
            this.checkElement(
                fountCurrentElement,
                prevElement,
                parentKey,

                modifiedElements,
                existingElements,
                checkedCurrentAnalyzeElements,
                notExistingElements
            );
        }
    }

    private void checkElement(
            PageTreeElementDto foundCurrentElement,
            PageTreeElementDto prevElement,
            PageTreeElementKeyDto parentKey,

            List<PageTreeElementWithParentDto> modifiedElements,
            List<PageTreeElementWithParentDto> existingElements,
            Set<PageTreeElementWithParentAndNoAttrs> checkedCurrentAnalyzeElements,
            List<PageTreeElementWithParentDto> notExistingElements
    ) {
        PageTreeElementWithParentDto prevElementWithParent = new PageTreeElementWithParentDto(
                prevElement.getRole(),
                prevElement.getName(),
                prevElement.getRef(),
                prevElement.getAttributes(),
                parentKey
        );
        if(foundCurrentElement != null) {
            PageTreeElementWithParentDto currentElement = new PageTreeElementWithParentDto(
                    foundCurrentElement.getRole(),
                    foundCurrentElement.getName(),
                    foundCurrentElement.getRef(),
                    foundCurrentElement.getAttributes(),
                    parentKey
            );
            if(isAttributesModified(foundCurrentElement, prevElement)) {
                modifiedElements.add(currentElement);
            } else {
                existingElements.add(currentElement);
            }

            checkedCurrentAnalyzeElements.add(new PageTreeElementWithParentAndNoAttrs(
                    currentElement.getRole(),
                    currentElement.getName(),
                    foundCurrentElement.getRef(),
                    currentElement.getParent()
            ));

            if (prevElement.getChildren().isEmpty()) {
                return;
            }

            Map<PageTreeElementKeyDto, PageTreeElementDto> childrenCurrentElementsMap = this.listToMap(foundCurrentElement.getChildren());
            PageTreeElementKeyDto currentElementParentKey = new PageTreeElementKeyDto();
            currentElementParentKey.setName(currentElement.getName());
            currentElementParentKey.setRole(currentElement.getRole());

            this.checkElementsTree(
                    prevElement.getChildren(), childrenCurrentElementsMap,
                    currentElementParentKey,

                    modifiedElements,
                    existingElements,
                    checkedCurrentAnalyzeElements,
                    notExistingElements
            );
        } else {
            notExistingElements.add(prevElementWithParent);
        }
    }

    private Map<PageTreeElementKeyDto, PageTreeElementDto> listToMap(List<PageTreeElementDto> elements) {
        Map<PageTreeElementKeyDto, PageTreeElementDto> elementsMap = new HashMap<>();

        for(PageTreeElementDto currentElement : elements) {
            PageTreeElementKeyDto key = new PageTreeElementKeyDto();
            key.setName(currentElement.getName());
            key.setRole(currentElement.getRole());
            elementsMap.put(key, currentElement);
        }

        return elementsMap;
    }

    private boolean isAttributesModified(PageTreeElementDto currentElement, PageTreeElementDto prevElement) {
        return !new HashSet<>(currentElement.getAttributes())
                .equals(new HashSet<>(prevElement.getAttributes()));
    }
}
