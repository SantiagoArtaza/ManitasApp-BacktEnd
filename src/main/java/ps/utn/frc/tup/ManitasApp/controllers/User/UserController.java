package ps.utn.frc.tup.ManitasApp.controllers.User;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ps.utn.frc.tup.ManitasApp.dtos.User.response.UserDTO;
import ps.utn.frc.tup.ManitasApp.dtos.User.request.UserRequest;
import ps.utn.frc.tup.ManitasApp.dtos.User.response.UserResponse;
import ps.utn.frc.tup.ManitasApp.services.User.UserService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "http://localhost:4200") // Opcional para CORS
public class UserController {

    private final UserService userService;

    @GetMapping(value = "id/{id}")
    public ResponseEntity<UserDTO> getUser(@PathVariable Integer id)
    {
        UserDTO userDTO = userService.getUser(id);
        if (userDTO==null)
        {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(userDTO);
    }

    @GetMapping(value = "username/{username}")
    public ResponseEntity<UserDTO> getUserByUser(@PathVariable String username)
    {
        UserDTO userDTO = userService.getUserByUsername(username);
        if (userDTO==null)
        {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(userDTO);
    }

    @PutMapping()
    public ResponseEntity<UserResponse> updateUser(@RequestBody UserRequest userRequest)
    {
        log.debug("Updating user: {}", userRequest);
        return ResponseEntity.ok(userService.updateUser(userRequest));
    }

    @PutMapping("/delete/{id}")
    public ResponseEntity<Map<String, Object>> softDeleteUser(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();

        boolean deleted = userService.softDeleteUser(id);

        if (deleted) {
            response.put("status", "success");
            response.put("message", "Usuario dado de baja correctamente.");
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "error");
            response.put("message", "Usuario no encontrado.");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }

    @GetMapping(value = "users")
    public ResponseEntity<List<UserDTO>> getUsers()
    {
        List<UserDTO> listUserDTO = userService.getUsers();
        if (listUserDTO==null)
        {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(listUserDTO);
    }

}
