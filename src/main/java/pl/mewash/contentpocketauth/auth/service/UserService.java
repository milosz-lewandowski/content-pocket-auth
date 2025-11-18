package pl.mewash.contentpocketauth.auth.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import pl.mewash.contentpocketauth.auth.model.Activation;
import pl.mewash.contentpocketauth.auth.model.PermanentActivation;
import pl.mewash.contentpocketauth.auth.model.Role;
import pl.mewash.contentpocketauth.auth.model.User;
import pl.mewash.contentpocketauth.auth.model.dto.UserCreationResult;
import pl.mewash.contentpocketauth.auth.repo.UserRepo;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepo userRepo;
    private final PasswordEncoder encoder;

    public UserCreationResult registerNewUser(String username, String email, String password) {
        if (userRepo.findByUsername(username).isPresent() || userRepo.findByEmail(username).isPresent())
            return UserCreationResult.failure("Username already exists or not available");

        if (userRepo.findByEmail(email).isPresent() || userRepo.findByUsername(email).isPresent())
            return UserCreationResult.failure("Email already exists or not available");

        return checkForPasswordErrors(password)
            .map(UserCreationResult::failure)
            .orElseGet(() -> UserCreationResult
                .success(userRepo
                    .save(User.builder()
                        .username(username)
                        .email(email)
                        .passwordHash(encoder.encode(password))
                        .role(Role.REGISTERED_USER)
                        .activated(false)
                        .build())));
    }

    public Optional<User> searchByUsernameOrEmail(String usernameOrEmail) {
        Optional<User> userByName = userRepo.findByUsername(usernameOrEmail);
        Optional<User> userByEmail = userRepo.findByEmail(usernameOrEmail);

        if (userByName.isEmpty() && userByEmail.isEmpty()) return Optional.empty();
        if (userByName.isPresent() && userByEmail.isPresent()) {
            if (userByName.get().getId().equals(userByEmail.get().getId()) ) return userByName;
            else throw new IllegalStateException("Distinct users USERNAME and EMAIL conflict!");
        }
        return userByName.or(() -> userByEmail);
    }

    public User findUserAndValidatePermissions(String username) throws UsernameNotFoundException {
        User user = userRepo.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        return switch (user.getRole()) {
            case TEMP_ACTIVE_USER -> validateTempActivation(user);
            case ADMIN, REGISTERED_USER, PERM_ACTIVE_USER -> user;
            case null -> throw new SecurityException("User has no role assigned!");
        };
    }

    private User validateTempActivation(User user) {
        Activation activation = user.getActivation();
        if (activation == null) {
            throw new IllegalStateException("""
                Activation Code Error!
                Temporary user has no activation code!""");
        } else if (activation instanceof PermanentActivation) {
            throw new IllegalStateException("""
                Activation Code Type Mismatch!
                Temporary user has permanent activation code!""");
        } else if (user.getActivationExpiryDate().isBefore(LocalDateTime.now())) {
            user.setActivated(false);
            user.setRole(Role.REGISTERED_USER);
            userRepo.save(user);
        }
        return user;
    }

    private Optional<String> checkForPasswordErrors(String password) {
        // TODO: decide about further and in-form validations
        if (password.length() < 8) return Optional.of("Password must be at least 8 characters!");
        if (password.length() >= 24) return Optional.of("Password must be shorter than 24 characters!");
        return Optional.empty();
    }
}