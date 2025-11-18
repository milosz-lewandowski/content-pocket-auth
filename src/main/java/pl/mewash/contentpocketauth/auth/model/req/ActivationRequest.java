package pl.mewash.contentpocketauth.auth.model.req;

public record ActivationRequest(String activationCode, String usernameOrEmail) {
}
