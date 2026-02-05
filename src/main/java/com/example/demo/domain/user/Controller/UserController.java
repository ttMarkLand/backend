//package com.example.demo.domain.user.Controller;
//
//import com.example.demo.domain.user.DTO.UserInsertReq;
//import com.example.demo.domain.user.service.UserService;
//import lombok.AllArgsConstructor;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//@RestController
//@RequestMapping("/api/user")
//@AllArgsConstructor
//public class UserController {
//    private final UserService userService;
//
//
//
//    @PostMapping("/create")
//    public  ResponseEntity<?>  UserInsert(@RequestBody UserInsertReq req){
//            userService.UserInsert(req);
//        return ResponseEntity.ok().build();
//    }
//
//
//}
