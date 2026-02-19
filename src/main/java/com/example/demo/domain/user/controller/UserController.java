package com.example.demo.domain.user.controller;

import com.example.demo.domain.user.dto.PassWordReq;
import com.example.demo.domain.user.dto.UserInsertReq;
import com.example.demo.domain.user.service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@AllArgsConstructor
public class UserController {
    private final UserService userService;


    @PostMapping("/create")
    public ResponseEntity<?> UserInsert(@RequestBody UserInsertReq req) {
        userService.UserInsert(req);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/profile/{userId}")
    public ResponseEntity<?> UserProfile(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.UserProfile(userId));
    }

    @PostMapping("/password")
    public ResponseEntity<?> PasswordChange(@RequestBody PassWordReq req) {
        userService.changePw(req);
        return ResponseEntity.ok().build();

    }

}
