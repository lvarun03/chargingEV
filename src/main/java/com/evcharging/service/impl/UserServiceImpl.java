package com.evcharging.service.impl;

import com.evcharging.dto.UserRegistrationDto;
import com.evcharging.entity.Role;
import com.evcharging.entity.User;
import com.evcharging.exception.DuplicateResourceException;
import com.evcharging.exception.InvalidOperationException;
import com.evcharging.exception.ResourceNotFoundException;
import com.evcharging.repository.UserRepository;
import com.evcharging.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public User registerCustomer(UserRegistrationDto dto) {
        String normalizedEmail = dto.getEmail().trim().toLowerCase();

        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new InvalidOperationException("Passwords do not match.");
        }
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("An account with email '" + normalizedEmail + "' is already registered.");
        }

        User user = new User(
                dto.getFullName().trim(),
                normalizedEmail,
                dto.getPhone().trim(),
                passwordEncoder.encode(dto.getPassword()),
                Role.CUSTOMER
        );
        return userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public User findByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    @Override
    @Transactional(readOnly = true)
    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findAllCustomers() {
        return userRepository.findByRoleOrderByCreatedAtDesc(Role.CUSTOMER);
    }

    @Override
    @Transactional(readOnly = true)
    public long countCustomers() {
        return userRepository.countByRole(Role.CUSTOMER);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean emailExists(String email) {
        return email != null && userRepository.existsByEmailIgnoreCase(email.trim());
    }
}
