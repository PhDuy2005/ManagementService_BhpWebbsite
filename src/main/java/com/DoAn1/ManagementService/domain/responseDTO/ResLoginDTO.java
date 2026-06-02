package com.DoAn1.ManagementService.domain.responseDTO;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
@AllArgsConstructor
@Builder
public class ResLoginDTO {
    @JsonProperty("access_token")
    private String accessToken;
    private UserLogin user;
    private Role role;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserLogin {
        private UUID id;
        private String email;
        private String fullName;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserGetAccount {
        private UserLogin user;
        private Role role;
        private List<GradeAccess> grades;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserInsideToken {
        private UUID id;
        private String email;
        private String fullName;
        private String studentId;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Role {
        private Long roleId;
        private String roleName;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GradeAccess {
        private Long gradeId;
        private String gradeName;
        private LocalDate expiredDate;
    }
}
