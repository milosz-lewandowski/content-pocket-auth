package pl.mewash.contentpocketauth.auth.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import pl.mewash.contentpocketauth.auth.model.User;
import pl.mewash.contentpocketauth.auth.model.dto.ActivationResult;
import pl.mewash.contentpocketauth.auth.model.resp.SelfActivationResponse;
import pl.mewash.contentpocketauth.auth.service.ActivationService;
import pl.mewash.contentpocketauth.auth.service.JwtService;
import pl.mewash.contentpocketauth.auth.service.UserService;

import java.security.Principal;

@RestController
@RequestMapping("/activation")
@RequiredArgsConstructor
public class ActivationController {

    private final JwtService jwtService;
    private final UserService userService;
    private final ActivationService activationService;

    @PostMapping("/request-code")
    public ResponseEntity<?> requestActivationCode(@RequestParam String requestMessage, Principal principal) {
        User currentUser = userService.findUserAndValidatePermissions(principal.getName());
        String responseMessage = activationService.requestActivationCode(requestMessage, currentUser);
        return ResponseEntity.ok(responseMessage);
    }

    @PostMapping("/self-activation")
    public ResponseEntity<?> activateCurrentUser(@RequestParam String activationCode, Principal principal) {
        User currentUser = userService.findUserAndValidatePermissions(principal.getName());
        ActivationResult result = activationService.activateUser(currentUser, activationCode);
        if (!result.activated()) return ResponseEntity.ok(result);

        String newToken = jwtService.generateToken(currentUser);
        return ResponseEntity.ok(new SelfActivationResponse(newToken, result));
    }

    // tests
    @PostMapping("/mail-to-admin-test")
    public ResponseEntity<?> testMailToAdmin(Principal principal) {
        User currentUser = userService.findUserAndValidatePermissions(principal.getName());

        String response = activationService
            .requestActivationCode("ContentPocket test", currentUser);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/debug/roles")
    public ResponseEntity<?> debugRoles(Authentication auth) {
        return ResponseEntity.ok(auth.getAuthorities());
    }
}
