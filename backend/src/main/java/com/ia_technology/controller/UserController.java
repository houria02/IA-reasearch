package com.ia_technology.controller;

import com.ia_technology.model.User;
import com.ia_technology.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    // GET /api/users  (ADMIN only)
    @GetMapping
    public List<User> getAll() {
        return userService.getAll();
    }

    // GET /api/users/1
    @GetMapping("/{id}")
    public ResponseEntity<User> getById(@PathVariable Integer id) {
        return userService.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // POST /api/users  (ADMIN creates users)
    @PostMapping
    public User create(@RequestBody User user) {
        return userService.create(user);
    }

    // PUT /api/users/1/role?role=MODERATOR  (ADMIN changes role)
    @PutMapping("/{id}/role")
    public User updateRole(@PathVariable Integer id, @RequestParam User.Role role) {
        return userService.updateRole(id, role);
    }

    // DELETE /api/users/1
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }
}