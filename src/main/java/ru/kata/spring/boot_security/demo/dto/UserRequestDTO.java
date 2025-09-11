package ru.kata.spring.boot_security.demo.dto;

import java.util.ArrayList;
import java.util.List;

public class UserRequestDTO {
    private Long id;
    private String username;
    private String password;
    private String name;
    private String email;
    private Integer age;
    private List<String> roles = new ArrayList<>();

    public UserRequestDTO() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }

    public List<String> getRoles() { return roles; }
    public void setRoles(List<String> roles) { this.roles = roles; }
}
