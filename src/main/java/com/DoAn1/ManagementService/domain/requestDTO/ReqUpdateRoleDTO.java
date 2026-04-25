package com.DoAn1.ManagementService.domain.requestDTO;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReqUpdateRoleDTO {

    @NotNull(message = "ID khong duoc de trong")
    private Long id;

    private String name;

    private String description;

    private Boolean active;
}
