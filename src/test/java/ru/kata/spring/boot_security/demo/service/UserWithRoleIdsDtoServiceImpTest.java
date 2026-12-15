package ru.kata.spring.boot_security.demo.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import ru.kata.spring.boot_security.demo.dto.UserWithRoleIdsDto;
import ru.kata.spring.boot_security.demo.model.User;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

/**
 * Проверяем:
 * 1) из DTO создаётся новый User с теми же полями (не тот же объект);
 * 2) список id ролей передаётся в UserService без изменений;
 * 3) для update передаётся нужный userId;
 * 4) исключения UserService не проглатываются.
 */
@ExtendWith(MockitoExtension.class)
public class UserWithRoleIdsDtoServiceImpTest {

    @Mock
    private UserService userService;

    @Mock
    private UserWithRoleIdsDto dto;

    @InjectMocks
    private UserWithRoleIdsDtoServiceImp service;

    private User dtoUser;
    private List<Long> roleIds;

    @BeforeEach
    void setUp() {
        dtoUser = new User("Тест", "Тестов", 30, "test@mail.ru", "password");
        roleIds = List.of(1L, 2L);
    }

    private void assertSameFields(User expected, User actual) {
        assertEquals(expected.getName(), actual.getName());
        assertEquals(expected.getLastName(), actual.getLastName());
        assertEquals(expected.getAge(), actual.getAge());
        assertEquals(expected.getEmail(), actual.getEmail());
        assertEquals(expected.getPassword(), actual.getPassword());
    }

    @DisplayName("create: passes a copy of the dto user and the same roleIds to userService.add")
    @Test
    void create_delegatesWithCopiedUser() {
        when(dto.getUser()).thenReturn(dtoUser);
        when(dto.getRoleIds()).thenReturn(roleIds);

        service.create(dto);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        ArgumentCaptor<List<Long>> idsCaptor = ArgumentCaptor.forClass(List.class);
        verify(userService, times(1)).add(userCaptor.capture(), idsCaptor.capture());

        assertNotSame(dtoUser, userCaptor.getValue());
        assertSameFields(dtoUser, userCaptor.getValue());
        assertSame(roleIds, idsCaptor.getValue());
        verifyNoMoreInteractions(userService);
    }

    @DisplayName("create: null roleIds are passed through as is")
    @Test
    void create_nullRoleIds() {
        when(dto.getUser()).thenReturn(dtoUser);
        when(dto.getRoleIds()).thenReturn(null);

        service.create(dto);

        verify(userService, times(1)).add(any(User.class), isNull());
    }

    @DisplayName("create: propagates exception from userService.add")
    @Test
    void create_propagatesServiceException() {
        when(dto.getUser()).thenReturn(dtoUser);
        when(dto.getRoleIds()).thenReturn(roleIds);
        doThrow(new DataIntegrityViolationException("Duplicate entry"))
                .when(userService).add(any(User.class), any());

        assertThrows(DataIntegrityViolationException.class, () -> service.create(dto));
    }

    @DisplayName("create: dto without user -> NullPointerException, userService not called")
    @Test
    void create_nullUser_throws() {
        when(dto.getUser()).thenReturn(null);

        assertThrows(NullPointerException.class, () -> service.create(dto));
        verifyNoMoreInteractions(userService);
    }

    @DisplayName("update: passes a copy of the dto user, roleIds and userId to userService.update")
    @Test
    void update_delegatesWithCopiedUserAndId() {
        when(dto.getUser()).thenReturn(dtoUser);
        when(dto.getRoleIds()).thenReturn(roleIds);

        service.update(dto, 5L);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        ArgumentCaptor<List<Long>> idsCaptor = ArgumentCaptor.forClass(List.class);
        verify(userService, times(1)).update(userCaptor.capture(), idsCaptor.capture(), org.mockito.ArgumentMatchers.eq(5L));

        assertNotSame(dtoUser, userCaptor.getValue());
        assertSameFields(dtoUser, userCaptor.getValue());
        assertSame(roleIds, idsCaptor.getValue());
        verifyNoMoreInteractions(userService);
    }

    @DisplayName("update: null roleIds are passed through as is")
    @Test
    void update_nullRoleIds() {
        when(dto.getUser()).thenReturn(dtoUser);
        when(dto.getRoleIds()).thenReturn(null);

        service.update(dto, 5L);

        verify(userService, times(1)).update(any(User.class), isNull(), org.mockito.ArgumentMatchers.eq(5L));
    }

    @DisplayName("update: propagates exception from userService.update")
    @Test
    void update_propagatesServiceException() {
        when(dto.getUser()).thenReturn(dtoUser);
        when(dto.getRoleIds()).thenReturn(roleIds);
        doThrow(new DataIntegrityViolationException("Duplicate entry"))
                .when(userService).update(any(User.class), any(), anyLong());

        assertThrows(DataIntegrityViolationException.class, () -> service.update(dto, 5L));
    }

    @DisplayName("update: dto without user -> NullPointerException, userService not called")
    @Test
    void update_nullUser_throws() {
        when(dto.getUser()).thenReturn(null);

        assertThrows(NullPointerException.class, () -> service.update(dto, 5L));
        verifyNoMoreInteractions(userService);
    }
}
