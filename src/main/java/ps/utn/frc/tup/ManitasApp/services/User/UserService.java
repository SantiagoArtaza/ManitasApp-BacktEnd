package ps.utn.frc.tup.ManitasApp.services.User;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ps.utn.frc.tup.ManitasApp.controllers.User.UserRequest;
import ps.utn.frc.tup.ManitasApp.controllers.User.UserResponse;
import ps.utn.frc.tup.ManitasApp.dtos.ChangePasswordRequest;
import ps.utn.frc.tup.ManitasApp.dtos.UserDTO;
import ps.utn.frc.tup.ManitasApp.models.Role;
import ps.utn.frc.tup.ManitasApp.models.User;
import ps.utn.frc.tup.ManitasApp.repositories.User.UserRepository;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponse updateUser(UserRequest userRequest) {

        User user = User.builder()
                .id(userRequest.getId())
                .username(userRequest.getUsername())
                .firstname(userRequest.getFirstname())
                .lastname(userRequest.getLastname())
                .email(userRequest.getEmail())
                .tel(String.valueOf(userRequest.getTel()))
                .dni(userRequest.getDni())
                .photo(userRequest.getPhoto())
                .role(Role.valueOf(userRequest.getRole()))
                .build();

        userRepository.updateUser(user.getId(),user.getUsername(),user.getFirstname(),user.getLastname(),user.getEmail(), user.getTel(),user.getDni(), user.getPhoto());

        return new UserResponse("El usuario se registró satisfactoriamente");
    }

    public UserDTO getUser(Integer id) {
        User user= userRepository.findById(id).orElse(null);

        if (user!=null) {
            UserDTO userDTO = UserDTO.builder()
                    .id(user.getId())
                    .username(user.getUsername())
                    .firstname(user.getFirstname())
                    .lastname(user.getLastname())
                    .email(user.getEmail())
                    .tel(user.getTel())
                    .dni(user.getDni())
                    .photo(user.getPhoto())
                    .role(String.valueOf(user.getRole()))
                    .build();
            return userDTO;
        }
        return null;
    }


    public UserDTO getUserByUsername(String username) {

        User user= userRepository.findByUsername(username).orElse(null);

        if (user!=null)
        {
            UserDTO userDTO = UserDTO.builder()
                    .id(user.getId())
                    .username(user.getUsername())
                    .firstname(user.getFirstname())
                    .lastname(user.getLastname())
                    .email(user.getEmail())
                    .tel(user.getTel())
                    .dni(user.getDni())
                    .photo(user.getPhoto())
                    .role(String.valueOf(user.getRole()))
                    .build();
            return userDTO;
        }
        return null;


    }

    public void changePassword( ChangePasswordRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new RuntimeException("La contraseña actual no es válida");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    public List<UserDTO> getUsers() {

        List<User> listUser = userRepository.findAll();

        List<UserDTO> userDTOs = new ArrayList<>();

        if (!listUser.isEmpty())
        {

            for (User user : listUser){
                UserDTO userDTO = UserDTO.builder()
                        .id(user.getId())
                        .username(user.getUsername())
                        .firstname(user.getFirstname())
                        .lastname(user.getLastname())
                        .email(user.getEmail())
                        .tel(user.getTel())
                        .dni(user.getDni())
                        .photo(user.getPhoto())
                        .role(String.valueOf(user.getRole()))
                        .build();

                userDTOs.add(userDTO);
            }

            return userDTOs;
        }
        return null;



    }
}
