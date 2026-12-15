package ru.kata.spring.boot_security.demo.service;

import ru.kata.spring.boot_security.demo.model.User;

import java.util.List;

public interface UserService {
    void add(User user);

    void add(User user, List<Long> roleIds);

    void update(User user);

    void update(User user, List<Long> roleIds);

    void update(User user, List<Long> roleIds, long userId);

    void delete(long id);

    User findById(long id);

    User findByEmail(String email);

    User findByEmailWithRoles(String email);

    List<User> findAllWithRoles();
}
