package com.DoAn1.ManagementService.util;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.DoAn1.ManagementService.domain.table.Grade;
import com.DoAn1.ManagementService.domain.table.Period;
import com.DoAn1.ManagementService.domain.table.Student;
import com.DoAn1.ManagementService.repository.PeriodRepository;
import com.DoAn1.ManagementService.repository.StudentRepository;

import com.nimbusds.jose.util.Base64;
import com.DoAn1.ManagementService.domain.responseDTO.ResLoginDTO;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

@Service
public class SecurityUtil {
    public static final MacAlgorithm JWT_ALGORITHM = MacAlgorithm.from("HS256");

    private final JwtEncoder jwtEncoder;
    private final StudentRepository studentRepository;
    private final PeriodRepository periodRepository;

    public SecurityUtil(JwtEncoder jwtEncoder, StudentRepository studentRepository, PeriodRepository periodRepository) {
        this.jwtEncoder = jwtEncoder;
        this.studentRepository = studentRepository;
        this.periodRepository = periodRepository;
    }

    @Value("${se113.jwt.base64-secret}")
    private String jwtKey;

    @Value("${se113.jwt.access-token-validity-in-seconds}")
    private Long accessTokenExpiration;

    @Value("${se113.jwt.refresh-token-validity-in-seconds}")
    private Long refreshTokenExpiration;

    @Transactional(readOnly = true)
    public String createAccessToken(String email, ResLoginDTO dto) {
        ResLoginDTO.Role role = dto.getRole();
        ResLoginDTO.UserInsideToken userInsideToken = new ResLoginDTO.UserInsideToken();
        userInsideToken.setId(dto.getUser().getId());
        userInsideToken.setEmail(dto.getUser().getEmail());
        userInsideToken.setFullName(dto.getUser().getFullName());
        userInsideToken.setStudentId(resolveStudentIdClaim(dto.getUser().getId(), role));

        Instant now = Instant.now();
        Instant expirationTime = now.plusSeconds(accessTokenExpiration);

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuedAt(now)
                .expiresAt(expirationTime)
                .subject(email)
                .claim("user", userInsideToken)
                .claim("role", role)
                .claim("grades", buildStudentGradeClaims(dto.getUser().getId()))
                .build();

        JwsHeader jwsHeader = JwsHeader.with(JWT_ALGORITHM).build();
        return this.jwtEncoder.encode(JwtEncoderParameters.from(jwsHeader, claims)).getTokenValue();
    }

    public String createRefreshToken(String email, ResLoginDTO dto) {
        ResLoginDTO.UserInsideToken userInsideToken = new ResLoginDTO.UserInsideToken();
        userInsideToken.setId(dto.getUser().getId());
        userInsideToken.setEmail(dto.getUser().getEmail());
        userInsideToken.setFullName(dto.getUser().getFullName());

        Instant now = Instant.now();
        Instant expirationTime = now.plusSeconds(refreshTokenExpiration);

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuedAt(now)
                .expiresAt(expirationTime)
                .subject(email)
                .claim("user", userInsideToken)
                .build();

        JwsHeader jwsHeader = JwsHeader.with(JWT_ALGORITHM).build();
        return this.jwtEncoder.encode(JwtEncoderParameters.from(jwsHeader, claims)).getTokenValue();
    }

    public Jwt checkValidRefreshToken(String token) {
        NimbusJwtDecoder jwtDecoder = NimbusJwtDecoder.withSecretKey(
                getSecretKey()).macAlgorithm(SecurityUtil.JWT_ALGORITHM).build();
        try {
            Jwt jwt = jwtDecoder.decode(token);
            System.out.println(">>>> Refresh token is valid");
            return jwt;
        } catch (Exception e) {
            System.out.println(">>>> Refresh token error: " + e.getMessage());
            throw e;
        }
    }

    public static Optional<String> getCurrentUserLogin() {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        return Optional.ofNullable(extractPrincipal(securityContext.getAuthentication()));
    }

