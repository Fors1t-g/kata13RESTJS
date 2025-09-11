package ru.kata.spring.boot_security.demo.controller.rest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import ru.kata.spring.boot_security.demo.dto.UserRequestDTO;
import ru.kata.spring.boot_security.demo.dto.UserResponseDTO;
import ru.kata.spring.boot_security.demo.model.Role;
import ru.kata.spring.boot_security.demo.model.User;
import ru.kata.spring.boot_security.demo.service.RoleService;
import ru.kata.spring.boot_security.demo.service.UserService;

import java.net.URI;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
public class UserRestController {

    private final UserService userService;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;

    public UserRestController(UserService userService, RoleService roleService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.roleService = roleService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public List<UserResponseDTO> all() {
        return userService.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> byId(@PathVariable Long id) {
        User u = userService.findById(id);
        if (u == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(toDto(u));
    }

    @PostMapping
    public ResponseEntity<UserResponseDTO> create(@RequestBody UserRequestDTO req) {
        User u = new User();
        apply(u, req, true);
        userService.save(u);
        return ResponseEntity.created(URI.create("/api/users/" + u.getId())).body(toDto(u));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDTO> update(@PathVariable Long id, @RequestBody UserRequestDTO req) {
        User u = userService.findById(id);
        if (u == null) return ResponseEntity.notFound().build();
        apply(u, req, false);
        userService.save(u);
        return ResponseEntity.ok(toDto(u));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        userService.delete(id);
    }

    private UserResponseDTO toDto(User u) {
        List<String> roles = u.getRoles().stream().map(Role::getName).sorted().collect(Collectors.toList());
        return new UserResponseDTO(u.getId(), u.getUsername(), u.getName(), u.getEmail(), u.getAge(), roles);
    }

    private void apply(User u, UserRequestDTO req, boolean isCreate) {
        u.setUsername(req.getUsername());
        if (req.getPassword() != null && !req.getPassword().isBlank()) {
            u.setPassword(passwordEncoder.encode(req.getPassword()));
        } else if (isCreate) {
            u.setPassword(passwordEncoder.encode("password"));
        }
        u.setName(req.getName());
        u.setEmail(req.getEmail());
        u.setAge(req.getAge());
        List<Role> roles = roleService.findByNames(req.getRoles());
        u.setRoles(new HashSet<>(roles));
    }
}
