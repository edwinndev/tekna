package com.tekna.api.service.impl;

import com.tekna.api.common.exception.BadRequestException;
import com.tekna.api.common.exception.NotFoundException;
import com.tekna.api.common.pagination.PageOutput;
import com.tekna.api.common.pagination.SearchInput;
import com.tekna.api.dto.CreateUserInput;
import com.tekna.api.dto.UpdateUserInput;
import com.tekna.api.dto.UserFilterInput;
import com.tekna.api.dto.UserOutput;
import com.tekna.api.entity.Role;
import com.tekna.api.entity.User;
import com.tekna.api.mapper.UserMapper;
import com.tekna.api.repository.RoleRepository;
import com.tekna.api.repository.UserRepository;
import com.tekna.api.security.PasswordGenerator;
import com.tekna.api.security.UserContext;
import com.tekna.api.service.EmailService;
import com.tekna.api.service.UserService;
import com.tekna.api.specification.UserSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final PasswordGenerator passwordGenerator;
    private final EmailService emailService;

    @Override
    @Transactional
    public UserOutput create(CreateUserInput input) {
        String username = input.getUsername().trim().toLowerCase();
        log.info("Creating user with username: {}", username);

        if (userRepository.existsByUsername(username)) {
            throw new BadRequestException("Username '" + username + "' is already taken");
        }

        Role role = roleRepository.findById(input.getRoleId())
                .orElseThrow(() -> new NotFoundException("Role not found with id: " + input.getRoleId()));

        String generatedPassword = passwordGenerator.generate();

        User user = userMapper.toEntity(input);
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(generatedPassword));
        user.setRole(role);
        user.setIsActive(input.getIsActive() != null ? input.getIsActive() : true);
        user.setCreatedBy(UserContext.getUserId());

        User savedUser = userRepository.save(user);

        String fullName = buildFullName(savedUser.getFirstName(), savedUser.getLastName());
        emailService.sendUserCredentialsEmail(
                savedUser.getUsername(),
                fullName,
                role.getName(),
                generatedPassword
        );

        return userMapper.toOutput(savedUser);
    }

    @Override
    @Transactional
    public UserOutput update(UpdateUserInput input) {
        String username = input.getUsername().trim().toLowerCase();
        log.info("Updating user with id: {}", input.getId());

        User user = userRepository.findById(input.getId())
                .orElseThrow(() -> new NotFoundException("User not found with id: " + input.getId()));

        if (userRepository.existsByUsernameIgnoreCaseAndIdNot(username, input.getId())) {
            throw new BadRequestException("Another user with username '" + username + "' already exists");
        }

        Role role = roleRepository.findById(input.getRoleId())
                .orElseThrow(() -> new NotFoundException("Role not found with id: " + input.getRoleId()));

        userMapper.updateEntityFromInput(input, user);
        user.setUsername(username);
        user.setRole(role);
        if (input.getPassword() != null && !input.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(input.getPassword()));
        }
        user.setUpdatedBy(UserContext.getUserId());

        User updatedUser = userRepository.save(user);
        return userMapper.toOutput(updatedUser);
    }

    @Override
    public UserOutput getById(UUID id) {
        return userRepository.findById(id)
                .map(userMapper::toOutput)
                .orElseThrow(() -> new NotFoundException("User not found with id: " + id));
    }

    @Override
    public PageOutput<UserOutput> search(SearchInput<UserFilterInput> input) {
        Sort sort = Sort.by(Sort.Direction.fromString(input.getSortDirection()), input.getSortBy());
        Pageable pageable = PageRequest.of(input.getPageNumber(), input.getPageSize(), sort);
        Specification<User> spec = UserSpecification.withFilter(input.getFilter());

        Page<User> page = userRepository.findAll(spec, pageable);
        return new PageOutput<>(
                userMapper.toOutputList(page.getContent()),
                page.getNumberOfElements(),
                page.getTotalElements(),
                page.getSize(),
                page.getNumber()
        );
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        log.info("Soft deleting user with id: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found with id: " + id));

        user.setDeletedAt(Instant.now());
        user.setDeletedBy(UserContext.getUserId());
        userRepository.save(user);
    }

    private String buildFullName(String firstName, String lastName) {
        StringBuilder builder = new StringBuilder();
        if (firstName != null && !firstName.isBlank()) {
            builder.append(firstName.trim());
        }
        if (lastName != null && !lastName.isBlank()) {
            if (!builder.isEmpty()) {
                builder.append(" ");
            }
            builder.append(lastName.trim());
        }
        return builder.toString();
    }
}
