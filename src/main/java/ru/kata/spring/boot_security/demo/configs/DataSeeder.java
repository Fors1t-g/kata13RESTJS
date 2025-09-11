package ru.kata.spring.boot_security.demo.configs;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import ru.kata.spring.boot_security.demo.model.Role;
import ru.kata.spring.boot_security.demo.model.User;
import ru.kata.spring.boot_security.demo.service.RoleService;
import ru.kata.spring.boot_security.demo.service.UserService;

import javax.transaction.Transactional;
import java.util.HashSet;
import java.util.Set;

@Component
public class DataSeeder implements ApplicationRunner {

    private final UserService userService;
    private final RoleService roleService;

    public DataSeeder(UserService userService, RoleService roleService) {
        this.userService = userService;
        this.roleService = roleService;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        Role roleUser  = ensureRole("ROLE_USER");
        Role roleAdmin = ensureRole("ROLE_ADMIN");

        if (userService.findByUsername("admin") == null) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword("admin");
            admin.setName("Администратор");
            admin.setEmail("admin@example.com");
            admin.setAge(30);
            admin.setRoles(new HashSet<>(Set.of(roleAdmin, roleUser)));
            userService.create(admin);
        }

        if (userService.findByUsername("user") == null) {
            User user = new User();
            user.setUsername("user");
            user.setPassword("user");
            user.setName("Пользователь");
            user.setEmail("user@example.com");
            user.setAge(25);
            user.setRoles(new HashSet<>(Set.of(roleUser)));
            userService.create(user);
        }
    }

    private Role ensureRole(String name) {
        Role existing = roleService.findByName(name);
        if (existing != null) return existing;
        return roleService.create(new Role(name));
    }
}
