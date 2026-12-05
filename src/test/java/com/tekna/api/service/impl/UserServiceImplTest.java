package com.tekna.api.service.impl;

import com.tekna.api.common.exception.BadRequestException;
import com.tekna.api.dto.CreateUserInput;
import com.tekna.api.dto.UserOutput;
import com.tekna.api.entity.Role;
import com.tekna.api.entity.User;
import com.tekna.api.mapper.UserMapper;
import com.tekna.api.repository.RoleRepository;
import com.tekna.api.repository.UserRepository;
import com.tekna.api.security.PasswordGenerator;
import com.tekna.api.service.EmailService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private PasswordGenerator passwordGenerator;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void create_ShouldGenerateRandomPasswordEncodeAndSendCredentialsEmail() {
        UUID roleId = UUID.randomUUID();
        Role role = new Role();
        role.setId(roleId);
        role.setName("OPERATOR");

        CreateUserInput input = new CreateUserInput();
        input.setRoleId(roleId);
        input.setUsername("Operador.Nuevo@Tekna.com");
        input.setFirstName("Carlos");
        input.setLastName("Mendoza");
        input.setIsActive(true);

        User mappedUser = new User();
        mappedUser.setFirstName("Carlos");
        mappedUser.setLastName("Mendoza");

        UserOutput expectedOutput = new UserOutput();
        expectedOutput.setUsername("operador.nuevo@tekna.com");
        expectedOutput.setRoleName("OPERATOR");

        when(userRepository.existsByUsername("operador.nuevo@tekna.com")).thenReturn(false);
        when(roleRepository.findById(roleId)).thenReturn(Optional.of(role));
        when(passwordGenerator.generate()).thenReturn("Ab3@Cd4#Ef5!");
        when(userMapper.toEntity(input)).thenReturn(mappedUser);
        when(passwordEncoder.encode("Ab3@Cd4#Ef5!")).thenReturn("encoded-hash");
        when(userRepository.save(mappedUser)).thenReturn(mappedUser);
        when(userMapper.toOutput(mappedUser)).thenReturn(expectedOutput);

        UserOutput result = userService.create(input);

        assertThat(result.getUsername()).isEqualTo("operador.nuevo@tekna.com");
        assertThat(mappedUser.getPassword()).isEqualTo("encoded-hash");
        verify(passwordGenerator).generate();
        verify(passwordEncoder).encode("Ab3@Cd4#Ef5!");
        verify(emailService).sendUserCredentialsEmail(
                "operador.nuevo@tekna.com",
                "Carlos Mendoza",
                "OPERATOR",
                "Ab3@Cd4#Ef5!"
        );
    }

    @Test
    void create_ShouldRejectDuplicateUsernameWithoutSendingEmail() {
        CreateUserInput input = new CreateUserInput();
        input.setRoleId(UUID.randomUUID());
        input.setUsername("admin@tekna.com");

        when(userRepository.existsByUsername("admin@tekna.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.create(input))
                .isInstanceOf(BadRequestException.class);

        verify(passwordGenerator, never()).generate();
        verify(emailService, never()).sendUserCredentialsEmail(any(), any(), any(), any());
    }
}
