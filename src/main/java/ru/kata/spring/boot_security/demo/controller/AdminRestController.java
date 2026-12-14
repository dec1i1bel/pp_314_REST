package ru.kata.spring.boot_security.demo.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.kata.spring.boot_security.demo.dto.ApiResponseDto;
import ru.kata.spring.boot_security.demo.dto.UserWithRoleIdsDto;
import ru.kata.spring.boot_security.demo.model.Role;
import ru.kata.spring.boot_security.demo.model.User;
import ru.kata.spring.boot_security.demo.service.RoleService;
import ru.kata.spring.boot_security.demo.service.UserService;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminRestController {

    private final UserService userService;
    private final RoleService roleService;

    public AdminRestController(UserService userService, RoleService roleService) {
        this.userService = userService;
        this.roleService = roleService;
    }

    @GetMapping("/users")
    public List<User> getUsersWithRoles() {
        return userService.findAllWithRoles();
    }

    @PostMapping("/users")
    public ResponseEntity<ApiResponseDto> createUser(@RequestBody UserWithRoleIdsDto dto) {

        User userDto = dto.getUser();
        List<Long> roleIds = dto.getRoleIds();

        User user = new User(
                userDto.getName(),
                userDto.getLastName(),
                userDto.getAge(),
                userDto.getEmail(),
                userDto.getPassword()
        );

        userService.add(user, roleIds);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponseDto("ok", String.format(
                        "User %s (%s) created",
                        userDto.getName(), userDto.getEmail()
                )));
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<ApiResponseDto> updateUser(@PathVariable Long id,
                                                     @RequestBody UserWithRoleIdsDto dto) {

        User userDto = dto.getUser();
        List<Long> roleIds = dto.getRoleIds();

        // Пустой/null пароль означает «не менять»: UserDaoImp.update подставит прежний хеш
        User user = new User(
                userDto.getName(),
                userDto.getLastName(),
                userDto.getAge(),
                userDto.getEmail(),
                userDto.getPassword()
        );
        // id берём из URL, а не из тела запроса
        user.setUserId(id);

        userService.update(user, roleIds);

        return ResponseEntity.ok(new ApiResponseDto("ok", String.format(
                "User %s (%s) updated",
                userDto.getName(), userDto.getEmail()
        )));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<ApiResponseDto> deleteUser(@PathVariable Long id) {
        userService.delete(id);

        return ResponseEntity.ok(new ApiResponseDto("ok", String.format("User %d deleted", id)));
    }

    @GetMapping("/roles")
    public List<Role> getRoles() {
        return roleService.findAll();
    }
}
