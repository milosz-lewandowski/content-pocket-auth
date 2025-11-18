package pl.mewash.contentpocketauth.auth.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import pl.mewash.contentpocketauth.auth.model.Activation;
import pl.mewash.contentpocketauth.auth.model.User;

@Service
@RequiredArgsConstructor
public class MailService {

    private final JavaMailSender mailSender;

    @Value("${SPRING_MAIL_USERNAME}")
    private String FROM;

    @Value("${app-admin.email:}")
    private String adminInbox;

    public void sendActivationCode(User user, Activation activation) {

        String activationDetails = formatActivationDetails(activation);

        SimpleMailMessage msg = new SimpleMailMessage();

        msg.setFrom(FROM);
        msg.setTo(user.getEmail());
        msg.setSubject("Your ContentPocket activation code");
        msg.setText("""
            Hello, %s!
            
            %s
            
            Best regards,
            MeWash
            """.formatted(user.getUsername(), activationDetails)
        );

        mailSender.send(msg);
    }

    public void notifyAdminOfRequest(User user, String requestMessage) {
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setFrom(FROM);
        msg.setTo(adminInbox);
        String userDetails = user.getUsername() + " :mail: " + user.getEmail();
        msg.setSubject("New activation request from " + userDetails);
        msg.setText("""
            A new activation request has been received.

            From user: %s
            Message: %s
            """.formatted(userDetails, requestMessage)
        );

        mailSender.send(msg);
    }

    private String formatActivationDetails(Activation activation) {
        return String.format("""
            Your activation code is: '%s'
            
            And grants you %s,
            for current web version of ContentPocket application.
            
            Paste it into the ContentPocket app to activate your account.
            """,
            activation.getCode(),
            activation.getPeriodDescription());
    }
}
