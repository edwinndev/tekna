package com.tekna.api.security;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Generates cryptographically strong random passwords for newly created user accounts.
 */
@Component
public class PasswordGenerator {

    private static final String UPPERCASE = "ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final String LOWERCASE = "abcdefghijkmnopqrstuvwxyz";
    private static final String DIGITS = "23456789";
    private static final String SYMBOLS = "@#$%*!?";
    private static final String ALL_CHARACTERS = UPPERCASE + LOWERCASE + DIGITS + SYMBOLS;
    private static final int DEFAULT_LENGTH = 12;

    private final SecureRandom secureRandom = new SecureRandom();

    /**
     * Generates a 12-character random password containing uppercase, lowercase, digits, and symbols.
     */
    public String generate() {
        List<Character> characters = new ArrayList<>(DEFAULT_LENGTH);

        characters.add(randomChar(UPPERCASE));
        characters.add(randomChar(UPPERCASE));
        characters.add(randomChar(LOWERCASE));
        characters.add(randomChar(LOWERCASE));
        characters.add(randomChar(DIGITS));
        characters.add(randomChar(DIGITS));
        characters.add(randomChar(SYMBOLS));
        characters.add(randomChar(SYMBOLS));

        while (characters.size() < DEFAULT_LENGTH) {
            characters.add(randomChar(ALL_CHARACTERS));
        }

        Collections.shuffle(characters, secureRandom);

        StringBuilder builder = new StringBuilder(DEFAULT_LENGTH);
        for (Character character : characters) {
            builder.append(character);
        }
        return builder.toString();
    }

    private char randomChar(String alphabet) {
        return alphabet.charAt(secureRandom.nextInt(alphabet.length()));
    }
}
