package ru.kata.spring.boot_security.demo.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import ru.kata.spring.boot_security.demo.dao.UserDao;
import ru.kata.spring.boot_security.demo.model.Role;
import ru.kata.spring.boot_security.demo.model.User;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Проверяем:
 * 1) делегирование в DAO с нужными аргументами;
 * 2) загрузку ролей по id и установку их пользователю (null/пустой список -> пустой набор);
 * 3) возврат ровно того, что отдал DAO;
 * 4) исключения DAO не проглатываются.
 */
@ExtendWith(MockitoExtension.class)
public class UserServiceImpTest {

    @Mock
    private UserDao userDao;

    @Mock
    private RoleService roleService;

    @InjectMocks
    private UserServiceImp userService;

    private String email;
    private User userToAdd;
    private User userToUpdate;
    private User userToUpdateWithRoles;
    private Set<Role> roleSet;

    @BeforeEach
    void setUp() {
        String name = "Тест Тестов";
        String password = "$2a$04$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy";
        email = "test@mail.ru";
        userToAdd = new User(name, email, password);
        userToUpdate = new User(1L, name, email, password);
        Role roleAdmin = new Role(1L, "ROLE_ADMIN");
        Role roleUser = new Role(2L, "ROLE_USER");
        roleSet = Set.of(roleUser, roleAdmin);
        userToUpdateWithRoles = userToUpdate;
        userToUpdateWithRoles.setRoles(roleSet);
    }

    @DisplayName("User add: no roles list -> user with no roles added, roleService not used")
    @Test
    void addUser_noRolesList() {
        userService.add(userToAdd);
        verify(userDao, times(1)).add(userToAdd);
        verifyNoInteractions(roleService);
    }

    @DisplayName("User add: propagates DataIntegrityViolationException from DAO on duplicate entries")
    @Test
    void addUser_propagatesDaoException() {
        doThrow(new DataIntegrityViolationException("Duplicate entry")).when(userDao).add(userToAdd);
        assertThrows(DataIntegrityViolationException.class, () -> userService.add(userToAdd));
    }

