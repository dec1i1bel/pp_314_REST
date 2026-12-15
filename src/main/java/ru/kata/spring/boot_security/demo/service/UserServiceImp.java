package ru.kata.spring.boot_security.demo.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kata.spring.boot_security.demo.dao.UserDao;
import ru.kata.spring.boot_security.demo.model.Role;
import ru.kata.spring.boot_security.demo.model.User;

import java.util.List;
import java.util.Set;

@Service
public class UserServiceImp implements UserService, UserDetailsService {

    private final UserDao userDao;
    private final RoleService roleService;

    public UserServiceImp(UserDao userDao, RoleService roleService) {
        this.userDao = userDao;
        this.roleService = roleService;
    }

    @Transactional
    @Override
    public void add(User user) {
        userDao.add(user);
    }

    @Override
    @Transactional
    public void add(User user, List<Long> roleIds) {
        for (Long id : roleIds) {
            if (id <= 0) {
                throw new IllegalArgumentException(String.format("Id %d must be upper than zero", id));
            }
        }

        user.setRoles(roleService.findSetByIds(roleIds));
        userDao.add(user);
    }

    /**
     * Обновляет пользователя, роли не трогает
     */
    @Transactional
    @Override
    public void update(User user) {
        userDao.update(user);
    }

    /**
     * Обновляет пользователя и его роли. Если список пуст, то пользователь остаётся без ролей
     */
    @Override
    @Transactional
    public void update(User user, List<Long> roleIds) {
        updateInner(user, roleIds);
    }

    @Override
    @Transactional
    public void update(User user, List<Long> roleIds, long userId) {
        user.setUserId(userId);
        updateInner(user, roleIds);
    }

    @Override
    @Transactional
    public void delete(long id) {
        userDao.delete(id);
    }

    @Override
    @Transactional(readOnly = true)
    public User findById(long id) {
        return userDao.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public User findByEmail(String email) {
        return userDao.findByEmail(email);
    }

    @Override
    @Transactional(readOnly = true)
    public User findByEmailWithRoles(String email) {
        return userDao.findByEmailWithRoles(email);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findAllWithRoles() {
        return userDao.findAllWithRoles();
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userDao.findByEmailWithRoles(email);

        if (user == null) {
            throw new UsernameNotFoundException(String.format(
                    "Пользователь не найден по email %s",
                    email
            ));
        }
        return user;
    }

    private void updateInner(User user, List<Long> roleIds) {
        Set<Role> roleSet = roleService.findSetByIds(roleIds);
        user.setRoles(roleSet);
        userDao.update(user);
    }
}
