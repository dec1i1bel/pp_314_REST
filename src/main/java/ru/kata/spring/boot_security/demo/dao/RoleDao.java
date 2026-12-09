package ru.kata.spring.boot_security.demo.dao;

import ru.kata.spring.boot_security.demo.model.Role;

import java.util.List;

public interface RoleDao {
    void add(Role role);

    void update(Role role);

    void delete(long id);

    List<Role> findAll();

    Role findByName(String name);

    Role findById(long id);
}
