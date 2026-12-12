package dequelite.auzonix.zoosystem.common;

import com.microsoft.playwright.options.AriaRole;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@Component
public class AccessibilityRoleMapper {

    private static final Map<String, AriaRole> ALIAS_TO_ARIA_ROLE = Map.ofEntries(
            Map.entry("COMBOBOX", AriaRole.COMBOBOX),
            Map.entry("SEARCHBOX", AriaRole.SEARCHBOX),
            Map.entry("SPINBUTTON", AriaRole.SPINBUTTON),
            Map.entry("TEXTBOX", AriaRole.TEXTBOX),
            Map.entry("CHECKBOX", AriaRole.CHECKBOX),
            Map.entry("RADIO", AriaRole.RADIO),
            Map.entry("SWITCH", AriaRole.SWITCH),
            Map.entry("MENUITEM", AriaRole.MENUITEM),
            Map.entry("MENUITEMCHECKBOX", AriaRole.MENUITEMCHECKBOX),
            Map.entry("MENUITEMRADIO", AriaRole.MENUITEMRADIO),
            Map.entry("TABPANEL", AriaRole.TABPANEL),
            Map.entry("TABLIST", AriaRole.TABLIST),
            Map.entry("TREEITEM", AriaRole.TREEITEM),
            Map.entry("GRIDCELL", AriaRole.GRIDCELL),
            Map.entry("COLUMNHEADER", AriaRole.COLUMNHEADER),
            Map.entry("ROWHEADER", AriaRole.ROWHEADER),
            Map.entry("ALERTDIALOG", AriaRole.ALERTDIALOG),
            Map.entry("RADIOGROUP", AriaRole.RADIOGROUP)
    );

    private static final Map<String, AriaRole> ANALOG_FALLBACKS = Map.ofEntries(
            Map.entry("TEXT", AriaRole.PARAGRAPH),
            Map.entry("STATIC_TEXT", AriaRole.PARAGRAPH),
            Map.entry("INLINE_TEXT_BOX", AriaRole.PARAGRAPH),
            Map.entry("LABEL_TEXT", AriaRole.PARAGRAPH),
            Map.entry("DESCRIPTION_LIST", AriaRole.LIST),
            Map.entry("DESCRIPTION_LIST_TERM", AriaRole.TERM),
            Map.entry("DESCRIPTION_LIST_DETAIL", AriaRole.DEFINITION),
            Map.entry("ROOTWEBAREA", AriaRole.GENERIC),
            Map.entry("WEBAREA", AriaRole.GENERIC),
            Map.entry("CONTAINER", AriaRole.GENERIC),
            Map.entry("SECTION", AriaRole.REGION),
            Map.entry("HEADER", AriaRole.BANNER),
            Map.entry("FOOTER", AriaRole.CONTENTINFO),
            Map.entry("NAV", AriaRole.NAVIGATION),
            Map.entry("IFRAME", AriaRole.GENERIC),
            Map.entry("POPUP_BUTTON", AriaRole.BUTTON),
            Map.entry("TOGGLE_BUTTON", AriaRole.BUTTON),
            Map.entry("COLOR_WELL", AriaRole.TEXTBOX),
            Map.entry("DATE_TIME", AriaRole.TEXTBOX),
            Map.entry("IMAGE", AriaRole.IMG)
    );

    public static RoleMappingResult mapWithDetails(String rawRole) {
        if (rawRole == null || rawRole.isBlank()) {
            return RoleMappingResult.unmapped(rawRole, "Empty or null role");
        }

        String trimmed = rawRole.trim();
        if (trimmed.startsWith("/")) {
            return RoleMappingResult.unmapped(rawRole, "Snapshot metadata entry, not an ARIA role");
        }

        String normalized = trimmed
                .toUpperCase(Locale.ROOT)
                .replace('-', '_')
                .replace(' ', '_');

        AriaRole direct = tryValueOf(normalized);
        if (direct != null) {
            return RoleMappingResult.direct(rawRole, direct);
        }

        AriaRole alias = ALIAS_TO_ARIA_ROLE.get(normalized);
        if (alias != null) {
            return RoleMappingResult.direct(rawRole, alias);
        }

        AriaRole analog = ANALOG_FALLBACKS.get(normalized);
        if (analog != null) {
            return RoleMappingResult.fallback(
                    rawRole,
                    analog,
                    "Mapped missing role '" + rawRole + "' to closest AriaRole." + analog.name()
            );
        }

        AriaRole heuristic = guessAnalogByHeuristics(normalized);
        if (heuristic != null) {
            return RoleMappingResult.fallback(
                    rawRole,
                    heuristic,
                    "Heuristic analog for '" + rawRole + "' -> AriaRole." + heuristic.name()
            );
        }

        return RoleMappingResult.unmapped(rawRole, "No matching AriaRole or analog found");
    }

    public static Optional<AriaRole> mapToAriaRole(String rawRole) {
        return mapWithDetails(rawRole).toOptional();
    }

    private static AriaRole guessAnalogByHeuristics(String normalized) {
        if (normalized.contains("BUTTON")) {
            return AriaRole.BUTTON;
        }
        if (normalized.contains("TEXT") || normalized.contains("INPUT")) {
            return AriaRole.TEXTBOX;
        }
        if (normalized.contains("LINK")) {
            return AriaRole.LINK;
        }
        if (normalized.contains("HEADING") || normalized.contains("TITLE")) {
            return AriaRole.HEADING;
        }
        if (normalized.contains("LISTITEM") || normalized.contains("ITEM")) {
            return AriaRole.LISTITEM;
        }
        if (normalized.contains("LIST")) {
            return AriaRole.LIST;
        }
        if (normalized.contains("CELL")) {
            return AriaRole.CELL;
        }
        if (normalized.contains("ROW")) {
            return AriaRole.ROW;
        }
        return null;
    }

    private static AriaRole tryValueOf(String normalized) {
        try {
            return AriaRole.valueOf(normalized);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}