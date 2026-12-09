package ru.kata.spring.boot_security.demo.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.kata.spring.boot_security.demo.dao.RoleDao;
import ru.kata.spring.boot_security.demo.model.Role;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Сервис только делегирует вызовы в DAO, поэтому проверяем:
 * 1) DAO вызван с нужными аргументами;
 * 2) сервис вернул ровно то, что отдал DAO.
 * Валидация и ограничения БД проверяются в других тестах.
 */
@ExtendWith(MockitoExtension.class)
public class RoleServiceImpTest {

    @Mock
    private RoleDao roleDao;

    @InjectMocks
    private RoleServiceImp roleService;

    private Role role;

    @BeforeEach
    void setUp() {
        role = new Role(1L, "ROLE_USER");
    }

    @DisplayName("Role add: delegates to DAO")
    @Test
    void addRole_delegatesToDao() {
        roleService.add(role);
        verify(roleDao, times(1)).add(role);
    }

    @DisplayName("Role update: delegates to DAO")
    @Test
    void updateRole_delegatesToDao() {
        roleService.update(role);
        verify(roleDao, times(1)).update(role);
    }

    @DisplayName("Role delete: delegates to DAO with the same id")
    @Test
    void deleteRole_delegatesToDao() {
        roleService.delete(1L);
        verify(roleDao, times(1)).delete(1L);
    }

    @DisplayName("Role findById: found, returns Role from DAO")
    @Test
    void findById_roleFound() {
        when(roleDao.findById(1L)).thenReturn(role);

        Role actual = roleService.findById(1L);

        assertSame(role, actual);
        verify(roleDao, times(1)).findById(1L);
    }

    @DisplayName("Role findById: not found, returns null")
    @Test
    void findById_roleNotFound() {
        when(roleDao.findById(999L)).thenReturn(null);

        Role actual = roleService.findById(999L);

        assertNull(actual);
        verify(roleDao, times(1)).findById(999L);
    }

    @DisplayName("Role findByName: found, returns Role from DAO")
    @Test
    void findByName_roleFound() {
        when(roleDao.findByName("ROLE_USER")).thenReturn(role);

        Role actual = roleService.findByName("ROLE_USER");

        assertSame(role, actual);
        verify(roleDao, times(1)).findByName("ROLE_USER");
    }

    @DisplayName("Role findByName: not found, returns null")
    @Test
    void findByName_roleNotFound() {
        when(roleDao.findByName("some_role")).thenReturn(null);

        Role actual = roleService.findByName("some_role");

        assertNull(actual);
        verify(roleDao, times(1)).findByName("some_role");
    }

    @DisplayName("Role findAll: returns the list from DAO")
    @Test
    void findAll_rolesFound() {
        List<Role> roles = List.of(role, new Role(2L, "ROLE_ADMIN"));
        when(roleDao.findAll()).thenReturn(roles);

        List<Role> actual = roleService.findAll();

        assertSame(roles, actual);
        verify(roleDao, times(1)).findAll();
    }

    @DisplayName("Role findAll: returns empty list when DAO has none")
    @Test
    void findAll_rolesNotFound() {
        when(roleDao.findAll()).thenReturn(Collections.emptyList());

        List<Role> actual = roleService.findAll();

        assertTrue(actual.isEmpty());
        verify(roleDao, times(1)).findAll();
    }

    @DisplayName("Role findSetByIds: returns the set")
    @Test
    void findSet_rolesFound() {
        List<Long> roleIds = List.of(1L, 2L);
        Set<Role> expected = new HashSet<>();

        for (long id : roleIds) {
            Role role = new Role(id, "ROLE_TEST_" + id);
            expected.add(role);
            when(roleDao.findById(id)).thenReturn(role);
        }

        Set<Role> actual = roleService.findSetByIds(roleIds);
        assertEquals(expected, actual);

        for (long id : roleIds) {
            verify(roleDao, times(1)).findById(id);
        }
    }
}
