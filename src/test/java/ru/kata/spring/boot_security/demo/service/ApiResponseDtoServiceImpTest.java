package ru.kata.spring.boot_security.demo.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.kata.spring.boot_security.demo.dto.ApiResponseDto;
import ru.kata.spring.boot_security.demo.dto.UserWithRoleIdsDto;
import ru.kata.spring.boot_security.demo.model.User;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

/**
 * Проверяем статус и текст сообщений, которые формирует сервис.
 */
@ExtendWith(MockitoExtension.class)
public class ApiResponseDtoServiceImpTest {

    @Mock
    private UserWithRoleIdsDto dto;

    private ApiResponseDtoServiceImp service;

    @BeforeEach
    void setUp() {
        service = new ApiResponseDtoServiceImp();
    }

    @DisplayName("userCreated: status ok, message contains name, email and 'created'")
    @Test
    void userCreated_formatsMessage() {
        when(dto.getUser()).thenReturn(new User("Тест", "Тестов", 30, "test@mail.ru", "password"));

        ApiResponseDto actual = service.userCreated(dto);

        assertEquals("ok", actual.getStatus());
        assertEquals("User Тест (test@mail.ru) created", actual.getMessage());
    }

    @DisplayName("userUpdated: status ok, message contains name, email and 'updated'")
    @Test
    void userUpdated_formatsMessage() {
        when(dto.getUser()).thenReturn(new User("Тест", "Тестов", 30, "test@mail.ru", "password"));

        ApiResponseDto actual = service.userUpdated(dto);

        assertEquals("ok", actual.getStatus());
        assertEquals("User Тест (test@mail.ru) updated", actual.getMessage());
    }

    @DisplayName("userCreated: dto without user -> NullPointerException")
    @Test
    void userCreated_nullUser_throws() {
        when(dto.getUser()).thenReturn(null);

        assertThrows(NullPointerException.class, () -> service.userCreated(dto));
    }

    @DisplayName("userUpdated: dto without user -> NullPointerException")
    @Test
    void userUpdated_nullUser_throws() {
        when(dto.getUser()).thenReturn(null);

        assertThrows(NullPointerException.class, () -> service.userUpdated(dto));
    }

    @DisplayName("userDeleted: status ok, message contains the id")
    @ParameterizedTest
    @CsvSource({
            "1,   User 1 deleted",
            "999, User 999 deleted",
            "0,   User 0 deleted",
            "-5,  User -5 deleted"
    })
    void userDeleted_formatsMessage(long id, String expectedMessage) {
        ApiResponseDto actual = service.userDeleted(id);

        assertEquals("ok", actual.getStatus());
        assertEquals(expectedMessage, actual.getMessage());
    }
}
