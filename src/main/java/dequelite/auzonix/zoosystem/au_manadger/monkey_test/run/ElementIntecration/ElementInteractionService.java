package dequelite.auzonix.zoosystem.au_manadger.monkey_test.run.ElementIntecration;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import dequelite.auzonix.zoosystem.app_analyzer.dto.Role;
import dequelite.auzonix.zoosystem.error_collector.dto.TestErrorDto;
import dequelite.auzonix.zoosystem.scenario_manadger.dto.ChSStepDto;
import dequelite.auzonix.zoosystem.scenario_manadger.dto.ChaosScenarioDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@RequiredArgsConstructor
public class ElementInteractionService {

    private final LocatorService locatorService;
    private final ActService actService;

    public void interactWithElement(
            ChSStepDto step,
            int totalSteps,
            Page page,
            List<TestErrorDto> errors,
            ChaosScenarioDto chaosScenario,
            UUID testId,
            AtomicInteger currentStepNumber
    ) {
        AriaRole role = this.getAriaRole(step.targetElement().role());

        Locator locator = this.locatorService.locateElement(
                step,
                page,
                role,
                totalSteps,
                errors
        );

        this.actService.actElement(
                step,
                locator,
                totalSteps,
                role,
                errors,
                chaosScenario.id(),
                testId,
                currentStepNumber.get()
        );
    }

    private AriaRole getAriaRole(Role role) {
        return switch (role) {
            case BUTTON -> AriaRole.BUTTON;
            case LINK -> AriaRole.LINK;
            case TEXTBOX -> AriaRole.TEXTBOX;
            case HEADING -> AriaRole.HEADING;
            case CHECKBOX -> AriaRole.CHECKBOX;
            case RADIO -> AriaRole.RADIO;
            case SWITCH -> AriaRole.SWITCH;
            case COMBOBOX -> AriaRole.COMBOBOX;
            case OPTION -> AriaRole.OPTION;
            case SPINBUTTON -> AriaRole.SPINBUTTON;
            case PARAGRAPH -> throw new IllegalArgumentException(
                    "PARAGRAPH does not have a corresponding AriaRole"
            );
        };
    }
}
