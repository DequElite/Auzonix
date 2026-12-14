
package dequelite.auzonix.zoosystem.au_manadger.monkey_test.run.ElementIntecration;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.dto.PageTreeElementAttributeDto;
import dequelite.auzonix.zoosystem.app_analyzer.dto.AttributesDto;
import dequelite.auzonix.zoosystem.error_collector.dto.ErrorType;
import dequelite.auzonix.zoosystem.error_collector.dto.TestErrorDto;
import dequelite.auzonix.zoosystem.scenario_manadger.dto.ChSStepDto;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class LocatorService {

    private static final List<String> ATTRIBUTE_PRIORITY = List.of(
            "id",
            "data-testid",
            "data-test",
            "data-cy",
            "name",
            "placeholder",
            "aria-label",
            "title"
    );

    public Locator locateElement(
            ChSStepDto step,
            Page page,
            AriaRole role,
            List<TestErrorDto> errors
    ) {
        try {
            Locator locator = ariaLocator(step, page, role);

            if (locator != null) {
                return locator;
            }

            locator = attributesLocator(step, page);

            if (locator != null) {
                return locator;
            }

            throw new RuntimeException("LOCATOR NOT FOUND");

        } catch (RuntimeException exception) {
            TestErrorDto errorDto = new TestErrorDto(
                    ErrorType.PLAYWRIGHT,
                    step.stepNumber(),
                    "Element search failed: %s: %s"
                            .formatted(
                                    exception.getClass().getSimpleName(),
                                    exception.getMessage()
                            )
            );

            errors.add(errorDto);

            throw exception;

        }
    }

    private Locator ariaLocator(
            ChSStepDto step,
            Page page,
            AriaRole role
    ) {
        Locator locator = page.getByRole(
                role,
                new Page.GetByRoleOptions()
                        .setName(step.targetElement().name())
        );

        int count = locator.count();

        if (count == 1) {
            return locator;
        }

        return null;
    }

    private Locator attributesLocator(
            ChSStepDto step,
            Page page
    ) {
        List<PageTreeElementAttributeDto> attributes =
                step.targetElement().attributes();

        if (attributes == null || attributes.isEmpty()) {
            return null;
        }

        Map<String, String> availableAttributes = new HashMap<>();

        for (PageTreeElementAttributeDto attribute : attributes) {
            if (attribute == null
                    || attribute.getName() == null
                    || attribute.getValue() == null
                    || attribute.getValue().isBlank()) {
                continue;
            }

            if (ATTRIBUTE_PRIORITY.contains(attribute.getName())) {
                availableAttributes.putIfAbsent(
                        attribute.getName(),
                        attribute.getValue()
                );
            }
        }

        List<String> selectors = new ArrayList<>();

        for (String attributeName : ATTRIBUTE_PRIORITY) {
            String value = availableAttributes.get(attributeName);

            if (value != null) {
                selectors.add(attributeSelector(attributeName, value));
            }
        }

        for (String selector : selectors) {
            Locator locator = page.locator(selector);

            if (uniqueVisible(locator)) {
                return locator;
            }
        }

        for (int i = 0; i < selectors.size(); i++) {
            for (int j = i + 1; j < selectors.size(); j++) {

                String selector = selectors.get(i) + selectors.get(j);

                Locator locator = page.locator(selector);

                if (uniqueVisible(locator)) {
                    return locator;
                }
            }
        }

        return null;
    }

    private String attributeSelector(
            String name,
            String value
    ) {
        return "[%s=%s]".formatted(name, cssString(value));
    }

    private String cssString(String value) {
        String escaped = value
                .replace("\\", "\\\\")
                .replace("'", "\\'")
                .replace("\n", "\\a ")
                .replace("\r", "\\d ");

        return "'" + escaped + "'";
    }

    private boolean uniqueVisible(Locator locator) {
        return locator.count() == 1 && locator.isVisible();
    }

}
