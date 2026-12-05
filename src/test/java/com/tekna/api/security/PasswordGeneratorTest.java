package com.tekna.api.security;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PasswordGeneratorTest {

    private final PasswordGenerator passwordGenerator = new PasswordGenerator();

    @Test
    void generate_ShouldReturnStrongTwelveCharacterPassword() {
        String password = passwordGenerator.generate();

        assertThat(password).hasSize(12);
        assertThat(password).matches(".*[A-Z].*");
        assertThat(password).matches(".*[a-z].*");
        assertThat(password).matches(".*[0-9].*");
        assertThat(password).matches(".*[@#$%*!?].*");
    }

    @Test
    void generate_ShouldProduceDistinctPasswordsAcrossCalls() {
        String first = passwordGenerator.generate();
        String second = passwordGenerator.generate();

        assertThat(first).isNotEqualTo(second);
    }
}
