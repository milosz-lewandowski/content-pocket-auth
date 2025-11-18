package pl.mewash.contentpocketauth.auth.model.req;

import jakarta.annotation.Nullable;
import pl.mewash.contentpocketauth.auth.model.Activation;
import pl.mewash.contentpocketauth.auth.model.PermanentActivation;
import pl.mewash.contentpocketauth.auth.model.TemporaryActivation;

public record GrantActivationRequest(String usernameOrEmail,
                                     GrantedActivationType grantedActivationType,
                                     @Nullable TemporaryActivation.Period period,
                                     @Nullable String selectedCode) {
    public enum GrantedActivationType {
        SELECTED,
        PERMANENT,
        TEMPORARY;

        public Class<? extends Activation> getActivationClass() {
            return switch (this) {
                case PERMANENT -> PermanentActivation.class;
                case TEMPORARY -> TemporaryActivation.class;
                case SELECTED -> Activation.class;
            };
        }
    }
}
