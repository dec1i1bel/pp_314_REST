package ru.kata.spring.boot_security.demo.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kata.spring.boot_security.demo.dto.UserWithRoleIdsDto;
import ru.kata.spring.boot_security.demo.model.User;

import java.util.List;

@Service
public class UserWithRoleIdsDtoServiceImp implements UserWithRoleIdsDtoService {

    private final UserService userService;

    public UserWithRoleIdsDtoServiceImp(UserService userService) {
        this.userService = userService;
    }

    @Override
    @Transactional
    public void create(UserWithRoleIdsDto dto) {
        User user = get(dto);
        List<Long> roleIds = getRoleIds(dto);

        userService.add(user, roleIds);
    }

    @Override
    @Transactional
    public void update(UserWithRoleIdsDto dto, long userId) {
        User user = get(dto);
        List<Long> roleIds = getRoleIds(dto);

        userService.update(user, roleIds, userId);
    }

    private User get(UserWithRoleIdsDto dto) {
        User u = dto.getUser();
        return new User(
                u.getName(),
                u.getLastName(),
                u.getAge(),
                u.getEmail(),
                u.getPassword()
        );
    }

    private List<Long> getRoleIds(UserWithRoleIdsDto dto) {
        return dto.getRoleIds();
    }
}
