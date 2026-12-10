package ru.kata.spring.boot_security.demo.dao;

import javax.persistence.EntityManager;
import javax.persistence.EntityNotFoundException;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import ru.kata.spring.boot_security.demo.model.User;
import ru.kata.spring.boot_security.demo.tools.Logger;

import java.util.List;

@Repository
public class UserDaoImp implements UserDao {

    private final PasswordEncoder passwordEncoder;
    //    Аннотация внедрит EntityManager
    @PersistenceContext
    private EntityManager entityManager;

    public UserDaoImp(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void add(User user) {
        String rawPassword = user.getPassword();

        if (rawPassword != null && !rawPassword.isBlank()) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }

        entityManager.persist(user);
    }

    @Override
    @Transactional
    public void update(User user) {
        User existing = user.getUserId() != null
                ? entityManager.find(User.class, user.getUserId())
                : findByEmail(user.getEmail());

        if (existing == null) {
            throw new EntityNotFoundException(String.format(
                    "User with id %d and email %s was not found",
                    user.getUserId(), user.getEmail()
            ));
        }

//        На случай входящего пустого userId
        user.setUserId(existing.getUserId());

//        Если пришёл пустой пароль, то в БД пишется хеш прежнего. Если это не сделать, то merge в этом случае запишет в БД пустой.
        String rawPassword = user.getPassword();
        if (rawPassword != null && !rawPassword.isBlank()) {
            user.setPassword(passwordEncoder.encode(rawPassword));
        } else {
            user.setPassword(existing.getPassword()); // оставляем прежний хеш
        }

        entityManager.merge(user);
    }

    @Override
    @Transactional
    public void delete(long id) {
        User user = findById(id);

        if (user != null) {
            entityManager.remove(user);
        }
    }

    @Override
    public User findById(long id) {
        return entityManager.find(User.class, id);
    }

    @Override
    public User findByEmail(String email) {
        return findByEmailInner(email, false);
    }

    @Override
    public User findByEmailWithRoles(String email) {
        return findByEmailInner(email, true);
    }

    private User findByEmailInner(String email, boolean withRoles) {
        try {
            String hql = withRoles
                    ? "SELECT DISTINCT u FROM User u LEFT JOIN FETCH u.roles WHERE u.email = :email"
                    : "FROM User u WHERE u.email = :email";

            return (User) entityManager.createQuery(hql)
                    .setParameter("email", email)
                    .getSingleResult();
        } catch (NoResultException e) {
            Logger.log(
                    "user-dao",
                    String.format("User not found by email %s. %s", email, e.getMessage()),
                    "INFO",
                    getClass().getName()
            );
            return null;
        } catch (Exception e) {
            Logger.log(
                    "user-dao",
                    String.format("Error finding user by email %s. %s", email, e.getMessage()),
                    "INFO",
                    getClass().getName()
            );
            return null;
        }
    }

    @Override
    public List<User> findAllWithRoles() {
        return entityManager.createQuery(
                "SELECT DISTINCT u FROM User u LEFT JOIN FETCH u.roles", User.class)
                .getResultList();
    }
}
