package dequelite.auzonix.zoosystem.au_manadger.monkey_test.run.ElementIntecration;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import dequelite.auzonix.zoosystem.au_manadger.monkey_test.run.MonkeyTestState;
import dequelite.auzonix.zoosystem.au_manadger.monkey_test.run.dto.MonkeyTestSpec;
import dequelite.auzonix.zoosystem.scenario_manadger.dto.ChSStepDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ElementInteractionService {

    private final LocatorService locatorService;
    private final ActService actService;

    public void interactWithElement(
            ChSStepDto step,
            MonkeyTestState state,
            MonkeyTestSpec spec,
            Page page
    ) {
        AriaRole role = step.targetElement().role();

        Locator locator = this.locatorService.locateElement(
                step,
                page,
                role,
                state.getErrors()
        );

        this.actService.actElement(
                step,
                locator,
                role,
                spec,
                state
        );
    }

}
