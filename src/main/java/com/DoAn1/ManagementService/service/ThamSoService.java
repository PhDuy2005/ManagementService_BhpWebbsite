package com.DoAn1.ManagementService.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.DoAn1.ManagementService.domain.responseDTO.ResThamSoDTO;
import com.DoAn1.ManagementService.domain.table.ThamSo;
import com.DoAn1.ManagementService.repository.ThamSoRepository;

@Service
public class ThamSoService {
    private static final Logger log = LoggerFactory.getLogger(ThamSoService.class);
    private final ThamSoRepository thamSoRepository;

    public ThamSoService(ThamSoRepository thamSoRepository) {
        this.thamSoRepository = thamSoRepository;
    }

    private ResThamSoDTO convertToDTO(ThamSo thamSo) {
        return ResThamSoDTO.builder()
                .configKey(thamSo.getConfigKey())
                .configValue(thamSo.getConfigValue())
                .createdAt(thamSo.getCreatedAt())
                .updatedAt(thamSo.getUpdatedAt())
                .createdBy(thamSo.getCreatedBy())
                .updatedBy(thamSo.getUpdatedBy())
                .build();
    }

    @Transactional(readOnly = true)
    public List<ResThamSoDTO> fetchAllThamSo() {
        log.debug(">>> Fetching all tham so");
        return thamSoRepository.findAll().stream()
                .sorted(java.util.Comparator.comparing(ThamSo::getConfigKey))
                .map(this::convertToDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ResThamSoDTO> fetchAllThamSoBySchoolYear(Integer schoolYear) {
        log.debug(">>> Fetching tham so by schoolYear: schoolYear={}", schoolYear);
        return thamSoRepository.findAllBySchoolYear(schoolYear).stream()
                .map(this::convertToDTO)
                .toList();
    }
}
