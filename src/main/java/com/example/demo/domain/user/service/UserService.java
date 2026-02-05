//package com.example.demo.domain.user.service;
//
//import com.example.demo.base.exception.BusinessException;
//import com.example.demo.base.exception.ErrorCode;
//import com.example.demo.domain.auth.entity.Roles;
//import com.example.demo.domain.auth.entity.UserRoles;
//import com.example.demo.domain.auth.repository.AuthUserRepository;
//import com.example.demo.domain.auth.repository.RolesRepository;
//import com.example.demo.domain.auth.repository.UserRolesRepository;
//import com.example.demo.domain.user.DTO.UserInsertReq;
//import com.example.demo.domain.user.entity.User;
//import com.example.demo.domain.user.repository.UserRepository;
//import lombok.AllArgsConstructor;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.time.LocalDateTime;
//
//@Service
//@AllArgsConstructor
//public class UserService {
//    private final RolesRepository rolesrepository;
//    private final UserRepository userRepository;
//    private final UserRolesRepository userRolesRepository;
//    private final AuthUserRepository authUserRepository;
//    private final PasswordEncoder passwordEncoder;
//
//    @Transactional
//    public void UserInsert(UserInsertReq req) {
//        LocalDateTime now = LocalDateTime.now();
//
//        if (authUserRepository.existsByLoginId(req.email())) {
//            throw new BusinessException(ErrorCode.CONFLICT, "이미 존재하는 이메일입니다.");
//        }
//
//        if (userRepository.existsByNickname(req.nickname())) {
//            throw new BusinessException(ErrorCode.CONFLICT, "이미 존재하는 닉네임입니다.");
//        }
//
//
//        User user = User.builder()
//                .nickname(req.nickname())
//                .birth(req.birth())
//                .address(req.address())
//                .addressDetail(req.addressDetail())
//                .build();
//
//        userRepository.save(user);
//        AuthUser authUser = AuthUser.builder()
//                .user(user)
//                .passwordHash(passwordEncoder.encode(req.password()))
//                .loginId(req.email())
//                .passwordChangedAt(now)
//                .build();
//        authUserRepository.save(authUser);
//
//        Roles role = rolesrepository.findByCode(req.role())
//                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "잘못 된 역할입니다."));
//
//
//        userRolesRepository.save(
//                UserRoles.builder()
//                        .user(user)
//                        .role(role)
//                        .build()
//        );
//
//    }
//}
