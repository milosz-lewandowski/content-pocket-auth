package pl.mewash.contentpocketauth.auth.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.mewash.contentpocketauth.auth.model.dto.ActivationResult;
import pl.mewash.contentpocketauth.auth.model.req.ActivationRequest;
import pl.mewash.contentpocketauth.auth.model.req.GenerateCodesRequest;
import pl.mewash.contentpocketauth.auth.model.req.GrantActivationRequest;
import pl.mewash.contentpocketauth.auth.service.ActivationService;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminControllers {

    private final ActivationService activationService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/activate-account")
    public ResponseEntity<?> activateOtherUser(@RequestBody ActivationRequest req) {
        ActivationResult result = activationService
            .activateByUsernameOrEmail(req.usernameOrEmail(), req.activationCode());
        return ResponseEntity.ok(result);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/grant-code")
    public ResponseEntity<?> sendCode(@RequestBody GrantActivationRequest req) {
        return ResponseEntity.ok(activationService.grantCode(req));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/generate-codes")
    public ResponseEntity<?> sendCode(@RequestBody GenerateCodesRequest req) {
        return ResponseEntity.ok(activationService.generateMultipleActivations(req));
    }
}
// needed web security or method security? what annotations config?
// how does it cooperate when u have both pre authorize and security matchers?
// what is proper way of either embedding roles into jwt or resolving role on get user?