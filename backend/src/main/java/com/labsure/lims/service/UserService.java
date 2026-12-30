package com.labsure.lims.service;

import com.labsure.lims.dto.CreateUserRequest;
import com.labsure.lims.dto.UpdateUserRequest;
import com.labsure.lims.dto.UserDto;
import com.labsure.lims.entity.Role;
import com.labsure.lims.entity.RoleName;
import com.labsure.lims.entity.User;
import com.labsure.lims.exception.DuplicateResourceException;
import com.labsure.lims.exception.ResourceNotFoundException;
import com.labsure.lims.repository.RoleRepository;
import com.labsure.lims.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUserService currentUserService;
    private final AuditService auditService;

    public UserService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder,
                       CurrentUserService currentUserService,
                       AuditService auditService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.currentUserService = currentUserService;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<UserDto> listAllUsers() {
        return userRepository.findAll().stream().map(DtoMapper::toUserDto).toList();
    }

    @Transactional(readOnly = true)
    public List<UserDto> listActiveTechnicians() {
        return userRepository.findActiveByRole(RoleName.TECHNICIAN).stream().map(DtoMapper::toUserDto).toList();
    }

    @Transactional
    public UserDto createUser(CreateUserRequest req) {
        if (userRepository.existsByUsernameIgnoreCase(req.username().trim())) {
            throw new DuplicateResourceException("Username already exists: " + req.username());
        }
        if (userRepository.existsByEmailIgnoreCase(req.email().trim())) {
            throw new DuplicateResourceException("Email already exists: " + req.email());
        }

        User user = new User();
        user.setUsername(req.username().trim());
        user.setEmail(req.email().trim().toLowerCase());
        user.setFullName(req.fullName().trim());
        user.setDepartment(req.department() != null ? req.department().trim() : null);
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setActive(true);
        user.setRoles(resolveRoles(req.roles()));

        User saved = userRepository.save(user);
        User actor = currentUserService.getCurrentUser();
        auditService.record(actor, "USER_CREATED", "USER", String.valueOf(saved.getId()),
                null, Map.of("username", saved.getUsername(), "email", saved.getEmail(), "roles", req.roles()));
        return DtoMapper.toUserDto(saved);
    }

    @Transactional
    public UserDto updateUser(Long id, UpdateUserRequest req) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
        if (!user.getEmail().equalsIgnoreCase(req.email().trim()) && userRepository.existsByEmailIgnoreCase(req.email().trim())) {
            throw new DuplicateResourceException("Email already in use: " + req.email());
        }

        Map<String, Object> before = Map.of("email", user.getEmail(), "active", user.isActive());
        user.setFullName(req.fullName().trim());
        user.setEmail(req.email().trim().toLowerCase());
        user.setDepartment(req.department() != null ? req.department().trim() : null);
        user.setActive(req.active());
        user.setRoles(resolveRoles(req.roles()));
        if (req.newPassword() != null && req.newPassword().trim().length() >= 8) {
            user.setPasswordHash(passwordEncoder.encode(req.newPassword().trim()));
        }

        User saved = userRepository.save(user);
        User actor = currentUserService.getCurrentUser();
        auditService.record(actor, "USER_UPDATED", "USER", String.valueOf(saved.getId()),
                before, Map.of("email", saved.getEmail(), "active", saved.isActive(), "roles", req.roles()));
        return DtoMapper.toUserDto(saved);
    }

    private Set<Role> resolveRoles(Set<RoleName> roleNames) {
        Set<Role> roles = new HashSet<>();
        for (RoleName rn : roleNames) {
            Role role = roleRepository.findByName(rn)
                    .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + rn));
            roles.add(role);
        }
        return roles;
    }
}
