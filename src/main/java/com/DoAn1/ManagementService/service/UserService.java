package com.DoAn1.ManagementService.service;

import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreateUserDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdateUserDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResLoginDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResRoleDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResUserDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResultPaginationDTO;
import com.DoAn1.ManagementService.domain.table.Role;
import com.DoAn1.ManagementService.domain.table.User;
import com.DoAn1.ManagementService.repository.RoleRepository;
import com.DoAn1.ManagementService.repository.UserRepository;
import com.DoAn1.ManagementService.util.error.IdInvalidException;

@Service
@Validated
public class UserService {
    private static final String STUDENT_ROLE_NAME = "STUDENT";
    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    private ResUserDTO convertToDTO(User user) {
        if (user == null) {
            return null;
        }

        return ResUserDTO.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .phoneNumber(user.getPhoneNumber())
                .fbLink(user.getFbLink())
                .email(user.getEmail())
                .role(user.getRole() == null ? null : ResRoleDTO.builder()
                        .id(user.getRole().getId())
                        .name(user.getRole().getName())
                        .description(user.getRole().getDescription())
                        .active(user.getRole().isActive())
                        .build())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .createdBy(user.getCreatedBy())
                .updatedBy(user.getUpdatedBy())
                .build();
    }

    private ResLoginDTO convertToLoginDTO(User user) {
        if (user == null) {
            return null;
        }

        ResLoginDTO.UserLogin userLogin = new ResLoginDTO.UserLogin(
                user.getId(),
                user.getEmail(),
                user.getFullName());

        ResLoginDTO.Role roleDTO = null;
        if (user.getRole() != null) {
            roleDTO = new ResLoginDTO.Role(user.getRole().getId(), user.getRole().getName());
        }

        return ResLoginDTO.builder()
                .user(userLogin)
                .role(roleDTO)
                .build();
    }

    @Transactional(readOnly = true)
    public User handleFindByEmail(String email) {
        log.debug(">>> Finding user by email: {}", email);
        return userRepository.findByEmail(email).orElse(null);
    }

    @Transactional(readOnly = true)
    public User handleFindByUsername(String username) {
        log.debug(">>> Finding user by username(email): {}", username);
        return userRepository.findByEmail(username).orElse(null);
    }

    @Transactional(readOnly = true)
    public User handleFindByEmailAndRefreshToken(String email, String refreshToken) {
        log.debug(">>> Finding user by email and refresh token: email={}", email);
        return userRepository.findByEmailAndRefreshToken(email, refreshToken).orElse(null);
    }

    @Transactional(readOnly = true)
    public ResUserDTO handleFetchUserById(UUID id) {
        log.debug(">>> Fetching user detail by id: {}", id);
        User user = userRepository.findById(id).orElse(null);
        return convertToDTO(user);
    }

    public User getUserById(UUID id) {
        return userRepository.findById(id).orElse(null);
    }

    @Transactional
    public ResUserDTO createUser(ReqCreateUserDTO request) {
        log.info(">>> Creating user: email={}, roleId={}", request.getEmail(), request.getRoleId());
        if (userRepository.existsByEmail(request.getEmail())) {
            log.warn(">>> Create user rejected because email already exists: {}", request.getEmail());
            throw new IllegalArgumentException("User with email '" + request.getEmail() + "' already exists");
        }

        Role role = roleRepository.findById(request.getRoleId())
                .orElseThrow(() -> new IdInvalidException("Role with id " + request.getRoleId() + " does not exist"));

        User user = User.builder()
                .fullName(request.getFullName())
                .phoneNumber(request.getPhoneNumber())
                .fbLink(request.getFbLink())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(role)
                .build();

        User savedUser = userRepository.save(user);
        log.info(">>> User created successfully: userId={}, email={}", savedUser.getId(), savedUser.getEmail());
        return convertToDTO(savedUser);
    }

