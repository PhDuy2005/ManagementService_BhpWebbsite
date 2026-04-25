package com.DoAn1.ManagementService.service;

import java.util.List;
import java.util.UUID;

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
        return userRepository.findByEmail(email).orElse(null);
    }

    @Transactional(readOnly = true)
    public User handleFindByUsername(String username) {
        return userRepository.findByEmail(username).orElse(null);
    }

    @Transactional(readOnly = true)
    public User handleFindByEmailAndRefreshToken(String email, String refreshToken) {
        return userRepository.findByEmailAndRefreshToken(email, refreshToken).orElse(null);
    }

    @Transactional(readOnly = true)
    public ResUserDTO handleFetchUserById(UUID id) {
        User user = userRepository.findById(id).orElse(null);
        return convertToDTO(user);
    }

    public User getUserById(UUID id) {
        return userRepository.findById(id).orElse(null);
    }

    @Transactional
    public ResUserDTO createUser(ReqCreateUserDTO request) {
        if (userRepository.existsByEmail(request.getEmail())) {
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

        return convertToDTO(userRepository.save(user));
    }

    @Transactional
    public ResUserDTO updateUser(ReqUpdateUserDTO request) {
        User user = userRepository.findById(request.getId())
                .orElseThrow(() -> new IdInvalidException("User with id " + request.getId() + " does not exist"));

        if (request.getEmail() != null
                && !request.getEmail().equals(user.getEmail())
                && userRepository.existsByEmail(request.getEmail())) {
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

        return convertToDTO(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public ResultPaginationDTO handleGetAllUsers(Specification<User> spec, Pageable pageable) {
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

        return rs;
    }

    @Transactional
    public void updateUserRefreshToken(String refreshToken, String email) {
        User user = userRepository.findByEmail(email).orElse(null);
        if (user != null) {
            user.setRefreshToken(refreshToken);
            userRepository.save(user);
        }
    }

    @Transactional
    public void handleLogOutUser(String email) {
        User user = userRepository.findByEmail(email).orElse(null);
        if (user != null) {
            user.setRefreshToken(null);
            userRepository.save(user);
        }
    }

    @Transactional
    public void deleteUser(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("User with id " + id + " does not exist"));
        userRepository.deleteById(id);
    }
}
