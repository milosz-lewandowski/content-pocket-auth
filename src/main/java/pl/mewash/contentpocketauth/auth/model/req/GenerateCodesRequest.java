package pl.mewash.contentpocketauth.auth.model.req;

import jakarta.annotation.Nullable;
import pl.mewash.contentpocketauth.auth.model.Activation;
import pl.mewash.contentpocketauth.auth.model.TemporaryActivation;

public record GenerateCodesRequest(int quantity,
                                   Activation.Type activationType,
                                   @Nullable TemporaryActivation.Period period) {
}
