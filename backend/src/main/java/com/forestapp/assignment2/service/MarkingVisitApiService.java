package com.forestapp.assignment2.service;

import com.forestapp.assignment2.domain.RequestStatus;
import com.forestapp.assignment2.domain.UserRole;
import com.forestapp.assignment2.dto.MarkingVisitCreateRequest;
import com.forestapp.assignment2.dto.MarkingVisitResponse;
import com.forestapp.assignment2.exception.ApiException;
import com.forestapp.assignment2.model.CuttingRequest;
import com.forestapp.assignment2.model.DemoUser;
import com.forestapp.assignment2.model.MarkingVisit;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class MarkingVisitApiService {

  private final Assignment2Store store;
  private final CuttingRequestApiService requestApiService;

  public MarkingVisitApiService(Assignment2Store store, CuttingRequestApiService requestApiService) {
    this.store = store;
    this.requestApiService = requestApiService;
  }

  public List<MarkingVisitResponse> getVisits(DemoUser user) {
    return store.markingVisits().stream()
        .filter(
            visit -> {
              if (user.getRole() == UserRole.AUTHORITY) {
                return true;
              }
              if (user.getRole() == UserRole.OCOL) {
                return visit.getOfficialId().equals(user.getId());
              }
              CuttingRequest request =
                  store.findRequestById(visit.getRequestId()).orElse(null);
              return request != null && request.getRequesterId().equals(user.getId());
            })
        .sorted(Comparator.comparing(MarkingVisit::getScheduledAt))
        .map(this::toResponse)
        .collect(Collectors.toList());
  }

  public MarkingVisitResponse createVisit(MarkingVisitCreateRequest payload, DemoUser user) {
    if (user.getRole() != UserRole.OCOL) {
      throw new ApiException(
          HttpStatus.FORBIDDEN, "Only Ocol users can schedule marking visits.");
    }

    CuttingRequest request =
        requestApiService.findVisibleRequestOrThrow(
            payload.getRequestId(), user, "The related request was not found for marking.");

    String scheduledAt;
    try {
      scheduledAt = OffsetDateTime.parse(payload.getScheduledAt()).withNano(0).toString();
    } catch (RuntimeException exception) {
      try {
        scheduledAt =
            LocalDateTime.parse(payload.getScheduledAt())
                .atZone(ZoneId.systemDefault())
                .toOffsetDateTime()
                .withNano(0)
                .toString();
      } catch (RuntimeException localDateTimeException) {
        throw new ApiException(
            HttpStatus.BAD_REQUEST, "Please choose a valid marking visit date.");
      }
    }

    MarkingVisit visit =
        MarkingVisit.builder()
            .id(store.nextVisitId())
            .requestId(request.getId())
            .officialId(user.getId())
            .scheduledAt(scheduledAt)
            .status(payload.getStatus() == null ? "SCHEDULED" : payload.getStatus())
            .build();
    store.saveMarkingVisit(visit);

    request.setStatus(RequestStatus.MARKING_SCHEDULED);
    request.setUpdatedAt(OffsetDateTime.now().withNano(0).toString());
    store.saveRequest(request);

    return toResponse(visit);
  }

  private MarkingVisitResponse toResponse(MarkingVisit visit) {
    DemoUser official = store.findUserById(visit.getOfficialId()).orElse(null);
    CuttingRequest request = store.findRequestById(visit.getRequestId()).orElse(null);
    String forestName =
        request == null
            ? "Unknown forest"
            : requestApiService.toResponse(request).getForestName();

    return MarkingVisitResponse.builder()
        .id(visit.getId())
        .requestId(visit.getRequestId())
        .officialName(official != null ? official.getName() : "Unknown official")
        .scheduledAt(visit.getScheduledAt())
        .status(visit.getStatus())
        .forestName(forestName)
        .build();
  }
}
