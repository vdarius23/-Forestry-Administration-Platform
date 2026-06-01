package com.forestapp.service;

import com.forestapp.dto.MarkingVisitCreateRequest;
import com.forestapp.dto.MarkingVisitResponse;
import com.forestapp.entity.CuttingRequest;
import com.forestapp.entity.MarkingVisit;
import com.forestapp.entity.User;
import com.forestapp.enums.RequestStatus;
import com.forestapp.enums.UserRole;
import com.forestapp.exception.ForbiddenOperationException;
import com.forestapp.exception.NotFoundException;
import com.forestapp.mapper.MarkingVisitMapper;
import com.forestapp.repository.CuttingRequestRepository;
import com.forestapp.repository.MarkingVisitRepository;
import com.forestapp.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class MarkingVisitService {

    private final MarkingVisitRepository markingVisitRepository;
    private final CuttingRequestRepository cuttingRequestRepository;
    private final UserRepository userRepository;
    private final MarkingVisitMapper markingVisitMapper;

    public MarkingVisitService(MarkingVisitRepository markingVisitRepository,
                               CuttingRequestRepository cuttingRequestRepository,
                               UserRepository userRepository,
                               MarkingVisitMapper markingVisitMapper) {
        this.markingVisitRepository = markingVisitRepository;
        this.cuttingRequestRepository = cuttingRequestRepository;
        this.userRepository = userRepository;
        this.markingVisitMapper = markingVisitMapper;
    }

    public MarkingVisitResponse createVisit(MarkingVisitCreateRequest payload, Long ocolUserId) {
        CuttingRequest request = cuttingRequestRepository.findById(payload.getRequestId())
                .orElseThrow(() -> new NotFoundException("Cutting request not found."));
        if (!request.getForest().getResponsibleOcol().getId().equals(ocolUserId)) {
            throw new ForbiddenOperationException("You can schedule visits only for your own district requests.");
        }

        User official = resolveOfficial(payload.getOfficialId(), ocolUserId);
        MarkingVisit visit = MarkingVisit.builder()
                .request(request)
                .official(official)
                .scheduledAt(payload.getScheduledAt())
                .status(payload.getStatus() == null ? "SCHEDULED" : payload.getStatus())
                .build();

        request.setStatus(RequestStatus.MARKING_SCHEDULED);
        request.setUpdatedAt(LocalDateTime.now());
        cuttingRequestRepository.save(request);

        return markingVisitMapper.toResponse(markingVisitRepository.save(visit));
    }

    @Transactional(readOnly = true)
    public List<MarkingVisitResponse> getVisits(UserRole role, Long userId) {
        List<MarkingVisit> visits;
        if (role == UserRole.CONTRACTOR) {
            visits = markingVisitRepository.findByRequestRequesterIdOrderByScheduledAtDesc(userId);
        } else if (role == UserRole.OCOL) {
            visits = markingVisitRepository.findByRequestForestResponsibleOcolIdOrderByScheduledAtDesc(userId);
        } else {
            visits = markingVisitRepository.findAll().stream()
                    .sorted(Comparator.comparing(MarkingVisit::getScheduledAt).reversed())
                    .collect(Collectors.toList());
        }
        return visits.stream().map(markingVisitMapper::toResponse).collect(Collectors.toList());
    }

    private User resolveOfficial(Long requestedOfficialId, Long fallbackOfficialId) {
        Long officialId = requestedOfficialId == null ? fallbackOfficialId : requestedOfficialId;
        User official = userRepository.findById(officialId)
                .orElseThrow(() -> new NotFoundException("Official user not found."));
        if (official.getRole() != UserRole.OCOL) {
            throw new ForbiddenOperationException("Marking visits must be assigned to Ocol users.");
        }
        return official;
    }
}
