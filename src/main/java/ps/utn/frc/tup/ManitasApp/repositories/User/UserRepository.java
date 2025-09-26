package ps.utn.frc.tup.ManitasApp.repositories.User;


import org.springframework.data.jpa.repository.JpaRepository;
import ps.utn.frc.tup.ManitasApp.models.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByUsername(String username);
}
