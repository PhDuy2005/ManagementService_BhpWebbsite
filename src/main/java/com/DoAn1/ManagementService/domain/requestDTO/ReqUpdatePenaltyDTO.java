package com.DoAn1.ManagementService.domain.requestDTO;

import java.util.Set;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReqUpdatePenaltyDTO {
    private UUID lessonUuid;
    private UUID userUuid;
    private String content;
    private Set<Long> tagIds;
}
