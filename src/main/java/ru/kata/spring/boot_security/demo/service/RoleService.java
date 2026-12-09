package ru.kata.spring.boot_security.demo.service;

import ru.kata.spring.boot_security.demo.model.Role;

import java.util.List;
import java.util.Set;

public interface RoleService {
    void add(Role role);

    void update(Role role);

    void delete(long id);

    List<Role> findAll();

    Role findByName(String name);

    Role findById(long id);

    Set<Role> findSetByIds(List<Long> ids);
}