    public static Optional<Jwt> getCurrentUserJwt() {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        Authentication authentication = securityContext.getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt) {
            return Optional.of(jwt);
        }
        return Optional.empty();
    }

    private static String extractPrincipal(Authentication authentication) {
        if (authentication == null) {
            return null;
        } else if (authentication.getPrincipal() instanceof UserDetails springSecurityUser) {
            return springSecurityUser.getUsername();
        } else if (authentication.getPrincipal() instanceof Jwt jwt) {
            return jwt.getSubject();
        } else if (authentication.getPrincipal() instanceof String s) {
            return s;
        }
        return null;
    }

    public static boolean hasCurrentUserAnyOfAuthorities(String... authorities) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (authentication != null &&
                getAuthorities(authentication)
                    .anyMatch(authority -> Arrays.asList(authorities).contains(authority)));
    }

    public static boolean hasCurrentUserThisAuthority(String authority) {
        return hasCurrentUserAnyOfAuthorities(authority);
    }

    private static Stream<String> getAuthorities(Authentication authentication) {
        return authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority);
    }

    @SuppressWarnings("unchecked")
    public static List<ResLoginDTO.GradeAccess> getCurrentUserGradeAccessesFromToken() {
        return getCurrentUserJwt()
                .map(jwt -> {
                    Object rawGrades = jwt.getClaims().get("grades");
                    if (!(rawGrades instanceof List<?> rawGradeList)) {
                        return List.<ResLoginDTO.GradeAccess>of();
                    }

                    List<ResLoginDTO.GradeAccess> gradeAccesses = new ArrayList<>();
                    for (Object rawGrade : rawGradeList) {
                        if (!(rawGrade instanceof Map<?, ?> rawGradeMap)) {
                            continue;
                        }

                        Object gradeIdValue = rawGradeMap.get("gradeId");
                        Object gradeNameValue = rawGradeMap.get("gradeName");
                        Object expiredDateValue = rawGradeMap.get("expiredDate");

                        Long gradeId = gradeIdValue instanceof Number number ? number.longValue() : null;
                        String gradeName = gradeNameValue instanceof String value ? value : null;
                        LocalDate expiredDate = expiredDateValue instanceof String value ? LocalDate.parse(value) : null;

                        if (gradeId == null || gradeName == null) {
                            continue;
                        }

                        gradeAccesses.add(new ResLoginDTO.GradeAccess(gradeId, gradeName, expiredDate));
                    }
                    return gradeAccesses;
                })
                .orElse(List.of());
    }

    private SecretKey getSecretKey() {
        byte[] keyBytes = Base64.from(jwtKey).decode();
        return new SecretKeySpec(keyBytes, 0, keyBytes.length, JWT_ALGORITHM.getName());
    }

    @Transactional(readOnly = true)
    public List<ResLoginDTO.GradeAccess> resolveStudentGradeAccesses(UUID userId) {
        Student student = studentRepository.findById(userId).orElse(null);
        if (student == null || student.getGrades() == null || student.getGrades().isEmpty()) {
            return List.of();
        }

        List<Period> periods = periodRepository.findByStudentId(userId);
        Map<Long, LocalDate> latestExpiredDateByGradeId = new LinkedHashMap<>();

        for (Period period : periods) {
            if (period.getGrade() == null || period.getEstimateExpireDate() == null) {
                continue;
            }

            Long gradeId = period.getGrade().getId();
            LocalDate expiredDate = period.getEstimateExpireDate();
            latestExpiredDateByGradeId.merge(gradeId, expiredDate,
                    (current, candidate) -> candidate.isAfter(current) ? candidate : current);
        }

        List<Grade> sortedGrades = student.getGrades().stream()
                .sorted(Comparator.comparing(Grade::getId))
                .toList();

        List<ResLoginDTO.GradeAccess> gradeAccesses = new ArrayList<>();
        for (Grade grade : sortedGrades) {
            gradeAccesses.add(new ResLoginDTO.GradeAccess(
                    grade.getId(),
                    grade.getName(),
                    latestExpiredDateByGradeId.get(grade.getId())));
        }

        return gradeAccesses;
    }

    private List<Map<String, Object>> buildStudentGradeClaims(UUID userId) {
        return resolveStudentGradeAccesses(userId).stream()
                .map(gradeAccess -> {
                    Map<String, Object> gradeClaim = new LinkedHashMap<>();
                    gradeClaim.put("gradeId", gradeAccess.getGradeId());
                    gradeClaim.put("gradeName", gradeAccess.getGradeName());
                    gradeClaim.put("expiredDate", gradeAccess.getExpiredDate());
                    return gradeClaim;
                })
                .toList();
    }

    private String resolveStudentIdClaim(UUID userId, ResLoginDTO.Role role) {
        if (role == null || role.getRoleName() == null || !"STUDENT".equalsIgnoreCase(role.getRoleName())) {
            return null;
        }

        return studentRepository.findById(userId)
                .map(Student::getStudentId)
                .orElse(null);
    }
}
