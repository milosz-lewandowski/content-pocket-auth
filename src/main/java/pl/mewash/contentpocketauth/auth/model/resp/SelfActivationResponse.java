package pl.mewash.contentpocketauth.auth.model.resp;

import pl.mewash.contentpocketauth.auth.model.dto.ActivationResult;

public record SelfActivationResponse(String token, ActivationResult result) {}
