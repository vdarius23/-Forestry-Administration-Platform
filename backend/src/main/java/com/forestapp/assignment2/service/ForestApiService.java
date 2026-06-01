package com.forestapp.assignment2.service;

import com.forestapp.assignment2.domain.UserRole;
import com.forestapp.assignment2.dto.ForestResponse;
import com.forestapp.assignment2.dto.PagedResponse;
import com.forestapp.assignment2.dto.StandResponse;
import com.forestapp.assignment2.exception.ApiException;
import com.forestapp.assignment2.model.DemoUser;
import com.forestapp.assignment2.model.Forest;
import com.forestapp.assignment2.model.Stand;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class ForestApiService {

  private final Assignment2Store store;
  private final PaginationSupport paginationSupport;

  public ForestApiService(Assignment2Store store, PaginationSupport paginationSupport) {
    this.store = store;
    this.paginationSupport = paginationSupport;
  }

  public PagedResponse<ForestResponse> getForests(DemoUser user, int page, int size) {
    List<ForestResponse> items =
        store.forests().stream()
            .filter(forest -> canSeeForest(forest, user))
            .map(this::toForestResponse)
            .collect(Collectors.toList());
    return paginationSupport.paginate(items, page, size);
  }

  public ForestResponse getForest(Long id, DemoUser user) {
    Forest forest =
        store.findForestById(id)
            .filter(item -> canSeeForest(item, user))
            .orElseThrow(
                () -> new ApiException(HttpStatus.NOT_FOUND, "Forest details could not be found."));
    return toForestResponse(forest);
  }

  public boolean canSeeForest(Forest forest, DemoUser user) {
    if (user.getRole() == UserRole.AUTHORITY) {
      return true;
    }
    if (user.getRole() == UserRole.CONTRACTOR) {
      return forest.getOwnerId().equals(user.getId());
    }
    return forest.getResponsibleOcolId().equals(user.getId());
  }

  public Forest findForestOrThrow(Long id) {
    return store
        .findForestById(id)
        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Please choose a forest."));
  }

  public Stand findStandOrThrow(Forest forest, Long standId) {
    return forest.getStands().stream()
        .filter(stand -> stand.getId().equals(standId))
        .findFirst()
        .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Please choose a stand."));
  }

  public ForestResponse toForestResponse(Forest forest) {
    DemoUser owner = store.findUserById(forest.getOwnerId()).orElse(null);
    DemoUser ocol = store.findUserById(forest.getResponsibleOcolId()).orElse(null);
    double totalAllowedVolume =
        forest.getStands().stream().mapToDouble(Stand::getAllowedVolume).sum();

    return ForestResponse.builder()
        .id(forest.getId())
        .code(forest.getCode())
        .name(forest.getName())
        .county(forest.getCounty())
        .locality(forest.getLocality())
        .area(forest.getArea())
        .protectionStatus(forest.getProtectionStatus())
        .ownerId(forest.getOwnerId())
        .responsibleOcolId(forest.getResponsibleOcolId())
        .ownerName(owner != null ? owner.getName() : "Unknown owner")
        .responsibleOcolName(ocol != null ? ocol.getName() : "Unknown ocol")
        .standCount(forest.getStands().size())
        .totalAllowedVolume(totalAllowedVolume)
        .stands(
            forest.getStands().stream()
                .map(
                    stand ->
                        StandResponse.builder()
                            .id(stand.getId())
                            .species(stand.getSpecies())
                            .age(stand.getAge())
                            .area(stand.getArea())
                            .allowedVolume(stand.getAllowedVolume())
                            .interventionType(stand.getInterventionType())
                            .build())
                .collect(Collectors.toList()))
        .build();
  }
}
