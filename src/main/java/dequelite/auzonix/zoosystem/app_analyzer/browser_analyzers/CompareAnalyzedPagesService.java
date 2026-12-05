package dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers;

import com.microsoft.playwright.options.AriaRole;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.dto.ComparedPagesDto;
import dequelite.auzonix.zoosystem.app_analyzer.dto.AnalyzedAppPageDto;
import dequelite.auzonix.zoosystem.app_analyzer.dto.PageElementDto;
import dequelite.auzonix.zoosystem.app_analyzer.dto.Role;
import dequelite.auzonix.zoosystem.au_manadger.monkey_test.run.RunMonkeyTestService;
import dequelite.auzonix.zoosystem.event.disparcher.EventDispatcher;
import dequelite.auzonix.zoosystem.event.dto.SystemEventDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CompareAnalyzedPagesService {
    private final EventDispatcher eventDispatcher;

    private final Map<Role, AriaRole> rolesToFind = Map.ofEntries(
            Map.entry(Role.BUTTON, AriaRole.BUTTON),
            Map.entry(Role.LINK, AriaRole.LINK),
            Map.entry(Role.TEXTBOX, AriaRole.TEXTBOX),
            Map.entry(Role.HEADING, AriaRole.HEADING),
            Map.entry(Role.PARAGRAPH, AriaRole.PARAGRAPH),
            Map.entry(Role.CHECKBOX, AriaRole.CHECKBOX),
            Map.entry(Role.RADIO, AriaRole.RADIO),
            Map.entry(Role.SWITCH, AriaRole.SWITCH),
            Map.entry(Role.COMBOBOX, AriaRole.COMBOBOX),
            Map.entry(Role.OPTION, AriaRole.OPTION),
            Map.entry(Role.SPINBUTTON, AriaRole.SPINBUTTON)
    );

    public ComparedPagesDto compare(
            AnalyzedAppPageDto prevAnalyze,
            AnalyzedAppPageDto currentAnalyze
    ) {
        publishEvent(
                null,
                "Starting comparison of analyzed pages."
        );

        List<PageElementDto> existingElements = new ArrayList<>();
        List<PageElementDto> notExistingElements = new ArrayList<>();

        for(Map.Entry<Role, AriaRole> entry : rolesToFind.entrySet()) {
            Role role = entry.getKey();

            List<PageElementDto> prevElements = prevAnalyze.elements().stream()
                    .filter(el -> el.role().equals(role))
                    .toList();

            List<PageElementDto> currentElements = currentAnalyze.elements().stream()
                    .filter(el -> el.role().equals(role))
                    .toList();

            publishEvent(
                    null,
                    "Comparing elements with role %s. Previous: %d, current: %d."
                            .formatted(role, prevElements.size(), currentElements.size())
            );

            for (PageElementDto prevEl : prevElements) {
                boolean exists = currentElements.stream()
                        .anyMatch(currentEl -> isSimilar(prevEl, currentEl));

                if (exists) {
                    existingElements.add(prevEl);
                } else {
                    notExistingElements.add(prevEl);
                }
            }
        }

        List<PageElementDto> newElements = currentAnalyze.elements().stream()
                .filter(currentEl -> prevAnalyze.elements().stream()
                        .noneMatch(prevEl -> isSimilar(prevEl, currentEl)))
                .toList();

        publishEvent(
                null,
                "Page comparison completed. Existing: %d, removed: %d, new: %d."
                        .formatted(
                                existingElements.size(),
                                notExistingElements.size(),
                                newElements.size()
                        )
        );

        return new ComparedPagesDto(existingElements, notExistingElements, newElements);
    }

    private boolean isSimilar(PageElementDto first, PageElementDto second) {
        return Objects.equals(first.role(), second.role())
                && Objects.equals(
                first.attributes().content(),
                second.attributes().content()
        )
                && Objects.equals(
                first.attributes().name(),
                second.attributes().name()
        )
                && Objects.equals(
                first.attributes().placeholder(),
                second.attributes().placeholder()
        );
    }

    private <T> void publishEvent(T data, String message) {
        eventDispatcher.publish(
                new SystemEventDto<>(
                        CompareAnalyzedPagesService.class,
                        data,
                        message
                )
        );
    }

}
