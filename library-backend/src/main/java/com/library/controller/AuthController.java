package com.library.controller;

import com.library.common.Result;
import com.library.dto.LoginRequest;
import com.library.dto.LoginResponse;
import com.library.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login/staff")
    public Result<LoginResponse> staffLogin(@RequestBody LoginRequest request) {
        return Result.success(authService.staffLogin(request));
    }

    @PostMapping("/login/reader")
    public Result<LoginResponse> readerLogin(@RequestBody LoginRequest request) {
        return Result.success(authService.readerLogin(request));
    }
}
