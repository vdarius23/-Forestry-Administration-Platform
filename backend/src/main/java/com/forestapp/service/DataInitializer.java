package com.forestapp.service;

import com.forestapp.entity.AccessRole;
import com.forestapp.entity.Alert;
import com.forestapp.entity.AlertSettings;
import com.forestapp.entity.CuttingRequest;
import com.forestapp.entity.ExploitationLot;
import com.forestapp.entity.Forest;
import com.forestapp.entity.Permission;
import com.forestapp.entity.GuardContract;
import com.forestapp.entity.MarkingVisit;
import com.forestapp.entity.Stand;
import com.forestapp.entity.User;
import com.forestapp.enums.AccessRoleCode;
import com.forestapp.enums.AlertStatus;
import com.forestapp.enums.ExploitationStatus;
import com.forestapp.enums.PermissionCode;
import com.forestapp.enums.RequestStatus;
import com.forestapp.enums.UserRole;
import com.forestapp.exception.NotFoundException;
import com.forestapp.repository.AccessRoleRepository;
import com.forestapp.repository.AlertRepository;
import com.forestapp.repository.AlertSettingsRepository;
import com.forestapp.repository.CuttingRequestRepository;
import com.forestapp.repository.ExploitationLotRepository;
import com.forestapp.repository.ForestRepository;
import com.forestapp.repository.GuardContractRepository;
import com.forestapp.repository.MarkingVisitRepository;
import com.forestapp.repository.PermissionRepository;
import com.forestapp.repository.StandRepository;
import com.forestapp.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final String CONTRACTOR_EMAIL = "contractor@forestapp.ro";
    private static final String OCOL_EMAIL = "ocol@forestapp.ro";
    private static final String AUTHORITY_EMAIL = "authority@forestapp.ro";

    private final UserRepository userRepository;
    private final AccessRoleRepository accessRoleRepository;
    private final PermissionRepository permissionRepository;
    private final ForestRepository forestRepository;
    private final StandRepository standRepository;
    private final CuttingRequestRepository cuttingRequestRepository;
    private final MarkingVisitRepository markingVisitRepository;
    private final ExploitationLotRepository exploitationLotRepository;
    private final GuardContractRepository guardContractRepository;
    private final AlertRepository alertRepository;
    private final AlertSettingsRepository alertSettingsRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           AccessRoleRepository accessRoleRepository,
                           PermissionRepository permissionRepository,
                           ForestRepository forestRepository,
                           StandRepository standRepository,
                           CuttingRequestRepository cuttingRequestRepository,
                           MarkingVisitRepository markingVisitRepository,
                           ExploitationLotRepository exploitationLotRepository,
                           GuardContractRepository guardContractRepository,
                           AlertRepository alertRepository,
                           AlertSettingsRepository alertSettingsRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.accessRoleRepository = accessRoleRepository;
        this.permissionRepository = permissionRepository;
        this.forestRepository = forestRepository;
        this.standRepository = standRepository;
        this.cuttingRequestRepository = cuttingRequestRepository;
        this.markingVisitRepository = markingVisitRepository;
        this.exploitationLotRepository = exploitationLotRepository;
        this.guardContractRepository = guardContractRepository;
        this.alertRepository = alertRepository;
        this.alertSettingsRepository = alertSettingsRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        Permission manageUsers = ensurePermission(PermissionCode.MANAGE_USERS,
                "Create, update, delete, and review platform users.");
        Permission manageSystemData = ensurePermission(PermissionCode.MANAGE_SYSTEM_DATA,
                "Maintain persisted forestry domain data in the relational database.");
        Permission accessGlobalChat = ensurePermission(PermissionCode.ACCESS_GLOBAL_CHAT,
                "Access the global real-time chat room.");

        AccessRole adminAccessRole = ensureAccessRole(
                AccessRoleCode.ADMIN,
                "Administrator",
                new LinkedHashSet<Permission>(Arrays.asList(manageUsers, manageSystemData, accessGlobalChat))
        );

        AccessRole userAccessRole = ensureAccessRole(
                AccessRoleCode.USER,
                "Standard user",
                new LinkedHashSet<Permission>(Collections.singletonList(accessGlobalChat))
        );

        if (userRepository.count() > 0) {
            ensureExistingUserAccessRoles(adminAccessRole, userAccessRole);
            ensureExistingUserSecurityPhrases();
            return;
        }

        User contractor = userRepository.save(User.builder()
                .name("Mihai Contractor")
                .email(CONTRACTOR_EMAIL)
                .password(passwordEncoder.encode("Password123!"))
                .securityPhraseHash(passwordEncoder.encode(resolveDemoSecurityPhrase(CONTRACTOR_EMAIL, UserRole.CONTRACTOR)))
                .role(UserRole.CONTRACTOR)
                .accessRoles(new LinkedHashSet<AccessRole>(Collections.singletonList(userAccessRole)))
                .build());

        User ocol = userRepository.save(User.builder()
                .name("Irina Ocol")
                .email(OCOL_EMAIL)
                .password(passwordEncoder.encode("Password123!"))
                .securityPhraseHash(passwordEncoder.encode(resolveDemoSecurityPhrase(OCOL_EMAIL, UserRole.OCOL)))
                .role(UserRole.OCOL)
                .accessRoles(new LinkedHashSet<AccessRole>(Collections.singletonList(userAccessRole)))
                .build());

        User authority = userRepository.save(User.builder()
                .name("Andrei Authority")
                .email(AUTHORITY_EMAIL)
                .password(passwordEncoder.encode("Password123!"))
                .securityPhraseHash(passwordEncoder.encode(resolveDemoSecurityPhrase(AUTHORITY_EMAIL, UserRole.AUTHORITY)))
                .role(UserRole.AUTHORITY)
                .accessRoles(new LinkedHashSet<AccessRole>(Collections.singletonList(adminAccessRole)))
                .build());

        Forest forestOne = forestRepository.save(Forest.builder()
                .code("RO-BV-001")
                .name("Padurea Ciucas")
                .county("Brasov")
                .locality("Sacele")
                .area(new BigDecimal("185.40"))
                .protectionStatus("Managed production forest")
                .owner(contractor)
                .responsibleOcol(ocol)
                .build());

        Forest forestTwo = forestRepository.save(Forest.builder()
                .code("RO-CJ-008")
                .name("Padurea Apuseni Est")
                .county("Cluj")
                .locality("Huedin")
                .area(new BigDecimal("132.75"))
                .protectionStatus("Mixed protection area")
                .owner(contractor)
                .responsibleOcol(ocol)
                .build());

        Stand standOne = standRepository.save(Stand.builder()
                .forest(forestOne)
                .species("Molid")
                .age(65)
                .area(new BigDecimal("42.50"))
                .allowedVolume(new BigDecimal("320.00"))
                .interventionType("Conservation thinning")
                .build());

        Stand standTwo = standRepository.save(Stand.builder()
                .forest(forestOne)
                .species("Brad")
                .age(55)
                .area(new BigDecimal("28.10"))
                .allowedVolume(new BigDecimal("190.00"))
                .interventionType("Sanitation cut")
                .build());

        Stand standThree = standRepository.save(Stand.builder()
                .forest(forestTwo)
                .species("Fag")
                .age(80)
                .area(new BigDecimal("36.00"))
                .allowedVolume(new BigDecimal("240.00"))
                .interventionType("Progressive regeneration")
                .build());

        forestOne.getStands().add(standOne);
        forestOne.getStands().add(standTwo);
        forestTwo.getStands().add(standThree);

        cuttingRequestRepository.save(CuttingRequest.builder()
                .forest(forestOne)
                .stand(standOne)
                .requester(contractor)
                .requestedVolume(new BigDecimal("150.00"))
                .reason("Selective thinning after pest stress observations.")
                .status(RequestStatus.SUBMITTED)
                .submittedAt(LocalDateTime.now().minusDays(5))
                .updatedAt(LocalDateTime.now().minusDays(5))
                .build());

        CuttingRequest approvedRequest = cuttingRequestRepository.save(CuttingRequest.builder()
                .forest(forestTwo)
                .stand(standThree)
                .requester(contractor)
                .requestedVolume(new BigDecimal("110.00"))
                .reason("Controlled extraction for trail corridor safety.")
                .status(RequestStatus.APPROVED)
                .submittedAt(LocalDateTime.now().minusDays(14))
                .updatedAt(LocalDateTime.now().minusDays(9))
                .reviewerNotes("Volume adjusted after field review.")
                .build());

        CuttingRequest markedRequest = cuttingRequestRepository.save(CuttingRequest.builder()
                .forest(forestOne)
                .stand(standTwo)
                .requester(contractor)
                .requestedVolume(new BigDecimal("95.00"))
                .reason("Storm damage recovery intervention.")
                .status(RequestStatus.MARKING_SCHEDULED)
                .submittedAt(LocalDateTime.now().minusDays(10))
                .updatedAt(LocalDateTime.now().minusDays(3))
                .reviewerNotes("Marking required before final authorization.")
                .build());

        markingVisitRepository.save(MarkingVisit.builder()
                .request(markedRequest)
                .official(ocol)
                .scheduledAt(LocalDateTime.now().plusDays(4))
                .status("SCHEDULED")
                .build());

        exploitationLotRepository.save(ExploitationLot.builder()
                .forest(forestTwo)
                .contractor(contractor)
                .approvedVolume(approvedRequest.getRequestedVolume())
                .startDate(LocalDate.now().plusDays(5))
                .deadline(LocalDate.now().plusDays(70))
                .status(ExploitationStatus.PLANNED)
                .sourceType("REQUEST_APPROVAL")
                .build());

        guardContractRepository.save(GuardContract.builder()
                .forest(forestOne)
                .ocol(ocol)
                .startDate(LocalDate.now().minusMonths(3))
                .endDate(LocalDate.now().plusMonths(9))
                .responsibleEngineer("ing. Ioan Muresan")
                .build());

        alertRepository.save(Alert.builder()
                .forest(forestOne)
                .county("Brasov")
                .changeArea(new BigDecimal("4.20"))
                .confidence(new BigDecimal("0.81"))
                .status(AlertStatus.NEW)
                .createdAt(LocalDateTime.now().minusDays(2))
                .build());

        alertRepository.save(Alert.builder()
                .forest(forestTwo)
                .county("Cluj")
                .changeArea(new BigDecimal("2.80"))
                .confidence(new BigDecimal("0.67"))
                .status(AlertStatus.UNDER_ANALYSIS)
                .createdAt(LocalDateTime.now().minusDays(6))
                .build());

        alertSettingsRepository.save(AlertSettings.builder()
                .user(authority)
                .notificationsEnabled(Boolean.TRUE)
                .selectedCounties("Brasov,Cluj")
                .build());
    }

    private Permission ensurePermission(PermissionCode code, String description) {
        return permissionRepository.findByCode(code)
                .orElseGet(() -> permissionRepository.save(Permission.builder()
                        .code(code)
                        .description(description)
                        .build()));
    }

    private AccessRole ensureAccessRole(AccessRoleCode code, String label, LinkedHashSet<Permission> permissions) {
        AccessRole accessRole = accessRoleRepository.findByCode(code)
                .orElseGet(() -> accessRoleRepository.save(AccessRole.builder()
                        .code(code)
                        .label(label)
                        .permissions(permissions)
                        .build()));
        accessRole.setLabel(label);
        accessRole.setPermissions(permissions);
        return accessRoleRepository.save(accessRole);
    }

    private void ensureExistingUserAccessRoles(AccessRole adminAccessRole, AccessRole userAccessRole) {
        for (User user : userRepository.findAll()) {
            if (user.getAccessRoles() != null && !user.getAccessRoles().isEmpty()) {
                continue;
            }

            AccessRole assignedRole = user.getRole() == UserRole.AUTHORITY ? adminAccessRole : userAccessRole;
            user.setAccessRoles(new LinkedHashSet<AccessRole>(Collections.singletonList(assignedRole)));
            userRepository.save(user);
        }
    }

    private void ensureExistingUserSecurityPhrases() {
        for (User user : userRepository.findAll()) {
            if (user.getSecurityPhraseHash() != null && !user.getSecurityPhraseHash().trim().isEmpty()) {
                continue;
            }

            String demoPhrase = resolveDemoSecurityPhrase(user.getEmail(), user.getRole());
            if (demoPhrase == null) {
                continue;
            }

            user.setSecurityPhraseHash(passwordEncoder.encode(demoPhrase));
            userRepository.save(user);
        }
    }

    private String resolveDemoSecurityPhrase(String email, UserRole role) {
        if (CONTRACTOR_EMAIL.equalsIgnoreCase(email)) {
            return "pine-ridge-echo";
        }
        if (OCOL_EMAIL.equalsIgnoreCase(email)) {
            return "district-cedar-watch";
        }
        if (AUTHORITY_EMAIL.equalsIgnoreCase(email)) {
            return "oversight-fir-signal";
        }

        return role == UserRole.AUTHORITY ? "oversight-fir-signal" : null;
    }
}
