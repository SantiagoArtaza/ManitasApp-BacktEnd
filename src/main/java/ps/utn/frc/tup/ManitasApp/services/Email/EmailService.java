package ps.utn.frc.tup.ManitasApp.services.Email;

import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import ps.utn.frc.tup.ManitasApp.dtos.Contact.ContactRequest;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {
    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String from;

    public void sendVerificationEmail(String email,String username, String verificationToken) {
        String subject = "Verificación de Email - ManitasApp";
        String path = "/auth/verify";
        String message = "Por favor, haz clic en el botón de abajo para verificar tu dirección de email:";
        sendEmail(email, verificationToken, subject, path, message,username);
    }

    public void sendForgotPasswordEmail(String email, String resetToken) {
        String subject = "Restablecer Contraseña - ManitasApp";
        String path = "/auth/reset-password";
        String message = "Por favor, haz clic en el botón de abajo para restablecer tu contraseña:";
        sendEmail(email, resetToken, subject, path, message,email);
    }

    private void sendEmail(String email, String token, String subject, String path, String message,String username) {
        try {
            String actionUrl = ServletUriComponentsBuilder.fromCurrentContextPath()
                    .path(path)
                    .queryParam("token", token)
                    .toUriString();

            String template = loadHtmlTemplate("email_base.html");
            String content = template
                    .replace("{{title}}", escapeNull(subject))
                    .replace("{{heading}}", escapeNull(subject))
                    .replace("{{message}}", escapeNull(message))
                    .replace("{{actionUrl}}", escapeNull(actionUrl))
                    .replace("{{username}}", escapeNull(username));

            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);

            helper.setTo(email);
            helper.setSubject(subject);
            helper.setFrom(from);
            helper.setText(content, true);
            mailSender.send(mimeMessage);

        } catch (Exception e) {
            log.error("Failed to send email: {}", e.getMessage(), e);
        }
    }

    private String escapeNull(String value) {
        return value == null ? "" : value;
    }

    private String loadHtmlTemplate(String templateName) {
        try {
            ClassPathResource resource = new ClassPathResource("templates/" + templateName);
            try (Scanner scanner = new Scanner(resource.getInputStream(), StandardCharsets.UTF_8)) {
                return scanner.useDelimiter("\\Z").next();
            }
        } catch (IOException e) {
            return "<html><body><h2>Error</h2><p>Template not found.</p></body></html>";
        }
    }

    public void enviarCorreoLanding(ContactRequest request){
        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setTo("manitasappts@gmail.com");
        mail.setSubject("Nueva opinion/sugerencia de: " + request.getNombre());
        mail.setText(
                "Nombre: " + request.getNombre() + "\n" +
                        "Email: " + request.getEmail() + "\n\n" +
                        "Mensaje:\n" + request.getMensaje()
        );
        mailSender.send(mail);
    }
}

