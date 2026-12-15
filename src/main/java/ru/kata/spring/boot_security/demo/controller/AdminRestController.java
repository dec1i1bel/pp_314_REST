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
import ru.kata.spring.boot_security.demo.service.ApiResponseDtoService;
import ru.kata.spring.boot_security.demo.service.RoleService;
import ru.kata.spring.boot_security.demo.service.UserService;
import ru.kata.spring.boot_security.demo.service.UserWithRoleIdsDtoService;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminRestController {

    private final UserService userService;
    private final RoleService roleService;
    private final UserWithRoleIdsDtoService userDtoService;
    private final ApiResponseDtoService apiResponseDtoService;

    public AdminRestController(
            UserService userService,
            RoleService roleService,
            UserWithRoleIdsDtoService userDtoService,
            ApiResponseDtoService apiResponseDtoService
    ) {
        this.userService = userService;
        this.roleService = roleService;
        this.userDtoService = userDtoService;
        this.apiResponseDtoService = apiResponseDtoService;
    }

    @GetMapping("/users")
    public List<User> getUsersWithRoles() {
        return userService.findAllWithRoles();
    }

    @PostMapping("/users")
    public ResponseEntity<ApiResponseDto> createUser(
            @RequestBody UserWithRoleIdsDto dto
    ) {
        userDtoService.create(dto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(apiResponseDtoService.userCreated(dto));
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<ApiResponseDto> updateUser(
            @PathVariable Long id,
            @RequestBody UserWithRoleIdsDto dto
    ) {
        userDtoService.update(dto, id);

        return ResponseEntity
                .ok(apiResponseDtoService.userUpdated(dto));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<ApiResponseDto> deleteUser(
            @PathVariable Long id
    ) {
        userService.delete(id);

        return ResponseEntity
                .ok(apiResponseDtoService.userDeleted(id));
    }

    @GetMapping("/roles")
    public List<Role> getRoles() {
        return roleService.findAll();
    }
}
