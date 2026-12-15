package ru.kata.spring.boot_security.demo.service;

import ru.kata.spring.boot_security.demo.dto.ApiResponseDto;
import ru.kata.spring.boot_security.demo.dto.UserWithRoleIdsDto;

public interface ApiResponseDtoService {
    ApiResponseDto userCreated(UserWithRoleIdsDto dto);

    ApiResponseDto userUpdated(UserWithRoleIdsDto dto);

    ApiResponseDto userDeleted(long id);
}
