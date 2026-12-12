package dequelite.auzonix.zoosystem.common;

import com.microsoft.playwright.options.AriaRole;

import java.util.Optional;

public record RoleMappingResult(
        String rawRole,
        AriaRole resolvedRole,
        boolean fallbackUsed,
        String note
) {
    public static RoleMappingResult direct(String rawRole, AriaRole role) {
        return new RoleMappingResult(rawRole, role, false, null);
    }

    public static RoleMappingResult fallback(String rawRole, AriaRole role, String note) {
        return new RoleMappingResult(rawRole, role, true, note);
    }

    public static RoleMappingResult unmapped(String rawRole, String note) {
        return new RoleMappingResult(rawRole, null, false, note);
    }

    public Optional<AriaRole> toOptional() {
        return Optional.ofNullable(resolvedRole);
    }
}