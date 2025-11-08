package ps.utn.frc.tup.ManitasApp.repositories.User;


import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ps.utn.frc.tup.ManitasApp.models.auth.Role;
import ps.utn.frc.tup.ManitasApp.models.auth.User;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByUsername(String username);

    @Transactional
    @Modifying()
    @Query("update User u set u.username=:username, u.firstname=:firstname, u.lastname=:lastname, u.email=:email, u.tel=:tel, u.dni=:dni,u.photo=:photo, u.role=:role,u.enabled=:enabled where u.id=:id")
    void updateUser(@Param(value = "id") Integer id,
                    @Param(value = "username") String username,
                    @Param(value = "firstname") String firstname,
                    @Param(value = "lastname") String lastname ,
                    @Param(value = "email") String email,
                    @Param(value = "tel") String tel,
                    @Param(value = "dni") int dni,
                    @Param(value = "photo") String photo,
                    @Param(value = "role") Role role,
                    @Param(value = "enabled") boolean enabled


    );

    Optional<User> findByEmail(String email);

    Optional<User> findByVerificationToken(String verificationToken);

    Optional<User> findByResetToken(String resetToken);

    boolean existsByEmail(String email);

    boolean existsByUsername(String username);

    // Métodos para reportes
    long countByRole(Role role);

    List<User> findByRole(Role role);

}
