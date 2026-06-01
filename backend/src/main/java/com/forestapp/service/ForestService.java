package com.forestapp.service;

import com.forestapp.dto.ForestCreateRequest;
import com.forestapp.dto.ForestResponse;
import com.forestapp.dto.PagedResponse;
import com.forestapp.entity.Forest;
import com.forestapp.entity.User;
import com.forestapp.enums.UserRole;
import com.forestapp.exception.ForbiddenOperationException;
import com.forestapp.exception.NotFoundException;
import com.forestapp.mapper.ForestMapper;
import com.forestapp.repository.ForestRepository;
import com.forestapp.repository.UserRepository;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ForestService {

    private final ForestRepository forestRepository;
    private final UserRepository userRepository;
    private final ForestMapper forestMapper;

    public ForestService(ForestRepository forestRepository,
                         UserRepository userRepository,
                         ForestMapper forestMapper) {
        this.forestRepository = forestRepository;
        this.userRepository = userRepository;
        this.forestMapper = forestMapper;
    }

    @Transactional(readOnly = true)
    public PagedResponse<ForestResponse> getForestsPage(UserRole role, Long userId, int page, int size) {
        PageRequest pageRequest = PageRequest.of(Math.max(0, page - 1), size);
        Page<Forest> forestPage;
        if (role == UserRole.CONTRACTOR) {
            forestPage = forestRepository.findByOwnerIdOrderByNameAsc(userId, pageRequest);
        } else if (role == UserRole.OCOL) {
            forestPage = forestRepository.findByResponsibleOcolIdOrderByNameAsc(userId, pageRequest);
        } else {
            forestPage = forestRepository.findAllByOrderByNameAsc(pageRequest);
        }

        return PagedResponse.<ForestResponse>builder()
                .items(forestPage.getContent().stream().map(forestMapper::toResponse).collect(Collectors.toList()))
                .page(page)
                .size(size)
                .totalItems(forestPage.getTotalElements())
                .totalPages(forestPage.getTotalPages())
                .build();
    }

    @Transactional(readOnly = true)
    public List<ForestResponse> getForests(UserRole role, Long userId) {
        List<Forest> forests;
        if (role == UserRole.CONTRACTOR) {
            forests = forestRepository.findByOwnerId(userId);
        } else if (role == UserRole.OCOL) {
            forests = forestRepository.findByResponsibleOcolId(userId);
        } else {
            forests = forestRepository.findAll();
        }
        return forests.stream().map(forestMapper::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ForestResponse getForest(Long id, UserRole role, Long userId) {
        Forest forest = getForestEntity(id);
        ensureForestAccess(forest, role, userId);
        return forestMapper.toResponse(forest);
    }

    public ForestResponse createForest(ForestCreateRequest request) {
        User owner = userRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new NotFoundException("Owner user not found."));
        User responsibleOcol = userRepository.findById(request.getResponsibleOcolId())
                .orElseThrow(() -> new NotFoundException("Responsible ocol user not found."));

        Forest forest = Forest.builder()
                .code(request.getCode())
                .name(request.getName())
                .county(request.getCounty())
                .locality(request.getLocality())
                .area(request.getArea())
                .protectionStatus(request.getProtectionStatus())
                .owner(owner)
                .responsibleOcol(responsibleOcol)
                .build();

        return forestMapper.toResponse(forestRepository.save(forest));
    }

    @Transactional(readOnly = true)
    public Forest getForestEntity(Long id) {
        return forestRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Forest not found."));
    }

    public void ensureForestAccess(Forest forest, UserRole role, Long userId) {
        boolean allowed = role == UserRole.AUTHORITY
                || (role == UserRole.CONTRACTOR && forest.getOwner().getId().equals(userId))
                || (role == UserRole.OCOL && forest.getResponsibleOcol().getId().equals(userId));
        if (!allowed) {
            throw new ForbiddenOperationException("You do not have access to this forest.");
        }
    }
}
