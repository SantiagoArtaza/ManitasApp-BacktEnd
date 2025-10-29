package ps.utn.frc.tup.ManitasApp.repositories.userService.Implement;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ps.utn.frc.tup.ManitasApp.dtos.UserServices.UserServicesDTO;
import ps.utn.frc.tup.ManitasApp.models.service.ProviderServiceEntity;
import ps.utn.frc.tup.ManitasApp.repositories.userService.UserServiceRepository;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceNewimpl {
    private final UserServiceRepository userServiceRepository;


    public List<UserServicesDTO> getServicesUsers() {


        List<ProviderServiceEntity> listUserServices = userServiceRepository.findAll();

        List<UserServicesDTO> userServicesDTOs = new ArrayList<>();

        if (!listUserServices.isEmpty())
        {

            for (ProviderServiceEntity userservice : listUserServices){
                UserServicesDTO userServicesDTO = UserServicesDTO.builder()
                        .id(userservice.getId())
                        .subcategory(userservice.getSubcategory())
                        .title(userservice.getTitle())
                        .description(userservice.getDescription())
                        .price(userservice.getPrice())
                        .tarifa(userservice.getTarifa())
                        .modalidad(userservice.getModalidad())
                        .active(userservice.getActive())
                        .provider(userservice.getProvider())
                        .location(userservice.getLocation())
                        .availabilities(userservice.getAvailabilities())
                        .subcategory(userservice.getSubcategory())
                        .build();

                userServicesDTOs.add(userServicesDTO);
            }

            return userServicesDTOs;
        }
        return null;
}


}
