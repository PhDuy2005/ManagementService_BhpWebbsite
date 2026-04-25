package com.DoAn1.ManagementService.domain.requestDTO;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReqUpdateGradeDTO {
    @NotBlank(message = "Ten grade khong duoc de trong")
    private String name;
}
