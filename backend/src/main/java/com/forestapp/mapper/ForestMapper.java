package com.forestapp.mapper;

import com.forestapp.dto.ForestResponse;
import com.forestapp.dto.StandResponse;
import com.forestapp.entity.Forest;
import com.forestapp.entity.Stand;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class ForestMapper {

    public ForestResponse toResponse(Forest forest) {
        List<StandResponse> stands = forest.getStands()
                .stream()
                .map(this::toStandResponse)
                .collect(Collectors.toList());

        BigDecimal totalAllowedVolume = forest.getStands()
                .stream()
                .map(Stand::getAllowedVolume)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return ForestResponse.builder()
                .id(forest.getId())
                .code(forest.getCode())
                .name(forest.getName())
                .county(forest.getCounty())
                .locality(forest.getLocality())
                .area(forest.getArea())
                .protectionStatus(forest.getProtectionStatus())
                .ownerId(forest.getOwner().getId())
                .ownerName(forest.getOwner().getName())
                .responsibleOcolId(forest.getResponsibleOcol().getId())
                .responsibleOcolName(forest.getResponsibleOcol().getName())
                .standCount(stands.size())
                .totalAllowedVolume(totalAllowedVolume)
                .stands(stands)
                .build();
    }

    private StandResponse toStandResponse(Stand stand) {
        return StandResponse.builder()
                .id(stand.getId())
                .species(stand.getSpecies())
                .age(stand.getAge())
                .area(stand.getArea())
                .allowedVolume(stand.getAllowedVolume())
                .interventionType(stand.getInterventionType())
                .build();
    }
}

