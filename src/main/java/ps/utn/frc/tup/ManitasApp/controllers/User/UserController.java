package ps.utn.frc.tup.ManitasApp.controllers.User;


import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ps.utn.frc.tup.ManitasApp.dtos.UserDTO;
import ps.utn.frc.tup.ManitasApp.services.User.UserService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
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
        System.out.println(userRequest);
        return ResponseEntity.ok(userService.updateUser(userRequest));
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
