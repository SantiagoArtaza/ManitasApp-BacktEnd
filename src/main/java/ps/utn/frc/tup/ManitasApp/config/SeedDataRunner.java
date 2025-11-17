package ps.utn.frc.tup.ManitasApp.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import ps.utn.frc.tup.ManitasApp.models.Payment;
import ps.utn.frc.tup.ManitasApp.models.auth.Role;
import ps.utn.frc.tup.ManitasApp.models.auth.User;
import ps.utn.frc.tup.ManitasApp.models.review.ReviewsEntity;
import ps.utn.frc.tup.ManitasApp.models.roleChange.RequestStatus;
import ps.utn.frc.tup.ManitasApp.models.roleChange.RoleChangeRequestEntity;
import ps.utn.frc.tup.ManitasApp.models.service.*;
import ps.utn.frc.tup.ManitasApp.repositories.*;
import ps.utn.frc.tup.ManitasApp.repositories.Services.ProviderServiceRepository;
import ps.utn.frc.tup.ManitasApp.repositories.Services.ServiceGeneralRepository;
import ps.utn.frc.tup.ManitasApp.repositories.Services.ServiceSubcategoryRepository;
import ps.utn.frc.tup.ManitasApp.repositories.User.UserRepository;
import ps.utn.frc.tup.ManitasApp.repositories.reviews.ReviewsRepository;
import ps.utn.frc.tup.ManitasApp.repositories.roleChange.RoleChangeRequestRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
@Order(1)
public class SeedDataRunner implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ServiceGeneralRepository serviceGeneralRepository;
    private final ServiceSubcategoryRepository serviceSubcategoryRepository;
    private final ProviderServiceRepository providerServiceRepository;
    private final PaymentRepository paymentRepository;
    private final ReviewsRepository reviewsRepository;
    private final RoleChangeRequestRepository roleChangeRequestRepository;
    
    @Value("${app.seed.force:false}")
    private boolean force;

    public SeedDataRunner(UserRepository userRepository,
                          ServiceGeneralRepository serviceGeneralRepository,
                          ServiceSubcategoryRepository serviceSubcategoryRepository,
                          ProviderServiceRepository providerServiceRepository,
                          PaymentRepository paymentRepository,
                          ReviewsRepository reviewsRepository,
                          RoleChangeRequestRepository roleChangeRequestRepository) {
        this.userRepository = userRepository;
        this.serviceGeneralRepository = serviceGeneralRepository;
        this.serviceSubcategoryRepository = serviceSubcategoryRepository;
        this.providerServiceRepository = providerServiceRepository;
        this.paymentRepository = paymentRepository;
        this.reviewsRepository = reviewsRepository;
        this.roleChangeRequestRepository = roleChangeRequestRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // Seed only if DB is empty (no payments and a small set of users)
        if (!force && (paymentRepository.count() > 0L || userRepository.count() > 5)) {
            return;
        }

        // 1) Users: 1 admin, 5 prestadores, 10 contratadores
        User admin = createUser("admin", "Admin", "Sistema", "admin@manitas.local", Role.ADMIN, true, true, LocalDateTime.now().minusDays(60));
        userRepository.save(admin);

        List<User> prestadores = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            prestadores.add(createUser("prov" + i, "Prov" + i, "Apellido", "prov" + i + "@mail.local", Role.PRESTADOR, true, true, LocalDateTime.now().minusDays(40 + i)));
        }
        userRepository.saveAll(prestadores);

        List<User> clientes = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            clientes.add(createUser("cli" + i, "Cli" + i, "Apellido", "cli" + i + "@mail.local", Role.USER, true, true, LocalDateTime.now().minusDays(30 - Math.min(i, 20))));
        }
        userRepository.saveAll(clientes);

        // 2) Services catalog
        ServiceGeneralEntity hogar = ServiceGeneralEntity.builder().name("Hogar").description("Servicios para el hogar").build();
        hogar = serviceGeneralRepository.save(hogar);
        ServiceSubcategoryEntity plomeria = ServiceSubcategoryEntity.builder().name("Plomería").description("Arreglos de plomería").generalService(hogar).build();
        ServiceSubcategoryEntity electricidad = ServiceSubcategoryEntity.builder().name("Electricidad").description("Instalaciones eléctricas").generalService(hogar).build();
        serviceSubcategoryRepository.saveAll(Arrays.asList(plomeria, electricidad));

        // 3) Provider services with locations
        List<ProviderServiceEntity> servicios = new ArrayList<>();
        Random rnd = new Random(1234);
        for (int i = 0; i < prestadores.size(); i++) {
            User prov = prestadores.get(i);
            servicios.add(createProviderService(prov, plomeria, "Destape de baños", new BigDecimal("15000"), Tarifa.SERVICIO, Modalidad.DOMICILIO));
            servicios.add(createProviderService(prov, electricidad, "Instalación de tomas", new BigDecimal("20000"), Tarifa.SERVICIO, Modalidad.DOMICILIO));
        }
        providerServiceRepository.saveAll(servicios);

        // 4) Reviews reales
        List<ReviewsEntity> reviews = new ArrayList<>();
        for (int i = 0; i < 15; i++) {
            User prov = prestadores.get(rnd.nextInt(prestadores.size()));
            User reviewer = clientes.get(rnd.nextInt(clientes.size()));
            ProviderServiceEntity svc = servicios.get(rnd.nextInt(servicios.size()));
            ReviewsEntity review = ReviewsEntity.builder()
                    .provider(prov)
                    .reviewer(reviewer)
                    .service(svc)
                    .review("Buen trabajo " + (i + 1))
                    .stars((long) (3 + rnd.nextInt(3)))
                    .active(true)
                    .build();
            reviews.add(review);
        }
        reviewsRepository.saveAll(reviews);

        // 5) Role change pending requests
        for (int i = 0; i < 3; i++) {
            RoleChangeRequestEntity rc = RoleChangeRequestEntity.builder()
                    .user(clientes.get(i))
                    .requestDate(LocalDateTime.now().minusDays(5 - i))
                    .requestStatus(RequestStatus.PENDING)
                    .motivation("Quiero ser prestador " + (i + 1))
                    .build();
            roleChangeRequestRepository.save(rc);
        }

        // 6) Payments (approved/pending/rejected) con PS-<id>
        List<Payment> payments = new ArrayList<>();
        String[] payTypes = {"credit_card", "debit_card", "account_money", "bank_transfer", "ticket"};
        String[] methodIds = {"visa", "master", "amex", "rapipago", "pagofacil", "pix"};
        for (int i = 0; i < 40; i++) {
            ProviderServiceEntity svc = servicios.get(rnd.nextInt(servicios.size()));
            User cli = clientes.get(rnd.nextInt(clientes.size()));
            String status = (i % 10 == 0) ? "rejected" : (i % 7 == 0 ? "pending" : "approved");
            LocalDateTime created = LocalDateTime.now().minusDays(rnd.nextInt(60));
            LocalDateTime approved = "approved".equals(status) ? created.plusHours(1 + rnd.nextInt(48)) : null;

            BigDecimal amount = svc.getPrice() != null ? svc.getPrice() : new BigDecimal("10000");
            String externalRef = "PS-" + svc.getId();

            Payment p = Payment.builder()
                    .preferenceId("pref-" + UUID.randomUUID())
                    .externalReference(externalRef)
                    .providerServiceId(svc.getId())
                    .status(status)
                    .statusDetail("status_detail")
                    .paymentType(payTypes[rnd.nextInt(payTypes.length)])
                    .paymentMethodId(methodIds[rnd.nextInt(methodIds.length)])
                    .transactionAmount(amount)
                    .currencyId("ARS")
                    .payerEmail(cli.getEmail())
                    .payerFirstName(cli.getFirstname())
                    .payerLastName(cli.getLastname())
                    .dateCreated(created)
                    .dateApproved(approved)
                    .dateLastUpdated(approved != null ? approved.plusHours(6) : created.plusHours(6))
                    .processed(true)
                    .processingNotes("seed")
                    .build();
            payments.add(p);
        }
        paymentRepository.saveAll(payments);
    }

    private User createUser(String username, String fn, String ln, String email, Role role, boolean enabled, boolean verified, LocalDateTime createdAt) {
        User u = User.builder()
                .username(username)
                .firstname(fn)
                .lastname(ln)
                .email(email)
                .tel("1111-1111")
                .dni(new Random().nextInt(30000000) + 20000000)
                .photo("")
                .password("password")
                .role(role)
                .enabled(enabled)
                .delete(false)
                .verificationToken(null)
                .isVerified(verified)
                .resetToken(null)
                .createdAt(createdAt)
                .build();
        return u;
    }

    private ProviderServiceEntity createProviderService(User provider, ServiceSubcategoryEntity sub, String title, BigDecimal price, Tarifa tarifa, Modalidad modalidad) {
        Location loc = Location.builder()
                .Latitude("-31.4")
                .Longitude("-64.2")
                .radio("10km")
                .build();
        return ProviderServiceEntity.builder()
                .provider(provider)
                .subcategory(sub)
                .Title(title)
                .price(price)
                .tarifa(tarifa)
                .modalidad(modalidad)
                .location(loc)
                .description(title + " - descripción")
                .active(true)
                .build();
    }
}
