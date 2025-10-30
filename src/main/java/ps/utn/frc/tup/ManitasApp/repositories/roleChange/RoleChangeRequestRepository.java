package ps.utn.frc.tup.ManitasApp.repositories.roleChange;

import org.springframework.data.jpa.repository.JpaRepository;
import ps.utn.frc.tup.ManitasApp.models.roleChange.RequestStatus;
import ps.utn.frc.tup.ManitasApp.models.roleChange.RoleChangeRequestEntity;

public interface RoleChangeRequestRepository extends JpaRepository<RoleChangeRequestEntity,Long> {
    
    long countByRequestStatus(RequestStatus status);
}
