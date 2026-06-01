package com.forestapp.service;

import com.forestapp.dto.CuttingRequestCreateRequest;
import com.forestapp.dto.CuttingRequestResponse;
import com.forestapp.dto.CuttingRequestReviewRequest;
import com.forestapp.dto.CuttingRequestUpdateRequest;
import com.forestapp.dto.PagedResponse;
import com.forestapp.entity.CuttingRequest;
import com.forestapp.entity.ExploitationLot;
import com.forestapp.entity.Forest;
import com.forestapp.entity.Stand;
import com.forestapp.enums.ExploitationStatus;
import com.forestapp.enums.RequestStatus;
import com.forestapp.enums.UserRole;
import com.forestapp.exception.BadRequestException;
import com.forestapp.exception.ForbiddenOperationException;
import com.forestapp.exception.NotFoundException;
import com.forestapp.mapper.CuttingRequestMapper;
import com.forestapp.repository.CuttingRequestRepository;
import com.forestapp.repository.ExploitationLotRepository;
import com.forestapp.repository.ForestRepository;
import com.forestapp.repository.StandRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CuttingRequestService {

    private final CuttingRequestRepository cuttingRequestRepository;
    private final ForestRepository forestRepository;
    private final StandRepository standRepository;
    private final CuttingRequestMapper cuttingRequestMapper;
    private final ExploitationLotRepository exploitationLotRepository;

    public CuttingRequestService(CuttingRequestRepository cuttingRequestRepository,
                                 ForestRepository forestRepository,
                                 StandRepository standRepository,
                                 CuttingRequestMapper cuttingRequestMapper,
                                 ExploitationLotRepository exploitationLotRepository) {
        this.cuttingRequestRepository = cuttingRequestRepository;
        this.forestRepository = forestRepository;
        this.standRepository = standRepository;
        this.cuttingRequestMapper = cuttingRequestMapper;
        this.exploitationLotRepository = exploitationLotRepository;
    }

    @Transactional(readOnly = true)
    public PagedResponse<CuttingRequestResponse> getRequestsPage(UserRole role,
                                                                 Long userId,
                                                                 int page,
                                                                 int size,
                                                                 RequestStatus status) {
        PageRequest pageRequest = PageRequest.of(Math.max(0, page - 1), size);
        Page<CuttingRequest> requestPage;

        if (role == UserRole.CONTRACTOR) {
            requestPage = status == null
                    ? cuttingRequestRepository.findByRequesterIdOrderBySubmittedAtDesc(userId, pageRequest)
                    : cuttingRequestRepository.findByRequesterIdAndStatusOrderBySubmittedAtDesc(userId, status, pageRequest);
        } else if (role == UserRole.OCOL) {
            requestPage = status == null
                    ? cuttingRequestRepository.findByForestResponsibleOcolIdOrderBySubmittedAtDesc(userId, pageRequest)
                    : cuttingRequestRepository.findByForestResponsibleOcolIdAndStatusOrderBySubmittedAtDesc(
                            userId, status, pageRequest);
        } else {
            requestPage = status == null
                    ? cuttingRequestRepository.findAllByOrderBySubmittedAtDesc(pageRequest)
                    : cuttingRequestRepository.findByStatusOrderBySubmittedAtDesc(status, pageRequest);
        }

        return PagedResponse.<CuttingRequestResponse>builder()
                .items(requestPage.getContent().stream()
                        .map(cuttingRequestMapper::toResponse)
                        .collect(Collectors.toList()))
                .page(page)
                .size(size)
                .totalItems(requestPage.getTotalElements())
                .totalPages(requestPage.getTotalPages())
                .build();
    }

    @Transactional(readOnly = true)
    public List<CuttingRequestResponse> getRequests(UserRole role, Long userId) {
        List<CuttingRequest> requests;
        if (role == UserRole.CONTRACTOR) {
            requests = cuttingRequestRepository.findByRequesterIdOrderBySubmittedAtDesc(userId);
        } else if (role == UserRole.OCOL) {
            requests = cuttingRequestRepository.findByForestResponsibleOcolIdOrderBySubmittedAtDesc(userId);
        } else {
            requests = cuttingRequestRepository.findAllByOrderBySubmittedAtDesc();
        }
        return requests.stream().map(cuttingRequestMapper::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CuttingRequestResponse getRequest(Long requestId, UserRole role, Long userId) {
        CuttingRequest request = getRequestEntity(requestId);
        ensureReadAccess(request, role, userId);
        return cuttingRequestMapper.toResponse(request);
    }

    public CuttingRequestResponse createRequest(CuttingRequestCreateRequest payload, Long requesterId) {
        Forest forest = forestRepository.findById(payload.getForestId())
                .orElseThrow(() -> new NotFoundException("Forest not found."));
        if (!forest.getOwner().getId().equals(requesterId)) {
            throw new ForbiddenOperationException("Contractors can create requests only for forests they own.");
        }

        Stand stand = validateStand(forest, payload.getStandId(), payload.getRequestedVolume());
        LocalDateTime now = LocalDateTime.now();

        CuttingRequest request = CuttingRequest.builder()
                .forest(forest)
                .stand(stand)
                .requester(forest.getOwner())
                .requestedVolume(payload.getRequestedVolume())
                .reason(payload.getReason())
                .status(RequestStatus.SUBMITTED)
                .submittedAt(now)
                .updatedAt(now)
                .build();

        return cuttingRequestMapper.toResponse(cuttingRequestRepository.save(request));
    }

    public CuttingRequestResponse updateRequest(Long requestId, CuttingRequestUpdateRequest payload, Long requesterId) {
        CuttingRequest request = getRequestEntity(requestId);
        ensureContractorCanEdit(request, requesterId);

        Stand stand = validateStand(request.getForest(), payload.getStandId(), payload.getRequestedVolume());
        request.setStand(stand);
        request.setRequestedVolume(payload.getRequestedVolume());
        request.setReason(payload.getReason());
        request.setUpdatedAt(LocalDateTime.now());

        return cuttingRequestMapper.toResponse(cuttingRequestRepository.save(request));
    }

    public void cancelRequest(Long requestId, Long requesterId) {
        CuttingRequest request = getRequestEntity(requestId);
        ensureContractorCanEdit(request, requesterId);
        request.setStatus(RequestStatus.CANCELLED);
        request.setUpdatedAt(LocalDateTime.now());
        cuttingRequestRepository.save(request);
    }

    public CuttingRequestResponse markUnderReview(Long requestId, CuttingRequestReviewRequest payload, Long ocolUserId) {
        CuttingRequest request = getRequestEntity(requestId);
        ensureOcolCanManage(request, ocolUserId);
        applyReviewChanges(request, payload);
        request.setStatus(RequestStatus.UNDER_REVIEW);
        request.setUpdatedAt(LocalDateTime.now());
        return cuttingRequestMapper.toResponse(cuttingRequestRepository.save(request));
    }

    public CuttingRequestResponse approveRequest(Long requestId, CuttingRequestReviewRequest payload, Long ocolUserId) {
        CuttingRequest request = getRequestEntity(requestId);
        ensureOcolCanManage(request, ocolUserId);
        applyReviewChanges(request, payload);
        request.setStatus(RequestStatus.APPROVED);
        request.setUpdatedAt(LocalDateTime.now());
        CuttingRequest saved = cuttingRequestRepository.save(request);
        syncExploitationLot(saved);
        return cuttingRequestMapper.toResponse(saved);
    }

    public CuttingRequestResponse rejectRequest(Long requestId, CuttingRequestReviewRequest payload, Long ocolUserId) {
        CuttingRequest request = getRequestEntity(requestId);
        ensureOcolCanManage(request, ocolUserId);
        if (payload != null && payload.getReviewerNotes() != null) {
            request.setReviewerNotes(payload.getReviewerNotes());
        }
        request.setStatus(RequestStatus.REJECTED);
        request.setUpdatedAt(LocalDateTime.now());
        return cuttingRequestMapper.toResponse(cuttingRequestRepository.save(request));
    }

    @Transactional(readOnly = true)
    public CuttingRequest getRequestEntity(Long requestId) {
        return cuttingRequestRepository.findById(requestId)
                .orElseThrow(() -> new NotFoundException("Cutting request not found."));
    }

    private void ensureReadAccess(CuttingRequest request, UserRole role, Long userId) {
        boolean allowed = role == UserRole.AUTHORITY
                || (role == UserRole.CONTRACTOR && request.getRequester().getId().equals(userId))
                || (role == UserRole.OCOL && request.getForest().getResponsibleOcol().getId().equals(userId));
        if (!allowed) {
            throw new ForbiddenOperationException("You do not have access to this request.");
        }
    }

    private void ensureContractorCanEdit(CuttingRequest request, Long requesterId) {
        if (!request.getRequester().getId().equals(requesterId)) {
            throw new ForbiddenOperationException("You can edit only your own requests.");
        }
        if (!Arrays.asList(RequestStatus.SUBMITTED, RequestStatus.UNDER_REVIEW).contains(request.getStatus())) {
            throw new BadRequestException("Only submitted or under review requests can be changed.");
        }
    }

    private void ensureOcolCanManage(CuttingRequest request, Long ocolUserId) {
        if (!request.getForest().getResponsibleOcol().getId().equals(ocolUserId)) {
            throw new ForbiddenOperationException("This request is not assigned to your district.");
        }
        if (request.getStatus() == RequestStatus.CANCELLED
                || request.getStatus() == RequestStatus.CUTTING_AUTHORIZED
                || request.getStatus() == RequestStatus.APPROVED
                || request.getStatus() == RequestStatus.REJECTED) {
            throw new BadRequestException("This request can no longer be managed.");
        }
    }

    private Stand validateStand(Forest forest, Long standId, BigDecimal requestedVolume) {
        Stand stand = standRepository.findById(standId)
                .orElseThrow(() -> new NotFoundException("Stand not found."));
        if (!stand.getForest().getId().equals(forest.getId())) {
            throw new BadRequestException("Selected stand does not belong to the forest.");
        }
        if (requestedVolume.compareTo(stand.getAllowedVolume()) > 0) {
            throw new BadRequestException("Requested volume cannot exceed the allowed stand volume.");
        }
        return stand;
    }

    private void applyReviewChanges(CuttingRequest request, CuttingRequestReviewRequest payload) {
        if (payload == null) {
            return;
        }
        if (payload.getAdjustedVolume() != null) {
            if (payload.getAdjustedVolume().compareTo(request.getStand().getAllowedVolume()) > 0) {
                throw new BadRequestException("Adjusted volume cannot exceed allowed stand volume.");
            }
            request.setRequestedVolume(payload.getAdjustedVolume());
        }
        if (payload.getReviewerNotes() != null) {
            request.setReviewerNotes(payload.getReviewerNotes());
        }
    }

    private void syncExploitationLot(CuttingRequest request) {
        ExploitationLot lot = ExploitationLot.builder()
                .forest(request.getForest())
                .contractor(request.getRequester())
                .approvedVolume(request.getRequestedVolume())
                .startDate(LocalDate.now().plusDays(7))
                .deadline(LocalDate.now().plusDays(60))
                .status(ExploitationStatus.PLANNED)
                .sourceType("REQUEST_APPROVAL")
                .build();
        exploitationLotRepository.save(lot);
    }
}
