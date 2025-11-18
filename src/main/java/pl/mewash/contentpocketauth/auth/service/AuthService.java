package pl.mewash.contentpocketauth.auth.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import pl.mewash.contentpocketauth.auth.model.dto.ActivationResult;
import pl.mewash.contentpocketauth.auth.model.dto.UserCreationResult;
import pl.mewash.contentpocketauth.auth.model.req.RegisterRequest;
import pl.mewash.contentpocketauth.auth.model.resp.AuthResponse;
import pl.mewash.contentpocketauth.auth.model.resp.RegisterResponse;
import pl.mewash.contentpocketauth.auth.repo.UserRepo;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepo userRepo;
    private final UserService userService;
    private final PasswordEncoder encoder;

    private final JwtService jwtService;
    private final ActivationService activationService;


    public RegisterResponse register(RegisterRequest req) {
        Optional<String> activationCode = req.resolveActivationCode();

        UserCreationResult userCreationResult = userService
            .registerNewUser(req.username(), req.email(), req.password());

        if (activationCode.isEmpty() || !userCreationResult.created())
            return RegisterResponse.registrationOnly(userCreationResult);

        ActivationResult activationResult = activationService
            .activateUser(userCreationResult.user(), activationCode.get());

        return RegisterResponse.registrationAndActivation(userCreationResult, activationResult);
    }

    public AuthResponse login(String username, String password) {
        var user = userRepo.findByUsername(username).orElse(null);
        if (user == null) return AuthResponse.failure("Invalid username or password");

        if (!encoder.matches(password, user.getPasswordHash()))
            return AuthResponse.failure("Invalid username or password");

        String token = jwtService.generateToken(user);
        return AuthResponse.success(token, user.getRole());
    }
}
