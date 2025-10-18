package ps.utn.frc.tup.ManitasApp.services.Email;

import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import ps.utn.frc.tup.ManitasApp.dtos.ContactRequest;

@Service
public class EmailService {
    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String from;

    public void sendVerificationEmail(String email, String verificationToken) {
        String subject = "Verificación de Email - ManitasApp";
        String path = "/auth/verify";
        String message = "Por favor, haz clic en el botón de abajo para verificar tu dirección de email:";
        sendEmail(email, verificationToken, subject, path, message);
    }


    public void sendForgotPasswordEmail(String email, String resetToken) {
        String subject = "Restablecer Contraseña - ManitasApp";
        String path = "/auth/reset-password";
        String message = "Por favor, haz clic en el botón de abajo para restablecer tu contraseña:";
        sendEmail(email, resetToken, subject, path, message);
    }


    private void sendEmail(String email, String token, String subject, String path, String message) {
        try {
            String actionUrl = ServletUriComponentsBuilder.fromCurrentContextPath()
                    .path(path)
                    .queryParam("token", token)
                    .toUriString();

            String content = """
                    <html>
            <head>
                <meta charset="UTF-8">
                <title>%s - ManitasApp</title>
                <style>
                    :root {
                        --white: #FCFCFC;
                        --cream: #f5f5f5;
                        --yellow: #F6F930;
                        --gray: #2F2F2F;
                        --black: #000000;
                    }

                    body {
                        font-family: 'Arial', sans-serif;
                        background-color: var(--cream);
                        color: var(--gray);
                        margin: 0;
                        padding: 0;
                    }

                    .container {
                        background-color: var(--white);
                        max-width: 600px;
                        margin: 40px auto;
                        border-radius: 16px;
                        box-shadow: 0 4px 10px rgba(0,0,0,0.1);
                        padding: 40px 30px;
                        text-align: center;
                    }

                    .logo {
                        width: 300px;
                        margin: 0 auto 30px auto;
                        display: block;
                    }

                    h2 {
                        color: var(--black);
                        margin-bottom: 20px;
                        font-size: 22px;
                    }

                    p {
                        font-size: 16px;
                        line-height: 1.6;
                        color: var(--gray);
                        margin: 0 0 20px 0;
                    }

                    .btn {
                        display: inline-block;
                        background-color: var(--yellow);
                        color: var(--black);
                        text-decoration: none;
                        padding: 14px 30px;
                        border-radius: 10px;
                        font-weight: bold;
                        font-size: 16px;
                        transition: all 0.3s ease;
                        margin-top: 25px;
                    }

                    .btn:hover {
                        background-color: #e5e42d;
                    }

                    .link {
                        display: block;
                        margin-top: 25px;
                        font-size: 14px;
                        color: #555;
                        word-break: break-all;
                    }

                    footer {
                        margin-top: 40px;
                        font-size: 13px;
                        color: #888;
                    }
                </style>
            </head>
            <body>
                <div class="container">
                    <img src="https://i.postimg.cc/mh4pkBd5/logo-Manitas-App-Fondo-Transparente.png" alt="ManitasApp Logo" class="logo">
                    <h2>%s</h2>
                    <p>%s</p>
                    <a href="%s" class="btn">Ir a ManitasApp</a>
                    <p class="link">Si el botón no funciona, copiá y pegá este enlace en tu navegador:</p>
                    <p class="link">%s</p>
                    <footer>© 2025 ManitasApp — Todos los derechos reservados</footer>
                </div>
            </body>
            </html>
        """.formatted(subject, subject, message, actionUrl, actionUrl);
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);

            helper.setTo(email);
            helper.setSubject(subject);
            helper.setFrom(from);
            helper.setText(content, true);
            mailSender.send(mimeMessage);

        } catch (Exception e) {
            System.err.println("Failed to send email: " + e.getMessage());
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
