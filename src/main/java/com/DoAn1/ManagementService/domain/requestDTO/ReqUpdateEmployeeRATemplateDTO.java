package com.DoAn1.ManagementService.domain.requestDTO;

import java.util.List;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReqUpdateEmployeeRATemplateDTO {
    private String name;
    private UUID timetableTemplateId;
    private List<ReqEmployeeRATemplateItemDTO> items;
}
