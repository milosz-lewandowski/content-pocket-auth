package pl.mewash.contentpocketauth.auth.model.resp;

import pl.mewash.contentpocketauth.auth.model.dto.ActivationResult;
import pl.mewash.contentpocketauth.auth.model.dto.UserCreationResult;

public record RegisterResponse(boolean registered, UserDetails userDetails,
                               boolean activated, ActivationResult activationResult) {

    public static RegisterResponse registrationOnly(UserCreationResult userCreationResult) {
        return new RegisterResponse(
            userCreationResult.created(), UserDetails.fromCreationResult(userCreationResult),
            false, null);
    };
    public static RegisterResponse registrationAndActivation(UserCreationResult userCreationResult,
                                                             ActivationResult activationResult) {
        return new RegisterResponse(
            userCreationResult.created(), UserDetails.fromCreationResult(userCreationResult),
            activationResult.activated(), activationResult);
    };

    record UserDetails(boolean registered, String name, String email, String errorReason) {
        public static UserDetails fromCreationResult(UserCreationResult ucr) {
            var u = ucr.user();
            return new UserDetails(ucr.created(), u.getUsername(), u.getEmail(), ucr.errorReason());
        }
    }
}
