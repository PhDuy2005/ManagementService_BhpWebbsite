package com.DoAn1.ManagementService.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreateCostDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdateCostDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResCostDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResCostTagDTO;
import com.DoAn1.ManagementService.domain.table.Cost;
import com.DoAn1.ManagementService.domain.table.CostTag;
import com.DoAn1.ManagementService.domain.table.User;
import com.DoAn1.ManagementService.repository.CostRepository;
import com.DoAn1.ManagementService.repository.CostTagRepository;
import com.DoAn1.ManagementService.repository.UserRepository;
import com.DoAn1.ManagementService.util.error.IdInvalidException;

@Service
public class CostService {
    private static final Logger log = LoggerFactory.getLogger(CostService.class);
    private final CostRepository costRepository;
    private final UserRepository userRepository;
    private final CostTagRepository costTagRepository;

    public CostService(CostRepository costRepository, UserRepository userRepository, CostTagRepository costTagRepository) {
        this.costRepository = costRepository;
        this.userRepository = userRepository;
        this.costTagRepository = costTagRepository;
    }

    private User resolveUser(UUID userUuid) {
        log.debug(">>> Resolving user for cost: userUuid={}", userUuid);
        return userRepository.findById(userUuid)
                .orElseThrow(() -> new IdInvalidException("User with user_uuid " + userUuid + " does not exist"));
    }

    private CostTag resolveCostTag(Long costTagId) {
        log.debug(">>> Resolving cost tag for cost: costTagId={}", costTagId);
        return costTagRepository.findById(costTagId)
                .orElseThrow(() -> new IdInvalidException("Cost tag with id " + costTagId + " does not exist"));
    }

    private ResCostDTO.UserInfo buildUserInfo(User user) {
        if (user == null) {
            return null;
        }
        return ResCostDTO.UserInfo.builder()
                .userUuid(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .roleName(user.getRole() == null ? null : user.getRole().getName())
                .build();
    }

    private ResCostDTO convertToDTO(Cost cost) {
        return ResCostDTO.builder()
                .id(cost.getId())
                .name(cost.getName())
                .paidByUser(buildUserInfo(cost.getPaidByUser()))
                .amount(cost.getAmount())
                .paidStatus(cost.getPaidStatus())
                .debt(cost.getDebt())
                .confirmedByUser(buildUserInfo(cost.getConfirmedByUser()))
                .tag(cost.getTag() == null ? null : ResCostTagDTO.builder()
                        .id(cost.getTag().getId())
                        .name(cost.getTag().getName())
                        .createdAt(cost.getTag().getCreatedAt())
                        .updatedAt(cost.getTag().getUpdatedAt())
                        .createdBy(cost.getTag().getCreatedBy())
                        .updatedBy(cost.getTag().getUpdatedBy())
                        .build())
                .createdAt(cost.getCreatedAt())
                .updatedAt(cost.getUpdatedAt())
                .createdBy(cost.getCreatedBy())
                .updatedBy(cost.getUpdatedBy())
                .build();
    }

    @Transactional
    public ResCostDTO createCost(ReqCreateCostDTO request) {
        log.info(">>> Creating cost: name={}, paidByUserUuid={}, costTagId={}, paidStatus={}", request.getName(),
                request.getPaidByUserUuid(), request.getCostTagId(), request.getPaidStatus());
        BigDecimal debt = request.getDebt() == null ? BigDecimal.ZERO : request.getDebt();
        Cost cost = Cost.builder()
                .name(request.getName())
                .paidByUser(resolveUser(request.getPaidByUserUuid()))
                .amount(request.getAmount())
                .paidStatus(request.getPaidStatus())
                .debt(debt)
                .confirmedByUser(request.getConfirmedByUserUuid() == null ? null : resolveUser(request.getConfirmedByUserUuid()))
                .tag(request.getCostTagId() == null ? null : resolveCostTag(request.getCostTagId()))
                .build();
        Cost savedCost = costRepository.save(cost);
        log.info(">>> Cost created successfully: id={}, name={}", savedCost.getId(), savedCost.getName());
        return convertToDTO(savedCost);
    }

    @Transactional(readOnly = true)
    public List<ResCostDTO> fetchAllCosts() {
        log.debug(">>> Fetching all costs");
        return costRepository.findAll().stream().map(this::convertToDTO).toList();
    }

    @Transactional(readOnly = true)
    public ResCostDTO fetchCostById(UUID id) {
        log.debug(">>> Fetching cost by id: id={}", id);
        Cost cost = costRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Cost with id " + id + " does not exist"));
        return convertToDTO(cost);
    }

    @Transactional
    public ResCostDTO updateCost(UUID id, ReqUpdateCostDTO request) {
        log.info(">>> Updating cost: id={}", id);
        Cost cost = costRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Cost with id " + id + " does not exist"));

        if (request.getName() != null) {
            cost.setName(request.getName());
        }
        if (request.getPaidByUserUuid() != null) {
            cost.setPaidByUser(resolveUser(request.getPaidByUserUuid()));
        }
        if (request.getAmount() != null) {
            cost.setAmount(request.getAmount());
        }
        if (request.getPaidStatus() != null) {
            cost.setPaidStatus(request.getPaidStatus());
        }
        if (request.getDebt() != null) {
            cost.setDebt(request.getDebt());
        }
        if (request.getConfirmedByUserUuid() != null) {
            cost.setConfirmedByUser(resolveUser(request.getConfirmedByUserUuid()));
        }
        if (request.getCostTagId() != null) {
            cost.setTag(resolveCostTag(request.getCostTagId()));
        }

        Cost savedCost = costRepository.save(cost);
        log.info(">>> Cost updated successfully: id={}, name={}", savedCost.getId(), savedCost.getName());
        return convertToDTO(savedCost);
    }

    @Transactional
    public void deleteCost(UUID id) {
        log.info(">>> Deleting cost: id={}", id);
        Cost cost = costRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Cost with id " + id + " does not exist"));
        costRepository.delete(cost);
        log.info(">>> Cost deleted successfully: id={}", id);
    }
}
