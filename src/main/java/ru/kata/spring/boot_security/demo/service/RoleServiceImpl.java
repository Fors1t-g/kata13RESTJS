package ru.kata.spring.boot_security.demo.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kata.spring.boot_security.demo.dao.RoleDAO;
import ru.kata.spring.boot_security.demo.model.Role;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class RoleServiceImpl implements RoleService {

    private final RoleDAO roleDAO;

    public RoleServiceImpl(RoleDAO roleDAO) {
        this.roleDAO = roleDAO;
    }

    @Override
    public List<Role> findAll() {
        return roleDAO.findAll();
    }

    @Override
    public Role findById(Long id) {
        return roleDAO.findById(id);
    }

    @Override
    public Role findByName(String name) {
        return roleDAO.findByName(name);
    }

    @Override
    @Transactional
    public Role findOrCreate(String name) {
        Role role = roleDAO.findByName(name);
        if (role != null) return role;
        role = new Role(name);
        roleDAO.save(role);
        return role;
    }

    @Override
    @Transactional
    public void save(Role role) {
        roleDAO.save(role);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        roleDAO.delete(id);
    }

    @Override
    public List<Role> resolveByNameList(List<String> names) {
        return names == null ? java.util.Collections.emptyList()
                : names.stream()
                .map(this::findByName)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }
    @Override
    @Transactional
    public Role create(Role role) {
        Objects.requireNonNull(role.getName());
        return roleDAO.save(role);
    }
    @Override
    public List<Role> findByNames(List<String> names) {
        return roleDAO.findByNames(names);
    }

}
