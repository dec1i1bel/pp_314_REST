package ru.kata.spring.boot_security.demo.configs;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.kata.spring.boot_security.demo.model.Role;
import ru.kata.spring.boot_security.demo.model.User;
import ru.kata.spring.boot_security.demo.service.RoleService;
import ru.kata.spring.boot_security.demo.service.UserService;

import java.util.HashSet;
import java.util.Set;

/**
 * Заполнение таблиц тестовыми данными происходит после их создания Hibernate
 */
@Component
public class TestDataInitializer implements CommandLineRunner {

    private final UserService userService;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;

    public TestDataInitializer(UserService userService, RoleService roleService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.roleService = roleService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Role adminRole = findOrCreateRole("ROLE_ADMIN");
        Role userRole = findOrCreateRole("ROLE_USER");

        createIfAbsent("Админ", "Фамилия 1", 21,  "admin@mail.ru", Set.of(adminRole, userRole), "admin");
        createIfAbsent("User 1", "Фамилия 2", 22, "user1@mail.ru", Set.of(userRole), "user1");
        createIfAbsent("User 2", "Фамилия 3", 23, "user2@mail.ru", Set.of(userRole), "user2");
    }

    private void createIfAbsent(String name, String lastName, int age, String email, Set<Role> roles, String rawPassword) {
        if (userService.findByEmail(email) != null) {
            return;
        }
        User user = new User(name, lastName, age, email, rawPassword);
        user.setRoles(new HashSet<>(roles));
        userService.add(user);
    }

    private Role findOrCreateRole(String name) {
        Role role = roleService.findByName(name);
        if (role == null) {
            roleService.add(new Role(name));
            role = roleService.findByName(name);
        }
        return role;
    }
}
