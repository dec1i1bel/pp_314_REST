package ru.kata.spring.boot_security.demo.model;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class RoleValidationTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUpAll() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void tearDownAll() {
        if (validatorFactory != null) {
            validatorFactory.close();
        }
    }

    @DisplayName("Role: valid names pass validation (incl. boundary of 30 chars)")
    @ParameterizedTest
    @ValueSource(strings = {"ROLE_USER", "ADMIN", "ROLE_30_SYMBOLS_30_SYMBOLS_MAX"})
    void validateRole_validName(String name) {
        Set<ConstraintViolation<Role>> violations = validator.validate(new Role(name));

        String errorDetails = violations.stream()
                .map(v -> String.format("%s (%s): %s", v.getPropertyPath(), v.getInvalidValue(), v.getMessage()))
                .collect(Collectors.joining("\n"));

        assertTrue(violations.isEmpty(), "Validation errors: " + errorDetails);
    }

    @DisplayName("Role: null, empty, blank or too long name gives violation")
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "ROLE_30_SYMBOLS_30_SYMBOLS_MAXX", "", "\n"})
    void validateRole_invalidName(String invalidName) {
        Set<ConstraintViolation<Role>> violations = validator.validate(new Role(invalidName));

        assertTrue(
                violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("name")),
                "Expected violation on name: " + invalidName
        );
    }
}
