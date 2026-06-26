package com.abcms.archunit.user.controller;

import com.abcms.archunit.user.model.User;
import com.abcms.archunit.user.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public User register(@RequestParam String name, @RequestParam String email) {
        return userService.register(name, email);
    }

    @GetMapping("/{id}")
    public User find(@PathVariable Long id) {
        return userService.findUser(id);
    }
}
