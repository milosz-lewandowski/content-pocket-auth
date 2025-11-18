package pl.mewash.contentpocketauth.auth.model.dto;

import pl.mewash.contentpocketauth.auth.model.User;

public record ActivationResult(boolean activated,
                               String activeUntil,
                               boolean codeUsed,
                               String errorReason) {

    // --- success response ---
    public static ActivationResult activated(User user) {
        String expiration = user.getActivationExpiryDate() == null
            ? "Permanent activation"
            : user.getActivationExpiryDate().toString();
        return new ActivationResult(true, expiration, true, null);
    }

    // --- invalid user response ---
    public static ActivationResult userNotFound(String usernameOrEmail) {
        return new ActivationResult(false, "Not Activated", false,
            "User could not be found with given username or email: " + usernameOrEmail);
    }

    public static ActivationResult userAlreadyPermanent() {
        return new ActivationResult(true, "Permanent activation",
            false, "User already has permanent activation");
    }

    // --- invalid code responses ---
    private static ActivationResult failedByCode(String errorReason) {
        return new ActivationResult(false, "Not Activated", false, errorReason);
    }
    public static ActivationResult invalidCode() {return failedByCode("Invalid Activation Code");}
    public static ActivationResult codeAlreadyUsed() {return failedByCode("Activation Code already used");}



}
