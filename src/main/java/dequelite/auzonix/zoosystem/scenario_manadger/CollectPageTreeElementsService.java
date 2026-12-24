package dequelite.auzonix.zoosystem.scenario_manadger;

import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.dto.PageTreeElementDto;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.dto.PageTreeElementKeyDto;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class CollectPageTreeElementsService {
    public void collectPageElements(
            List<PageTreeElementDto> elements,
            Map<String, PageTreeElementDto> result
    ) {
        if (elements == null) {
            return;
        }

        for (PageTreeElementDto element : elements) {
            String elementRef = element.getRef();

            result.put(elementRef, element);

            collectPageElements(element.getChildren(), result);
        }
    }
}