    @DisplayName("User add: non-positive role id -> IllegalArgumentException, roleService and DAO not used")
    @ParameterizedTest
    @ValueSource(longs = {0L, -1L, -888L})
    void addUser_nonPositiveRoleId_throws(long badId) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> userService.add(userToAdd, new ArrayList<>(List.of(badId))));

        assertTrue(ex.getMessage().contains(String.valueOf(badId)));
        verifyNoInteractions(roleService, userDao);
    }

    @DisplayName("User update: no roles list -> roles untouched, roleService not used")
    @Test
    void updateUser_noRolesList() {
        userToUpdate.setRoles(new HashSet<>(roleSet));
        userService.update(userToUpdate);
        assertEquals(roleSet, userToUpdate.getRoles());
        verify(userDao, times(1)).update(userToUpdate);
        verifyNoInteractions(roleService);
    }

    @DisplayName("User update: propagates DataIntegrityViolationException from DAO on duplicate entries")
    @Test
    void updateUser_propagatesDaoException() {
        doThrow(new DataIntegrityViolationException("Duplicate entry")).when(userDao).update(userToUpdate);
        assertThrows(DataIntegrityViolationException.class, () -> userService.update(userToUpdate));
    }

    @DisplayName("User update(user, roleIds, userId): sets userId and roles, then updates via DAO")
    @Test
    void updateUser_withRolesAndUserId_setsIdAndRoles() {
        User user = new User("Тест Тестов", email, "password");
        List<Long> roleIds = List.of(1L, 2L);
        when(roleService.findSetByIds(roleIds)).thenReturn(roleSet);

        userService.update(user, roleIds, 5L);

        assertEquals(5L, user.getUserId());
        assertEquals(roleSet, user.getRoles());
        verify(roleService, times(1)).findSetByIds(roleIds);
        verify(userDao, times(1)).update(user);
    }

    @DisplayName("User update(user, roleIds, userId): overrides id already set on the user")
    @Test
    void updateUser_withRolesAndUserId_overridesExistingId() {
        User user = new User(1L, "Тест Тестов", email, "password");
        List<Long> roleIds = List.of(2L);
        when(roleService.findSetByIds(roleIds)).thenReturn(roleSet);

        userService.update(user, roleIds, 42L);

        assertEquals(42L, user.getUserId());
        verify(userDao, times(1)).update(user);
    }

    @DisplayName("User update(user, roleIds, userId): empty list -> user left without roles")
    @Test
    void updateUser_withRolesAndUserId_emptyRoleIds() {
        User user = new User("Тест Тестов", email, "password");
        user.setRoles(new HashSet<>(roleSet));
        List<Long> roleIds = Collections.emptyList();
        when(roleService.findSetByIds(roleIds)).thenReturn(Collections.emptySet());

        userService.update(user, roleIds, 5L);

        assertTrue(user.getRoles().isEmpty());
        assertEquals(5L, user.getUserId());
        verify(userDao, times(1)).update(user);
    }

    @DisplayName("User update(user, roleIds, userId): null list -> user left without roles")
    @Test
    void updateUser_withRolesAndUserId_nullRoleIds() {
        User user = new User("Тест Тестов", email, "password");
        user.setRoles(new HashSet<>(roleSet));
        when(roleService.findSetByIds(null)).thenReturn(Collections.emptySet());

        userService.update(user, null, 5L);

        assertTrue(user.getRoles().isEmpty());
        verify(userDao, times(1)).update(user);
    }

    @DisplayName("User update(user, roleIds, userId): roles are loaded before DAO update")
    @Test
    void updateUser_withRolesAndUserId_callOrder() {
        User user = new User("Тест Тестов", email, "password");
        List<Long> roleIds = List.of(1L);
        when(roleService.findSetByIds(roleIds)).thenReturn(roleSet);

        userService.update(user, roleIds, 5L);

        InOrder order = inOrder(roleService, userDao);
        order.verify(roleService).findSetByIds(roleIds);
        order.verify(userDao).update(user);
    }

    @DisplayName("User update(user, roleIds, userId): propagates DataIntegrityViolationException from DAO")
    @Test
    void updateUser_withRolesAndUserId_propagatesDaoException() {
        User user = new User("Тест Тестов", email, "password");
        List<Long> roleIds = List.of(1L);
        when(roleService.findSetByIds(roleIds)).thenReturn(roleSet);
        doThrow(new DataIntegrityViolationException("Duplicate entry")).when(userDao).update(user);

        assertThrows(DataIntegrityViolationException.class, () -> userService.update(user, roleIds, 5L));
    }

    @DisplayName("User update(user, roleIds, userId): roleService exception propagates, DAO not called")
    @Test
    void updateUser_withRolesAndUserId_propagatesRoleServiceException() {
        User user = new User("Тест Тестов", email, "password");
        List<Long> roleIds = List.of(1L);
        when(roleService.findSetByIds(roleIds)).thenThrow(new IllegalStateException("Roles not found"));

        assertThrows(IllegalStateException.class, () -> userService.update(user, roleIds, 5L));
        verify(userDao, never()).update(user);
    }

    @DisplayName("User delete: delegates to DAO with the same id")
    @Test
    void deleteUser_delegatesToDao() {
        userService.delete(1L);
        verify(userDao, times(1)).delete(1L);
    }

    @DisplayName("User findById: found, returns User from DAO")
    @Test
    void findById_userFound() {
        when(userDao.findById(1L)).thenReturn(userToUpdate);
        User actual = userService.findById(1L);
        assertSame(userToUpdate, actual);
        verify(userDao, times(1)).findById(1L);
    }

    @DisplayName("User findById: not found, returns null")
    @Test
    void findById_userNotFound() {
        when(userDao.findById(999L)).thenReturn(null);
        User actual = userService.findById(999L);
        assertNull(actual);
        verify(userDao, times(1)).findById(999L);
    }

    @DisplayName("User findByEmail: found, returns User from DAO")
    @Test
    void findByEmail_userFound() {
        when(userDao.findByEmail(email)).thenReturn(userToUpdate);
        User actual = userService.findByEmail(email);
        assertSame(userToUpdate, actual);
        verify(userDao, times(1)).findByEmail(email);
    }

    @DisplayName("User findByEmail: not found, returns null")
    @Test
    void findByEmail_userNotFound() {
        String emailNotExists = "not_existed@mail.ru";
        when(userDao.findByEmail(emailNotExists)).thenReturn(null);
        User actual = userService.findByEmail(emailNotExists);
        assertNull(actual);
        verify(userDao, times(1)).findByEmail(emailNotExists);
    }

    @DisplayName("User findByEmailWithRoles: found, returns User with roles from DAO")
    @Test
    void findByEmailWithRoles_userFound() {
        when(userDao.findByEmailWithRoles(email)).thenReturn(userToUpdateWithRoles);
        User actual = userService.findByEmailWithRoles(email);
        assertSame(userToUpdateWithRoles, actual);
        verify(userDao, times(1)).findByEmailWithRoles(email);
    }

    @DisplayName("User findByEmailWithRoles: not found, returns null")
    @Test
    void findByEmailWithRoles_userNotFound() {
        String emailNotExists = "not_existed@mail.ru";
        when(userDao.findByEmailWithRoles(emailNotExists)).thenReturn(null);
        User actual = userService.findByEmailWithRoles(emailNotExists);
        assertNull(actual);
        verify(userDao, times(1)).findByEmailWithRoles(emailNotExists);
    }

    @DisplayName("User findAllWithRoles: returns the list from DAO")
    @Test
    void findAllWithRoles_usersFound() {
        List<User> users = List.of(userToUpdate, new User(2L, "Тест 2", "+79887776655", "test2@mail.ru"));
        when(userDao.findAllWithRoles()).thenReturn(users);
        List<User> actual = userService.findAllWithRoles();
        assertSame(users, actual);
        verify(userDao, times(1)).findAllWithRoles();
    }

    @DisplayName("User findAllWithRoles: returns empty list when DAO has none")
    @Test
    void findAllWithRoles_usersNotFound() {
        when(userDao.findAllWithRoles()).thenReturn(Collections.emptyList());
        List<User> actual = userService.findAllWithRoles();
        assertTrue(actual.isEmpty());
        verify(userDao, times(1)).findAllWithRoles();
    }
}