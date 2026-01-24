package ps.utn.frc.tup.ManitasApp.services.User;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ps.utn.frc.tup.ManitasApp.dtos.User.request.UserRequest;
import ps.utn.frc.tup.ManitasApp.dtos.User.response.UserResponse;
import ps.utn.frc.tup.ManitasApp.dtos.Auth.request.ChangePasswordRequest;
import ps.utn.frc.tup.ManitasApp.dtos.User.response.UserDTO;
import ps.utn.frc.tup.ManitasApp.models.auth.Role;
import ps.utn.frc.tup.ManitasApp.models.auth.User;
import ps.utn.frc.tup.ManitasApp.repositories.User.UserRepository;
import ps.utn.frc.tup.ManitasApp.services.Token.TokenService;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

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
                .enabled(userRequest.isEnabled())
                .build();

        userRepository.updateUser(user.getId(),user.getUsername(),user.getFirstname(),user.getLastname(),user.getEmail(), user.getTel(),user.getDni(), user.getPhoto(),user.getRole(),(userRequest.isEnabled()));
        log.debug("User enabled status: {} -> {}", user.isEnabled(), userRequest.isEnabled());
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
                    .enabled(user.isEnabled())
                    .delete(user.isDelete())
                    .verificationToken(user.getVerificationToken())
                    .isVerified(user.isVerified())
                    .resetToken(user.getResetToken())
                    .createdAt(user.getCreatedAt())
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
                    .enabled(user.isEnabled())
                    .delete(user.isDelete())
                    .verificationToken(user.getVerificationToken())
                    .isVerified(user.isVerified())
                    .resetToken(user.getResetToken())
                    .createdAt(user.getCreatedAt())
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
                        .enabled(user.isEnabled())
                        .delete(user.isDelete())
                        .verificationToken(user.getVerificationToken())
                        .isVerified(user.isVerified())
                        .resetToken(user.getResetToken())
                        .createdAt(user.getCreatedAt())
                        .build();

                userDTOs.add(userDTO);
            }

            return userDTOs;
        }
        return null;



    }

    public UserDTO findByEmail(String email) {
        User user= userRepository.findByEmail(email).orElse(null);

        if (user!=null)
        {
            return UserDTO.builder()
                    .id(user.getId())
                    .username(user.getUsername())
                    .firstname(user.getFirstname())
                    .lastname(user.getLastname())
                    .email(user.getEmail())
                    .tel(user.getTel())
                    .dni(user.getDni())
                    .photo(user.getPhoto())
                    .role(String.valueOf(user.getRole()))
                    .enabled(user.isEnabled())
                    .delete(user.isDelete())
                    .verificationToken(user.getVerificationToken())
                    .isVerified(user.isVerified())
                    .resetToken(user.getResetToken())
                    .createdAt(user.getCreatedAt())
                    .build();
        }
        return null;
    }

    /**
     * Verifica el email del usuario usando el token
     * @param token token de verificación
     * @return true si la verificación fue exitosa
     */
    public boolean verifyUserEmail(String token) {
        if (!tokenService.isValidToken(token)) {
            return false;
        }

        User user = userRepository.findByVerificationToken(token).orElse(null);
        if (user == null || user.isVerified()) {
            return false;
        }

        user.setVerified(true);
        user.setVerificationToken(null); // Limpiar el token después de la verificación
        userRepository.save(user);
        return true;
    }

    /**
     * Genera un nuevo token de verificación para un usuario
     * @param email email del usuario
     * @return nuevo token de verificación
     */
    public String generateNewVerificationToken(String email) {
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null || user.isVerified()) {
            return null;
        }

        String newToken = tokenService.generateVerificationToken();
        user.setVerificationToken(newToken);
        userRepository.save(user);
        return newToken;
    }

    /**
     * Busca un usuario por su token de verificación
     * @param token token de verificación
     * @return UserDTO o null si no se encuentra
     */
    public UserDTO findByVerificationToken(String token) {
        User user = userRepository.findByVerificationToken(token).orElse(null);
        if (user == null) {
            return null;
        }

        return UserDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .firstname(user.getFirstname())
                .lastname(user.getLastname())
                .email(user.getEmail())
                .tel(user.getTel())
                .dni(user.getDni())
                .photo(user.getPhoto())
                .role(String.valueOf(user.getRole()))
                .enabled(user.isEnabled())
                .delete(user.isDelete())
                .verificationToken(user.getVerificationToken())
                .isVerified(user.isVerified())
                .resetToken(user.getResetToken())
                .createdAt(user.getCreatedAt())
                .build();
    }


    public boolean softDeleteUser(Long id) {
        Optional<User> userOpt = userRepository.findById(Math.toIntExact(id));

        if (userOpt.isEmpty()) return false;

        User user = userOpt.get();
        log.info("Soft deleting user: {}", user.getUsername());
        user.setDelete(true);
        userRepository.save(user);

        return true;
    }

    /**
     * Genera y guarda un token de reset de contraseña para un usuario
     * @param email email del usuario
     * @return true si se generó correctamente, false si el usuario no existe
     */
    public boolean generatePasswordResetToken(String email) {
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null || !user.isVerified()) {
            return false; // No revelar si el usuario existe por seguridad
        }

        String resetToken = tokenService.generateVerificationToken(); // Reutilizamos el mismo método
        user.setResetToken(resetToken);
        userRepository.save(user);
        return true;
    }

    /**
     * Resetea la contraseña del usuario usando un token
     * @param token token de reset
     * @param newPassword nueva contraseña
     * @return true si se resetea correctamente
     */
    @Transactional
    public boolean resetPassword(String token, String newPassword) {
        if (!tokenService.isValidToken(token)) {
            return false;
        }

        User user = userRepository.findByResetToken(token).orElse(null);
        if (user == null) {
            return false;
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setResetToken(null); // Invalidar el token después del reset
        userRepository.save(user);
        return true;
    }

    /**
     * Busca un usuario por su token de reset
     * @param resetToken token de reset
     * @return UserDTO o null si no se encuentra
     */
    public UserDTO findByResetToken(String resetToken) {
        User user = userRepository.findByResetToken(resetToken).orElse(null);
        if (user == null) {
            return null;
        }

        return UserDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .firstname(user.getFirstname())
                .lastname(user.getLastname())
                .email(user.getEmail())
                .tel(user.getTel())
                .dni(user.getDni())
                .photo(user.getPhoto())
                .role(String.valueOf(user.getRole()))
                .enabled(user.isEnabled())
                .delete(user.isDelete())
                .verificationToken(user.getVerificationToken())
                .isVerified(user.isVerified())
                .resetToken(user.getResetToken())
                .createdAt(user.getCreatedAt())
                .build();
    }

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    public boolean isUserVerified(String email) {
        return userRepository.findByEmail(email)
                .map(User::isVerified)
                .orElse(false);
    }
}
