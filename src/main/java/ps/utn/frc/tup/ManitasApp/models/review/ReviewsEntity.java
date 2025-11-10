package ps.utn.frc.tup.ManitasApp.models.review;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ps.utn.frc.tup.ManitasApp.models.auth.User;
import ps.utn.frc.tup.ManitasApp.models.service.ProviderServiceEntity;

@Entity
@Table(name = "reviews")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewsEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Usuario que ofrece el servicio (rol PRESTADOR). */
    @ManyToOne
    @JoinColumn(name = "provider_id")
    @JsonIgnore
    private User provider;

    @ManyToOne
    @JoinColumn(name = "reviewer_id")
    @JsonIgnore
    private User reviewer;

    @ManyToOne
    @JoinColumn(name = "service_id")
    @JsonIgnore
    private ProviderServiceEntity service;

    private String review;

    private Long stars;

    private Boolean active;



}


