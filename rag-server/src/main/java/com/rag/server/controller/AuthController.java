package com.rag.server.controller;

import com.rag.common.response.ApiResponse;
import com.rag.server.model.dto.LoginRequest;
import com.rag.server.model.dto.RegisterRequest;
import com.rag.server.model.entity.User;
import com.rag.server.model.vo.UserVO;
import com.rag.server.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;

    public AuthController(UserService userService, AuthenticationManager authenticationManager) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
    }

    @PatchMapping("/password")
    public ApiResponse<Void> changePassword(@RequestBody Map<String, String> body) {
        String oldPassword = body.get("oldPassword");
        String newPassword = body.get("newPassword");
        if (oldPassword == null || newPassword == null || newPassword.length() < 6) {
            throw new com.rag.common.exception.BusinessException(
                com.rag.common.exception.ErrorCode.BAD_REQUEST, "新密码至少6位");
        }
        userService.changePassword(oldPassword, newPassword);
        return ApiResponse.success(null);
    }

    @PostMapping("/register")
    public ApiResponse<UserVO> register(@RequestBody RegisterRequest request) {
        User user = userService.register(request.getUsername(), request.getPassword(), request.getEmail());
        return ApiResponse.success(UserVO.from(user));
    }

    @PostMapping("/login")
    public ApiResponse<UserVO> login(@RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        Authentication auth = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        SecurityContextHolder.getContext().setAuthentication(auth);
        HttpSession session = httpRequest.getSession(true);
        session.setAttribute("SPRING_SECURITY_CONTEXT", SecurityContextHolder.getContext());
        User user = userService.getCurrentUser();
        return ApiResponse.success(UserVO.from(user));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        SecurityContextHolder.clearContext();
        return ApiResponse.success(null);
    }
}
