package dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AriaAnalyzers;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import dequelite.auzonix.zoosystem.app_analyzer.dto.*;
import dequelite.auzonix.zoosystem.browser_manadger.dto.BrowserSession;
import dequelite.auzonix.zoosystem.browser_manadger.dto.BrowserSettings;
import dequelite.auzonix.zoosystem.browser_manadger.factory.BrowserFactory;
import dequelite.auzonix.zoosystem.common.RoleMapper;
import dequelite.auzonix.zoosystem.error_collector.ErrorCollectorService;
import dequelite.auzonix.zoosystem.error_collector.dto.SystemErrorDto;
import dequelite.auzonix.zoosystem.event.disparcher.EventDispatcher;
import dequelite.auzonix.zoosystem.event.dto.SystemEventDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Deprecated
public class AnalyzeBrowserDiscoveryService {
    private final EventDispatcher eventDispatcher;
    private final ErrorCollectorService errorCollectorService;

    private final BrowserFactory browserFactory;

    public AnalyzedAppPageDto analyze(PageDto pageDto, BrowserSettings browserSettings) {
        AnalyzedAppPageDto analyzedPage = new AnalyzedAppPageDto(pageDto, 0, Map.of(Role.LINK, 0), List.of());

        try (BrowserSession browserSession = browserFactory.createSession(browserSettings)) {
            BrowserContext browserContext = browserSession.context();

            try (Page page = browserContext.newPage()) {
                page.navigate(pageDto.url());
                analyzedPage = analyzePage(page, pageDto);
            }

            publishEvent(null, "INFO Browser has been discovered: %s"
                    .formatted(analyzedPage));

            return analyzedPage;

        } catch (Exception e) {
            String reason = e.getMessage();

            this.errorCollectorService.addSystemError(
                    new SystemErrorDto(
                            AnalyzeBrowserDiscoveryService.class,
                            "ERROR [SCENARIO] FAILED at Browser Discovery| reason: %s"
                                    .formatted(
                                            reason
                                    ),
                            e
                    )
            );

            return analyzedPage;
        }
    }

    public AnalyzedAppPageDto analyzePage(
            Page page,
            PageDto pageDto
    ) {
        List<PageElementDto> foundElements = new ArrayList<>();
        Map<Role, Integer> elementsCountByRoles = new HashMap<>();

        for (Map.Entry<Role, AriaRole> entry : RoleMapper.rolesToAria.entrySet()) {
            Role role = entry.getKey();
            AriaRole ariaRole = entry.getValue();

            Locator locator = page.getByRole(ariaRole);
            int foundLocatorsCount = locator.count();

            elementsCountByRoles.put(
                    role, foundLocatorsCount
            );

            for (int i = 0; i < foundLocatorsCount; i++) {
                Locator element = locator.nth(i);

                List<ActionType> actions = RoleMapper.availableRoleActions.get(role);

                foundElements.add(
                        new PageElementDto(
                                role.name().toLowerCase() + "-" + i,
                                role,
                                new AttributesDto(
                                        element.innerText(),
                                        element.getAttribute("id"),
                                        element.getAttribute("placeholder"),
                                        element.getAttribute("name"),
                                        element.getAttribute("aria-label")
                                ),
                                actions
                        )
                );
            }
        }

        return new AnalyzedAppPageDto(
                pageDto,
                foundElements.size(),
                elementsCountByRoles,
                foundElements
        );
    }

    private <T> void publishEvent(T data, String message) {
        eventDispatcher.publish(
                new SystemEventDto<>(
                        AnalyzeBrowserDiscoveryService.class,
                        data,
                        message
                )
        );
    }
}
