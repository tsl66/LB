package com.library.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.library.common.BusinessException;
import com.library.common.Constants;
import com.library.dto.LoginRequest;
import com.library.dto.LoginResponse;
import com.library.entity.Reader;
import com.library.entity.StaffAccount;
import com.library.mapper.ReaderMapper;
import com.library.mapper.StaffAccountMapper;
import com.library.service.AuthService;
import com.library.util.JwtUtil;
import com.library.util.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private StaffAccountMapper staffAccountMapper;
    @Autowired
    private ReaderMapper readerMapper;

    @Override
    public LoginResponse staffLogin(LoginRequest request) {
        String account = request.getUsername();
        String password = request.getPassword();

        StaffAccount staff = staffAccountMapper.selectOne(
            new LambdaQueryWrapper<StaffAccount>().eq(StaffAccount::getLoginAccount, account));

        if (staff == null) {
            throw new BusinessException("账号不存在");
        }
        if (!Constants.STAFF_ACTIVE.equals(staff.getStatus())) {
            throw new BusinessException("账号已被停用");
        }
        if (!PasswordUtil.verify(password, staff.getPasswordHash())) {
            throw new BusinessException("密码错误");
        }

        staff.setLastLogin(LocalDateTime.now());
        staffAccountMapper.updateById(staff);

        String token = JwtUtil.generateToken(staff.getStaffId(), staff.getRole());
        LoginResponse resp = new LoginResponse();
        resp.setToken(token);
        resp.setUserId(staff.getStaffId());
        resp.setName(staff.getName());
        resp.setRole(staff.getRole());
        return resp;
    }

    @Override
    public LoginResponse readerLogin(LoginRequest request) {
        String readerId = request.getAccount();
        String password = request.getPassword();

        Reader reader = readerMapper.selectById(readerId);
        if (reader == null) {
            throw new BusinessException("读者账号不存在");
        }
        if (!Constants.READER_NORMAL.equals(reader.getStatus())) {
            throw new BusinessException("读者账号状态异常");
        }
        if (!PasswordUtil.verify(password, reader.getPasswordHash())) {
            throw new BusinessException("密码错误");
        }

        String token = JwtUtil.generateToken(reader.getReaderId(), Constants.ROLE_READER);
        LoginResponse resp = new LoginResponse();
        resp.setToken(token);
        resp.setUserId(reader.getReaderId());
        resp.setName(reader.getName());
        resp.setRole(Constants.ROLE_READER);
        return resp;
    }
}
