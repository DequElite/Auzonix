package dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AriaAnalyzers;

import com.microsoft.playwright.options.AriaRole;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AriaAnalyzers.dto.ComparedPagesDto;
import dequelite.auzonix.zoosystem.app_analyzer.dto.AnalyzedAppPageDto;
import dequelite.auzonix.zoosystem.app_analyzer.dto.PageElementDto;
import dequelite.auzonix.zoosystem.app_analyzer.dto.Role;
import dequelite.auzonix.zoosystem.common.RoleMapper;
import dequelite.auzonix.zoosystem.event.disparcher.EventDispatcher;
import dequelite.auzonix.zoosystem.event.dto.SystemEventDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
@Deprecated
public class CompareAnalyzedPagesService {
    private final EventDispatcher eventDispatcher;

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

        for(Map.Entry<Role, AriaRole> entry : RoleMapper.rolesToAria.entrySet()) {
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
