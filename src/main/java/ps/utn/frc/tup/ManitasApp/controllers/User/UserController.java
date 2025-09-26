package ps.utn.frc.tup.ManitasApp.controllers.User;


import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class UserController {

    @PostMapping(value = "demo")
    public String welcome(){
        return "WELCOME TO USER CONTROLLER";
    }
}
