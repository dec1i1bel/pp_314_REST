package ru.kata.spring.boot_security.demo.service;

import ru.kata.spring.boot_security.demo.dto.UserWithRoleIdsDto;

public interface UserWithRoleIdsDtoService {
    void create(UserWithRoleIdsDto dto);

    void update(UserWithRoleIdsDto dto, long userId);
}
