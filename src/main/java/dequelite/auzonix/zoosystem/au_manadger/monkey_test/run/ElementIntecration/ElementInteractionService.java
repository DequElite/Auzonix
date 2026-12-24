package dequelite.auzonix.zoosystem.au_manadger.monkey_test.run.ElementIntecration;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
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
        Locator locator = this.locatorService.locateElement(
                step,
                page,
                state.getErrors()
        );

        this.actService.actElement(
                step,
                locator,
                spec,
                state
        );
    }

}
