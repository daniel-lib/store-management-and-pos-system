package com.example.pos.service;

import com.example.pos.dto.RoleDTO;
import com.example.pos.dto.UserCreationRequest;
import com.example.pos.dto.UserDTO;
import com.example.pos.entity.Role;
import com.example.pos.entity.User;
import com.example.pos.repository.RoleRepository;
import com.example.pos.repository.UserRepository;
import com.example.pos.util.SecurityContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Transactional
    public UserDTO createUser(UserCreationRequest request) {
        log.info("Creating user: {}", request.getUsername());
        
        // Authorization check
        if (!SecurityContext.hasPrivilege("MANAGE_USERS")) {
            throw new RuntimeException("You do not have permission to manage users");
        }
        
        return createUserInternal(request);
    }
    
    @Transactional
    public UserDTO createUserWithoutAuth(UserCreationRequest request) {
        log.info("Creating user without auth check: {}", request.getUsername());
        return createUserInternal(request);
    }
    
    private UserDTO createUserInternal(UserCreationRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        
        Role role = roleRepository.findById(request.getRoleId())
            .orElseThrow(() -> new RuntimeException("Role not found"));
        
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(role);
        user.setActive(true);
        user.setAuthEnabled(true);
        
        User saved = userRepository.save(user);
        log.info("User created with ID: {}", saved.getId());
        
        return toDTO(saved);
    }
    
    @Transactional(readOnly = true)
    public User getUserEntityById(Long userId) {
        return userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
    }
    
    @Transactional(readOnly = true)
    public List<RoleDTO> getAllRoles() {
        return roleRepository.findAll().stream()
            .map(this::roleToDTO)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public UserDTO authenticate(String username, String password) {
        log.info("Authenticating user: {}", username);
        
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("Invalid username or password"));
        
        if (!user.isActive()) {
            throw new RuntimeException("User account is disabled");
        }
        
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new RuntimeException("Invalid username or password");
        }
        
        log.info("User authenticated successfully: {}", username);
        return toDTO(user);
    }

    @Transactional(readOnly = true)
    public UserDTO getUserById(Long userId) {
        log.debug("Fetching user by ID: {}", userId);
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        return toDTO(user);
    }

    @Transactional(readOnly = true)
    public boolean hasPrivilege(Long userId, String privilegeName) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        return user.getRole().getPrivileges().stream()
            .anyMatch(p -> p.getPrivilegeName().equals(privilegeName));
    }

    @Transactional(readOnly = true)
    public List<UserDTO> getAllUsers() {
        log.debug("Fetching all users");
        
        // Authorization check - skip if no user is logged in (during initial setup)
        if (SecurityContext.getCurrentUser() != null && !SecurityContext.hasPrivilege("MANAGE_USERS")) {
            throw new RuntimeException("You do not have permission to view users");
        }
        
        return userRepository.findAll().stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    @Transactional
    public UserDTO updateUserRole(Long userId, Long roleId) {
        log.info("Updating role for user ID: {}", userId);
        
        // Authorization check
        if (!SecurityContext.hasPrivilege("MANAGE_USERS")) {
            throw new RuntimeException("You do not have permission to manage users");
        }
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        Role role = roleRepository.findById(roleId)
            .orElseThrow(() -> new RuntimeException("Role not found"));
        
        user.setRole(role);
        User updated = userRepository.save(user);
        
        log.info("User role updated successfully");
        return toDTO(updated);
    }

    @Transactional
    public void setAuthEnabled(boolean enabled) {
        log.info("Setting auth enabled to: {}", enabled);
        List<User> users = userRepository.findAll();
        users.forEach(user -> user.setAuthEnabled(enabled));
        userRepository.saveAll(users);
    }

    private UserDTO toDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setRoleId(user.getRole().getId());
        dto.setRoleName(user.getRole().getRoleName());
        dto.setActive(user.isActive());
        return dto;
    }
    
    private RoleDTO roleToDTO(Role role) {
        RoleDTO dto = new RoleDTO();
        dto.setId(role.getId());
        dto.setRoleName(role.getRoleName());
        return dto;
    }
}