    @Transactional
    public ResUserDTO updateUser(ReqUpdateUserDTO request) {
        log.info(">>> Updating user: userId={}", request.getId());
        User user = userRepository.findById(request.getId())
                .orElseThrow(() -> new IdInvalidException("User with id " + request.getId() + " does not exist"));

        if (request.getEmail() != null
                && !request.getEmail().equals(user.getEmail())
                && userRepository.existsByEmail(request.getEmail())) {
            log.warn(">>> Update user rejected because new email already exists: userId={}, newEmail={}",
                    request.getId(), request.getEmail());
            throw new IllegalArgumentException("User with email '" + request.getEmail() + "' already exists");
        }

        if (request.getFullName() != null) {
            user.setFullName(request.getFullName());
        }
        if (request.getPhoneNumber() != null) {
            user.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getFbLink() != null) {
            user.setFbLink(request.getFbLink());
        }
        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }
        if (request.getPassword() != null) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        if (request.getRoleId() != null) {
            Role role = roleRepository.findById(request.getRoleId())
                    .orElseThrow(() -> new IdInvalidException("Role with id " + request.getRoleId() + " does not exist"));
            user.setRole(role);
        }

        User savedUser = userRepository.save(user);
        log.info(">>> User updated successfully: userId={}, email={}", savedUser.getId(), savedUser.getEmail());
        return convertToDTO(savedUser);
    }

    @Transactional(readOnly = true)
    public ResultPaginationDTO handleGetAllUsers(Specification<User> spec, Pageable pageable) {
        log.debug(">>> Fetching users with pagination: page={}, size={}", pageable.getPageNumber() + 1,
                pageable.getPageSize());
        Page<User> pageUsers = userRepository.findAll(spec, pageable);
        ResultPaginationDTO rs = new ResultPaginationDTO();
        ResultPaginationDTO.Meta meta = new ResultPaginationDTO.Meta();

        meta.setPage(pageable.getPageNumber() + 1);
        meta.setPageSize(pageable.getPageSize());
        meta.setTotalPages(pageUsers.getTotalPages());
        meta.setTotalItems(pageUsers.getTotalElements());

        rs.setMeta(meta);

        List<ResUserDTO> userDTOs = pageUsers.getContent().stream()
                .map(this::convertToDTO)
                .toList();
        rs.setResult(userDTOs);

        log.debug(">>> Fetched users successfully: page={}, size={}, totalItems={}",
                meta.getPage(), meta.getPageSize(), meta.getTotalItems());

        return rs;
    }

    @Transactional(readOnly = true)
    public List<ResUserDTO> fetchAllNonStudentUsers() {
        log.debug(">>> Fetching all non-student users");
        List<ResUserDTO> users = userRepository.findByRoleIsNotNullAndRoleNameNotIgnoreCase(STUDENT_ROLE_NAME).stream()
                .map(this::convertToDTO)
                .toList();
        log.debug(">>> Fetched non-student users successfully: count={}", users.size());
        return users;
    }

    @Transactional
    public void updateUserRefreshToken(String refreshToken, String email) {
        log.debug(">>> Updating refresh token for user email={}", email);
        User user = userRepository.findByEmail(email).orElse(null);
        if (user != null) {
            user.setRefreshToken(refreshToken);
            userRepository.save(user);
            log.debug(">>> Refresh token updated for userId={}", user.getId());
        }
    }

    @Transactional
    public void handleLogOutUser(String email) {
        log.info(">>> Logging out user by email={}", email);
        User user = userRepository.findByEmail(email).orElse(null);
        if (user != null) {
            user.setRefreshToken(null);
            userRepository.save(user);
            log.info(">>> User logout persisted successfully: userId={}", user.getId());
        }
    }

    @Transactional
    public void deleteUser(UUID id) {
        log.info(">>> Deleting user: userId={}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("User with id " + id + " does not exist"));
        userRepository.deleteById(id);
        log.info(">>> User deleted successfully: userId={}, email={}", user.getId(), user.getEmail());
    }
}
