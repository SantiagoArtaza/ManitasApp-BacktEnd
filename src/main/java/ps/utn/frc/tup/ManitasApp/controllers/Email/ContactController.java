package ps.utn.frc.tup.ManitasApp.controllers.Email;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ps.utn.frc.tup.ManitasApp.dtos.Contact.ContactRequest;
import ps.utn.frc.tup.ManitasApp.services.Email.EmailService;

@RestController
@RequestMapping("/api/contact")
@RequiredArgsConstructor
public class ContactController {


    private final EmailService mailService;

    @PostMapping
    public ResponseEntity<String> enviarCorreo(@RequestBody ContactRequest request) {
        try {
            mailService.enviarCorreoLanding(request);
            return ResponseEntity.ok("Correo enviado correctamente ✅");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("❌ Error al enviar el correo");
        }
    }
}
