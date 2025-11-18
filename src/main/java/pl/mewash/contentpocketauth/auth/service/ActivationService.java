package pl.mewash.contentpocketauth.auth.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.mewash.contentpocketauth.auth.model.*;
import pl.mewash.contentpocketauth.auth.model.dto.ActivationResult;
import pl.mewash.contentpocketauth.auth.model.req.GenerateCodesRequest;
import pl.mewash.contentpocketauth.auth.model.req.GrantActivationRequest;
import pl.mewash.contentpocketauth.auth.repo.ActivationRepo;
import pl.mewash.contentpocketauth.auth.repo.UserRepo;
import pl.mewash.contentpocketauth.utils.UserFriendlyCodesGenerator;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static pl.mewash.contentpocketauth.auth.model.Activation.Type.PERMANENT;
import static pl.mewash.contentpocketauth.auth.model.Activation.Type.TEMPORARY;

@Service
@Transactional
@RequiredArgsConstructor
public class ActivationService {

    private final UserRepo userRepo;
    private final ActivationRepo activationRepo;

    private final MailService mailService;
    private final UserService userService;

    public String requestActivationCode(String requestMessage, User currentUser) {
        mailService.notifyAdminOfRequest(currentUser, requestMessage);
        return """
            Request sent to administrator.
            We will consider your request within a few days.
            Expect answer with assigned code mailbox used during registration""";
    }

    public ActivationResult activateByUsernameOrEmail(String usernameOrEmail, String activationCode) {
        var resolvedUser = userService.searchByUsernameOrEmail(usernameOrEmail);
        return resolvedUser.isPresent()
            ? activateUser(resolvedUser.get(), activationCode)
            : ActivationResult.userNotFound(usernameOrEmail);
    }

    public ActivationResult activateUser(User user, String activationCode) {
        return activationRepo.findByCodeIgnoreCase(activationCode)
            .map(code -> validateAndActivate(user, code))
            .orElse(ActivationResult.invalidCode());
    }

    private ActivationResult validateAndActivate(User user, Activation activation) {
        return checkForActivationErrors(activation, user)
            .orElseGet(() -> {
                var now = LocalDateTime.now();

                // activate code
                activation.setAssignedAt(now);
                activation.setStatus(Activation.Status.USED);
                activationRepo.save(activation);

                // activate user
                user.setActivated(true);
                user.setActivation(activation);
                switch (activation) {
                    case PermanentActivation pa  -> {
                        user.setRole(Role.PERM_ACTIVE_USER);
                        user.setActivationExpiryDate(null);
                    }
                    case TemporaryActivation ta -> {
                        user.setRole(Role.TEMP_ACTIVE_USER);
                        var prevExpiry = user.getActivationExpiryDate();
                        var newExpiry = (prevExpiry != null && prevExpiry.isAfter(now))
                            ? prevExpiry.plus(ta.getPeriod().getValue())
                            : now.plus(ta.getPeriod().getValue());
                        user.setActivationExpiryDate(newExpiry);
                    }
                    default -> throw new IllegalStateException("Unexpected Activation subclass: " + activation.getClass());
                }
                return ActivationResult
                    .activated(userRepo.save(user));
            });
    }

    private Optional<ActivationResult> checkForActivationErrors(Activation newCode, User user) {
        if (newCode.getStatus() != Activation.Status.AVAILABLE) return Optional.of(ActivationResult
            .codeAlreadyUsed());
        if (!user.isActivated()) return Optional.empty();

        return user.getActivation() instanceof PermanentActivation
            ? Optional.of(ActivationResult.userAlreadyPermanent())
            : Optional.empty();
    }


    // --- Admin methods ---

    public String grantCode(GrantActivationRequest req) {
        var type = req.grantedActivationType();
        var resolvedUser = userService.searchByUsernameOrEmail(req.usernameOrEmail());
        if (resolvedUser.isEmpty()) return "User not found";

        Activation activation = switch (type) {
            case SELECTED -> {
                if (req.selectedCode() == null || req.selectedCode().isBlank())
                    throw new IllegalArgumentException("Selected code is required");
                var found = activationRepo.findByCodeIgnoreCase(req.selectedCode())
                    .orElseThrow(() -> new IllegalArgumentException("Selected code not found"));
                if (found.getStatus() != Activation.Status.AVAILABLE)
                    throw new IllegalStateException("Selected code is not available");
                yield found;
            }
            case PERMANENT -> {
                var found = activationRepo
                    .findByTypeAndStatus(PermanentActivation.class, Activation.Status.AVAILABLE)
                    .getFirst();
                yield found == null
                    ? generateActivation(PERMANENT, req.period())
                    : found;
            }
            case TEMPORARY -> {
                var tempCode = activationRepo
                    .findTemporaryByPeriodAndStatus(req.period(), Activation.Status.AVAILABLE)
                    .getFirst();
                yield tempCode == null
                    ? generateActivation(TEMPORARY, req.period())
                    : tempCode;
            }
        };

        activation.setStatus(Activation.Status.RESERVED);
        var updated = activationRepo.save(activation);
        mailService.sendActivationCode(resolvedUser.get(), updated);

        return String.format("%s code sent to: %s via mail.", activation.getClass(), req.usernameOrEmail());
    }

    private Activation generateActivation(Activation.Type type, TemporaryActivation.Period period) {
        return activationRepo.save(Activation.of(generateActivationCode(), type, period));
    }

    public String generateMultipleActivations(GenerateCodesRequest req) {
        List<Activation> activations = IntStream.range(0, req.quantity())
            .mapToObj(i -> Activation.of(generateActivationCode(), req.activationType(), req.period()))
            .toList();

        return activationRepo.saveAll(activations).stream()
            .map(Activation::getCode)
            .collect(Collectors.joining("\n"));
    }

    private String generateActivationCode() {
        String codeStr;
        var attempts = 0;
        do {
            if (attempts > 10)
                throw new RuntimeException("Could not generate unique activation code within 10 attempts");
            codeStr = UserFriendlyCodesGenerator.generateGrouped(3, 3, '-');
            attempts++;
        } while (activationRepo.existsByCodeIgnoreCase(codeStr));

        return codeStr;
    }
}
