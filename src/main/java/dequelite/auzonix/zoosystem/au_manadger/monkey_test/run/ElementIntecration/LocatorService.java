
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

    public Locator locateElement(
            ChSStepDto step,
            Page page,
            List<TestErrorDto> errors
    ) {
        try {
            return page.getByRef(step.targetElement().ref());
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
}
