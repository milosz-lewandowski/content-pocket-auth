package pl.mewash.contentpocketauth.auth.model.req;

import java.util.Optional;

public record RegisterRequest(String username, String email, String password, String activationCode) {
    public Optional<String> resolveActivationCode() {
        return (activationCode == null || activationCode.isBlank())
            ? Optional.empty()
            : Optional.of(activationCode);
    }
}