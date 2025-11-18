package pl.mewash.contentpocketauth.auth.model.dto;

import pl.mewash.contentpocketauth.auth.model.User;

public record UserCreationResult(boolean created, User user, String errorReason) {

    public static UserCreationResult success(User createdUser) {
        return new UserCreationResult(true, createdUser, null);
    }
    public static UserCreationResult failure(String error) {
        return new UserCreationResult(false, null, error);
    }
}
