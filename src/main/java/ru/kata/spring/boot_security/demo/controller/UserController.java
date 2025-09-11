package ru.kata.spring.boot_security.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.kata.spring.boot_security.demo.model.Role;
import ru.kata.spring.boot_security.demo.model.User;
import ru.kata.spring.boot_security.demo.service.RoleService;
import ru.kata.spring.boot_security.demo.service.UserService;

import java.util.HashSet;
import java.util.List;

@Controller
@RequestMapping("/admin/users")
public class UserController {

    private final UserService userService;
    private final RoleService roleService;

    public UserController(UserService userService, RoleService roleService) {
        this.userService = userService;
        this.roleService = roleService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("users", userService.findAll());
        return "users";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("allRoles", roleService.findAll());
        return "user-form";
    }

    @PostMapping("/create")
    public String create(@ModelAttribute("user") User form,
                         @RequestParam(value = "roleNames", required = false) List<String> roleNames) {
        List<Role> roles = roleService.resolveByNameList(roleNames);
        form.setRoles(new HashSet<>(roles));
        userService.create(form);
        return "redirect:/admin/users";
    }

    @GetMapping("/edit")
    public String edit(@RequestParam Long id, Model model) {
        model.addAttribute("user", userService.findById(id));
        model.addAttribute("allRoles", roleService.findAll());
        return "user-form";
    }

    @PostMapping("/update")
    public String update(@ModelAttribute("user") User form,
                         @RequestParam(value = "roleNames", required = false) List<String> roleNames) {
        List<Role> roles = roleService.resolveByNameList(roleNames);
        form.setRoles(new HashSet<>(roles));
        userService.update(form);
        return "redirect:/admin/users";
    }

    @PostMapping("/delete")
    public String delete(@RequestParam Long id) {
        userService.delete(id);
        return "redirect:/admin/users";
    }
}
