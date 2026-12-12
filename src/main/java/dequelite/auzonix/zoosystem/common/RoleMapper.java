package dequelite.auzonix.zoosystem.common;

import com.microsoft.playwright.options.AriaRole;
import dequelite.auzonix.zoosystem.app_analyzer.dto.ActionType;
import dequelite.auzonix.zoosystem.app_analyzer.dto.Role;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class RoleMapper {
    public static final Map<Role, AriaRole> rolesToAria = Map.ofEntries(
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
            Map.entry(Role.SPINBUTTON, AriaRole.SPINBUTTON),
            Map.entry(Role.GENERIC, AriaRole.GENERIC)
    );

    public static final Map<Role, List<ActionType>> availableRoleActions = Map.of(
            Role.BUTTON, List.of(ActionType.CLICK),
            Role.LINK, List.of(ActionType.CLICK),
            Role.TEXTBOX, List.of(ActionType.FILL),
            Role.SPINBUTTON, List.of(ActionType.FILL),
            Role.CHECKBOX, List.of(ActionType.CHECK, ActionType.UNCHECK),
            Role.RADIO, List.of(ActionType.CHECK),
            Role.SWITCH, List.of(ActionType.CHECK, ActionType.UNCHECK),
            Role.COMBOBOX, List.of(ActionType.SELECTOPTION),
            Role.OPTION, List.of(ActionType.SELECTOPTION)
    );

    public static AriaRole getRoleToAria(Role role) {
        return rolesToAria.get(role);
    }

    public static Role getAriaToRole(AriaRole ariaRole) {
        return rolesToAria.entrySet().stream()
                .filter(e -> e.getValue() == ariaRole)
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);
    }
}
