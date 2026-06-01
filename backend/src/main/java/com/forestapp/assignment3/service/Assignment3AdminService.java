package com.forestapp.assignment3.service;

import com.forestapp.assignment3.dto.AdminAlertRequest;
import com.forestapp.assignment3.dto.AdminAlertSettingsResponse;
import com.forestapp.assignment3.dto.AdminExploitationLotRequest;
import com.forestapp.assignment3.dto.AdminStandRequest;
import com.forestapp.assignment3.dto.AdminUserRequest;
import com.forestapp.assignment3.dto.AdminUserResponse;
import com.forestapp.assignment3.dto.Assignment3ReferenceDataResponse;
import com.forestapp.assignment3.dto.LookupItem;
import com.forestapp.dto.AlertResponse;
import com.forestapp.dto.AlertSettingsRequest;
import com.forestapp.dto.AlertSettingsResponse;
import com.forestapp.dto.ExploitationLotResponse;
import com.forestapp.dto.ForestCreateRequest;
import com.forestapp.dto.ForestResponse;
import com.forestapp.dto.MarkingVisitCreateRequest;
import com.forestapp.dto.MarkingVisitResponse;
import com.forestapp.dto.StandResponse;
import com.forestapp.entity.AccessRole;
import com.forestapp.entity.Alert;
import com.forestapp.entity.AlertSettings;
import com.forestapp.entity.CuttingRequest;
import com.forestapp.entity.ExploitationLot;
import com.forestapp.entity.Forest;
import com.forestapp.entity.MarkingVisit;
import com.forestapp.entity.Permission;
import com.forestapp.entity.Stand;
import com.forestapp.entity.User;
import com.forestapp.enums.AccessRoleCode;
import com.forestapp.enums.AlertStatus;
import com.forestapp.enums.ExploitationStatus;
import com.forestapp.enums.RequestStatus;
import com.forestapp.enums.UserRole;
import com.forestapp.exception.BadRequestException;
import com.forestapp.exception.ForbiddenOperationException;
import com.forestapp.exception.NotFoundException;
import com.forestapp.mapper.AlertMapper;
import com.forestapp.mapper.ExploitationLotMapper;
import com.forestapp.mapper.ForestMapper;
import com.forestapp.mapper.MarkingVisitMapper;
import com.forestapp.repository.AccessRoleRepository;
import com.forestapp.repository.AlertRepository;
import com.forestapp.repository.AlertSettingsRepository;
import com.forestapp.repository.CuttingRequestRepository;
import com.forestapp.repository.ExploitationLotRepository;
import com.forestapp.repository.ForestRepository;
import com.forestapp.repository.MarkingVisitRepository;
import com.forestapp.repository.StandRepository;
import com.forestapp.repository.UserRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class Assignment3AdminService {

    private final UserRepository userRepository;
    private final AccessRoleRepository accessRoleRepository;
    private final ForestRepository forestRepository;
    private final StandRepository standRepository;
    private final CuttingRequestRepository cuttingRequestRepository;
    private final MarkingVisitRepository markingVisitRepository;
    private final ExploitationLotRepository exploitationLotRepository;
    private final AlertRepository alertRepository;
    private final AlertSettingsRepository alertSettingsRepository;
    private final PasswordEncoder passwordEncoder;
    private final ForestMapper forestMapper;
    private final MarkingVisitMapper markingVisitMapper;
    private final ExploitationLotMapper exploitationLotMapper;
    private final AlertMapper alertMapper;

    public Assignment3AdminService(UserRepository userRepository,
                                   AccessRoleRepository accessRoleRepository,
                                   ForestRepository forestRepository,
                                   StandRepository standRepository,
                                   CuttingRequestRepository cuttingRequestRepository,
                                   MarkingVisitRepository markingVisitRepository,
                                   ExploitationLotRepository exploitationLotRepository,
                                   AlertRepository alertRepository,
                                   AlertSettingsRepository alertSettingsRepository,
                                   PasswordEncoder passwordEncoder,
                                   ForestMapper forestMapper,
                                   MarkingVisitMapper markingVisitMapper,
                                   ExploitationLotMapper exploitationLotMapper,
                                   AlertMapper alertMapper) {
        this.userRepository = userRepository;
        this.accessRoleRepository = accessRoleRepository;
        this.forestRepository = forestRepository;
        this.standRepository = standRepository;
        this.cuttingRequestRepository = cuttingRequestRepository;
        this.markingVisitRepository = markingVisitRepository;
        this.exploitationLotRepository = exploitationLotRepository;
        this.alertRepository = alertRepository;
        this.alertSettingsRepository = alertSettingsRepository;
        this.passwordEncoder = passwordEncoder;
        this.forestMapper = forestMapper;
        this.markingVisitMapper = markingVisitMapper;
        this.exploitationLotMapper = exploitationLotMapper;
        this.alertMapper = alertMapper;
    }

    @Transactional(readOnly = true)
    public List<AdminUserResponse> getUsers() {
        return userRepository.findAll(Sort.by(Sort.Direction.ASC, "name")).stream()
                .map(this::mapUser)
                .collect(Collectors.toList());
    }

    public AdminUserResponse createUser(AdminUserRequest request) {
        if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
            throw new BadRequestException("A password is required when creating a user.");
        }
        if (request.getSecurityPhrase() == null || request.getSecurityPhrase().trim().isEmpty()) {
            throw new BadRequestException("A security phrase is required when creating a user.");
        }
        if (userRepository.existsByEmail(request.getEmail().trim().toLowerCase())) {
            throw new BadRequestException("A user with this email already exists.");
        }

        User user = User.builder()
                .name(request.getName().trim())
                .email(request.getEmail().trim().toLowerCase())
                .password(passwordEncoder.encode(request.getPassword()))
                .securityPhraseHash(passwordEncoder.encode(request.getSecurityPhrase().trim()))
                .role(request.getRole())
                .accessRoles(resolveAccessRoles(request.getAccessRoles()))
                .build();

        return mapUser(userRepository.save(user));
    }

    public AdminUserResponse updateUser(Long id, AdminUserRequest request) {
        User user = getUser(id);
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (!user.getEmail().equalsIgnoreCase(normalizedEmail) && userRepository.existsByEmail(normalizedEmail)) {
            throw new BadRequestException("A user with this email already exists.");
        }

        user.setName(request.getName().trim());
        user.setEmail(normalizedEmail);
        user.setRole(request.getRole());
        user.setAccessRoles(resolveAccessRoles(request.getAccessRoles()));
        if (request.getPassword() != null && !request.getPassword().trim().isEmpty()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        if (request.getSecurityPhrase() != null && !request.getSecurityPhrase().trim().isEmpty()) {
            user.setSecurityPhraseHash(passwordEncoder.encode(request.getSecurityPhrase().trim()));
        }

        return mapUser(userRepository.save(user));
    }

    public void deleteUser(Long id) {
        User user = getUser(id);
        try {
            userRepository.delete(user);
            userRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new BadRequestException("This user is linked to persisted forestry records and cannot be deleted yet.");
        }
    }

    @Transactional(readOnly = true)
    public Assignment3ReferenceDataResponse getReferenceData() {
        List<LookupItem> users = userRepository.findAll(Sort.by(Sort.Direction.ASC, "name")).stream()
                .map(user -> LookupItem.builder()
                        .id(user.getId())
                        .label(user.getName())
                        .meta(user.getRole().name() + " / " + user.getEmail())
                        .build())
                .collect(Collectors.toList());

        List<LookupItem> forests = forestRepository.findAll(Sort.by(Sort.Direction.ASC, "name")).stream()
                .map(forest -> LookupItem.builder()
                        .id(forest.getId())
                        .label(forest.getName())
                        .meta(forest.getCounty() + " / " + forest.getCode())
                        .build())
                .collect(Collectors.toList());

        List<LookupItem> stands = standRepository.findAll(Sort.by(Sort.Direction.ASC, "species")).stream()
                .map(stand -> LookupItem.builder()
                        .id(stand.getId())
                        .label(stand.getSpecies())
                        .meta(stand.getForest().getName() + " / allowed " + stand.getAllowedVolume())
                        .build())
                .collect(Collectors.toList());

        List<LookupItem> requests = cuttingRequestRepository.findAll(Sort.by(Sort.Direction.DESC, "submittedAt")).stream()
                .map(request -> LookupItem.builder()
                        .id(request.getId())
                        .label(request.getForest().getName() + " / " + request.getStand().getSpecies())
                        .meta(request.getStatus().name() + " / " + request.getRequester().getName())
                        .build())
                .collect(Collectors.toList());

        return Assignment3ReferenceDataResponse.builder()
                .users(users)
                .forests(forests)
                .stands(stands)
                .requests(requests)
                .accessRoles(Arrays.stream(AccessRoleCode.values()).map(Enum::name).collect(Collectors.toList()))
                .permissions(accessRoleRepository.findAll(Sort.by(Sort.Direction.ASC, "code")).stream()
                        .flatMap(accessRole -> accessRole.getPermissions().stream())
                        .map(Permission::getCode)
                        .map(Enum::name)
                        .distinct()
                        .collect(Collectors.toList()))
                .alertStatuses(Arrays.stream(AlertStatus.values()).map(Enum::name).collect(Collectors.toList()))
                .exploitationStatuses(Arrays.stream(ExploitationStatus.values()).map(Enum::name).collect(Collectors.toList()))
                .workspaceRoles(Arrays.stream(UserRole.values()).map(Enum::name).collect(Collectors.toList()))
                .build();
    }

    public ForestResponse updateForest(Long id, ForestCreateRequest request) {
        Forest forest = getForest(id);
        User owner = getUser(request.getOwnerId());
        User responsibleOcol = getUser(request.getResponsibleOcolId());
        if (responsibleOcol.getRole() != UserRole.OCOL) {
            throw new ForbiddenOperationException("Responsible Ocol must use the OCOL workspace role.");
        }
        forest.setCode(request.getCode().trim());
        forest.setName(request.getName().trim());
        forest.setCounty(request.getCounty().trim());
        forest.setLocality(request.getLocality().trim());
        forest.setArea(request.getArea());
        forest.setProtectionStatus(request.getProtectionStatus().trim());
        forest.setOwner(owner);
        forest.setResponsibleOcol(responsibleOcol);
        return forestMapper.toResponse(forestRepository.save(forest));
    }

    public void deleteForest(Long id) {
        Forest forest = getForest(id);
        try {
            forestRepository.delete(forest);
            forestRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new BadRequestException("This forest still has stands, requests, lots, or alerts linked to it.");
        }
    }

    public StandResponse createStand(AdminStandRequest request) {
        Stand stand = Stand.builder()
                .forest(getForest(request.getForestId()))
                .species(request.getSpecies().trim())
                .age(request.getAge())
                .area(request.getArea())
                .allowedVolume(request.getAllowedVolume())
                .interventionType(request.getInterventionType().trim())
                .build();
        return mapStand(standRepository.save(stand));
    }

    public StandResponse updateStand(Long id, AdminStandRequest request) {
        Stand stand = getStand(id);
        stand.setForest(getForest(request.getForestId()));
        stand.setSpecies(request.getSpecies().trim());
        stand.setAge(request.getAge());
        stand.setArea(request.getArea());
        stand.setAllowedVolume(request.getAllowedVolume());
        stand.setInterventionType(request.getInterventionType().trim());
        return mapStand(standRepository.save(stand));
    }

    public void deleteStand(Long id) {
        Stand stand = getStand(id);
        try {
            standRepository.delete(stand);
            standRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new BadRequestException("This stand is still referenced by persisted cutting requests.");
        }
    }

    public MarkingVisitResponse updateMarkingVisit(Long id, MarkingVisitCreateRequest request) {
        MarkingVisit visit = getMarkingVisit(id);
        visit.setRequest(getCuttingRequest(request.getRequestId()));
        visit.setOfficial(resolveOcolUser(request.getOfficialId()));
        visit.setScheduledAt(request.getScheduledAt());
        visit.setStatus(request.getStatus() == null ? "SCHEDULED" : request.getStatus().trim());
        return markingVisitMapper.toResponse(markingVisitRepository.save(visit));
    }

    public void deleteMarkingVisit(Long id) {
        markingVisitRepository.delete(getMarkingVisit(id));
        markingVisitRepository.flush();
    }

    public ExploitationLotResponse createExploitationLot(AdminExploitationLotRequest request) {
        ExploitationLot lot = ExploitationLot.builder()
                .forest(getForest(request.getForestId()))
                .contractor(resolveContractorUser(request.getContractorId()))
                .approvedVolume(request.getApprovedVolume())
                .startDate(request.getStartDate())
                .deadline(request.getDeadline())
                .status(request.getStatus())
                .sourceType(request.getSourceType().trim())
                .build();
        return exploitationLotMapper.toResponse(exploitationLotRepository.save(lot));
    }

    public ExploitationLotResponse updateExploitationLot(Long id, AdminExploitationLotRequest request) {
        ExploitationLot lot = getExploitationLot(id);
        lot.setForest(getForest(request.getForestId()));
        lot.setContractor(resolveContractorUser(request.getContractorId()));
        lot.setApprovedVolume(request.getApprovedVolume());
        lot.setStartDate(request.getStartDate());
        lot.setDeadline(request.getDeadline());
        lot.setStatus(request.getStatus());
        lot.setSourceType(request.getSourceType().trim());
        return exploitationLotMapper.toResponse(exploitationLotRepository.save(lot));
    }

    public void deleteExploitationLot(Long id) {
        exploitationLotRepository.delete(getExploitationLot(id));
        exploitationLotRepository.flush();
    }

    public AlertResponse createAlert(AdminAlertRequest request) {
        Alert alert = Alert.builder()
                .forest(getForest(request.getForestId()))
                .county(request.getCounty().trim())
                .changeArea(request.getChangeArea())
                .confidence(request.getConfidence())
                .status(request.getStatus())
                .createdAt(request.getCreatedAt())
                .build();
        return alertMapper.toResponse(alertRepository.save(alert));
    }

    public AlertResponse updateAlert(Long id, AdminAlertRequest request) {
        Alert alert = getAlert(id);
        alert.setForest(getForest(request.getForestId()));
        alert.setCounty(request.getCounty().trim());
        alert.setChangeArea(request.getChangeArea());
        alert.setConfidence(request.getConfidence());
        alert.setStatus(request.getStatus());
        alert.setCreatedAt(request.getCreatedAt());
        return alertMapper.toResponse(alertRepository.save(alert));
    }

    public void deleteAlert(Long id) {
        alertRepository.delete(getAlert(id));
        alertRepository.flush();
    }

    @Transactional(readOnly = true)
    public List<AdminAlertSettingsResponse> getAllAlertSettings() {
        return userRepository.findAll(Sort.by(Sort.Direction.ASC, "name")).stream()
                .map(user -> {
                    AlertSettings settings = alertSettingsRepository.findByUserId(user.getId())
                            .orElse(AlertSettings.builder()
                                    .user(user)
                                    .notificationsEnabled(Boolean.TRUE)
                                    .selectedCounties("")
                                    .build());
                    return AdminAlertSettingsResponse.builder()
                            .userId(user.getId())
                            .userName(user.getName())
                            .userEmail(user.getEmail())
                            .notificationsEnabled(settings.getNotificationsEnabled())
                            .counties(parseCounties(settings.getSelectedCounties()))
                            .build();
                })
                .collect(Collectors.toList());
    }

    public AlertSettingsResponse updateAlertSettings(Long userId, AlertSettingsRequest request) {
        User user = getUser(userId);
        AlertSettings settings = alertSettingsRepository.findByUserId(userId)
                .orElse(AlertSettings.builder()
                        .user(user)
                        .notificationsEnabled(Boolean.TRUE)
                        .selectedCounties("")
                        .build());
        settings.setNotificationsEnabled(request.getNotificationsEnabled() == null
                ? Boolean.TRUE
                : request.getNotificationsEnabled());
        settings.setSelectedCounties(request.getCounties() == null
                ? ""
                : request.getCounties().stream().collect(Collectors.joining(",")));
        AlertSettings saved = alertSettingsRepository.save(settings);
        return AlertSettingsResponse.builder()
                .notificationsEnabled(saved.getNotificationsEnabled())
                .counties(parseCounties(saved.getSelectedCounties()))
                .build();
    }

    private AdminUserResponse mapUser(User user) {
        List<String> accessRoles = user.getAccessRoles().stream()
                .map(accessRole -> accessRole.getCode().name())
                .sorted()
                .collect(Collectors.toList());
        List<String> permissions = user.getAccessRoles().stream()
                .flatMap(accessRole -> accessRole.getPermissions().stream())
                .map(permission -> permission.getCode().name())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
        return AdminUserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .accessRoles(accessRoles)
                .permissions(permissions)
                .build();
    }

    private Set<AccessRole> resolveAccessRoles(List<AccessRoleCode> accessRoleCodes) {
        if (accessRoleCodes == null || accessRoleCodes.isEmpty()) {
            throw new BadRequestException("At least one access role must be selected.");
        }
        Set<AccessRole> accessRoles = new LinkedHashSet<AccessRole>();
        for (AccessRoleCode accessRoleCode : accessRoleCodes) {
            AccessRole accessRole = accessRoleRepository.findByCode(accessRoleCode)
                    .orElseThrow(() -> new NotFoundException("Access role not found: " + accessRoleCode.name()));
            accessRoles.add(accessRole);
        }
        return accessRoles;
    }

    private User getUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found."));
    }

    private Forest getForest(Long id) {
        return forestRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Forest not found."));
    }

    private Stand getStand(Long id) {
        return standRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Stand not found."));
    }

    private CuttingRequest getCuttingRequest(Long id) {
        return cuttingRequestRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Cutting request not found."));
    }

    private MarkingVisit getMarkingVisit(Long id) {
        return markingVisitRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Marking visit not found."));
    }

    private ExploitationLot getExploitationLot(Long id) {
        return exploitationLotRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Exploitation lot not found."));
    }

    private Alert getAlert(Long id) {
        return alertRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Alert not found."));
    }

    private User resolveOcolUser(Long id) {
        User user = getUser(id);
        if (user.getRole() != UserRole.OCOL) {
            throw new BadRequestException("Only Ocol users can be assigned to marking visits.");
        }
        return user;
    }

    private User resolveContractorUser(Long id) {
        User user = getUser(id);
        if (user.getRole() != UserRole.CONTRACTOR) {
            throw new BadRequestException("Only contractor users can own exploitation lots.");
        }
        return user;
    }

    private StandResponse mapStand(Stand stand) {
        return StandResponse.builder()
                .id(stand.getId())
                .species(stand.getSpecies())
                .age(stand.getAge())
                .area(stand.getArea())
                .allowedVolume(stand.getAllowedVolume())
                .interventionType(stand.getInterventionType())
                .build();
    }

    private List<String> parseCounties(String selectedCounties) {
        if (selectedCounties == null || selectedCounties.trim().isEmpty()) {
            return new ArrayList<String>();
        }
        return Arrays.stream(selectedCounties.split(","))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .collect(Collectors.toList());
    }
}
