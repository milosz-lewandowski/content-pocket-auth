package pl.mewash.contentpocketauth.auth.model.resp;

import pl.mewash.contentpocketauth.auth.model.Role;

public record AuthResponse(String token, boolean success, String failureReason, String role) {
    public static AuthResponse success(String token, Role role) {
        return new AuthResponse(token, true, null, role.name());
    }
    public static AuthResponse failure(String reason) {
        return new AuthResponse(null, false, reason, null);
    }
}
