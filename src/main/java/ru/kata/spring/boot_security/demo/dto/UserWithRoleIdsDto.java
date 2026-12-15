package ru.kata.spring.boot_security.demo.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import ru.kata.spring.boot_security.demo.model.User;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

public class UserWithRoleIdsDto {

    @NotNull
    @Valid
    private final User user;

    private final List<Long> roleIds;

    @JsonCreator
    public UserWithRoleIdsDto(@JsonProperty("user") User user,
                              @JsonProperty("roleIds") List<Long> roleIds) {
        this.user = user;
        this.roleIds = roleIds;
    }

    public User getUser() {
        return user;
    }

    public List<Long> getRoleIds() {
        return roleIds;
    }
}