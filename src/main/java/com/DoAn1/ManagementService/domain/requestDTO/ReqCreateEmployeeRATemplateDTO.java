package com.DoAn1.ManagementService.domain.requestDTO;

import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReqCreateEmployeeRATemplateDTO {
    @NotBlank(message = "Ten employee RA template khong duoc de trong")
    private String name;

    @NotNull(message = "timetableTemplateId khong duoc de trong")
    private UUID timetableTemplateId;

    private List<ReqEmployeeRATemplateItemDTO> items;
}
