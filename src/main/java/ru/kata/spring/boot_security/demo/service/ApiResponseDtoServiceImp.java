package ru.kata.spring.boot_security.demo.service;

import org.springframework.stereotype.Service;
import ru.kata.spring.boot_security.demo.dto.ApiResponseDto;
import ru.kata.spring.boot_security.demo.dto.UserWithRoleIdsDto;

@Service
public class ApiResponseDtoServiceImp implements ApiResponseDtoService {

    @Override
    public ApiResponseDto userCreated(UserWithRoleIdsDto dto) {
        return new ApiResponseDto("ok", getMessage("created", dto));
    }

    @Override
    public ApiResponseDto userUpdated(UserWithRoleIdsDto dto) {
        return new ApiResponseDto("ok", getMessage("updated", dto));
    }

    @Override
    public ApiResponseDto userDeleted(long id) {
        return new ApiResponseDto("ok", String.format("User %d deleted", id));
    }

    private String getMessage(String type, UserWithRoleIdsDto dto) {
        return String.format(
                "User %s (%s) %s",
                dto.getUser().getName(),
                dto.getUser().getEmail(),
                type
        );
    }
}
