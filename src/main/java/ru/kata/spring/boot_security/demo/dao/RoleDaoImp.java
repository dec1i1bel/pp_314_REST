package ru.kata.spring.boot_security.demo.dao;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import ru.kata.spring.boot_security.demo.model.Role;
import ru.kata.spring.boot_security.demo.tools.Logger;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;
import java.util.List;

@Repository
public class RoleDaoImp implements RoleDao {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @Transactional
    public void add(Role role) {
        entityManager.persist(role);
    }

    @Override
    @Transactional
    public void update(Role role) {
        entityManager.merge(role);
    }

    @Override
    @Transactional
    public void delete(long id) {
        Role role = findById(id);

        if (role != null) {
            entityManager.remove(role);
        }
    }

    @Override
    public List<Role> findAll() {
        return entityManager.createQuery("from Role", Role.class).getResultList();
    }

    @Override
    public Role findByName(String name) {
        try {
            return (Role) entityManager.createQuery("FROM Role r WHERE r.name = :name")
                    .setParameter("name", name)
                    .getSingleResult();
        } catch (NoResultException e) {
            Logger.log(
                    "role-dao",
                    String.format("Role not found by name %s. %s", name, e.getMessage()),
                    "ERROR",
                    getClass().getName()
            );
            return null;
        } catch (Exception e) {
            Logger.log(
                    "role-dao",
                    String.format("Error finding role by name %s. %s", name, e.getMessage()),
                    "ERROR",
                    getClass().getName()
            );
            return null;
        }
    }

    @Override
    public Role findById(long id) {
        return entityManager.find(Role.class, id);
    }
}
