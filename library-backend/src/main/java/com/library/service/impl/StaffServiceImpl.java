package com.library.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.library.common.BusinessException;
import com.library.common.Constants;
import com.library.entity.OperationLog;
import com.library.entity.StaffAccount;
import com.library.mapper.OperationLogMapper;
import com.library.mapper.StaffAccountMapper;
import com.library.service.StaffService;
import com.library.util.PasswordUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class StaffServiceImpl extends ServiceImpl<StaffAccountMapper, StaffAccount> implements StaffService {

    @Autowired
    private OperationLogMapper operationLogMapper;

    @Override
    public IPage<StaffAccount> listPage(Integer page, Integer size, String staffId, String name, String role, String status) {
        LambdaQueryWrapper<StaffAccount> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(staffId)) {
            wrapper.eq(StaffAccount::getStaffId, staffId);
        }
        if (StringUtils.isNotBlank(name)) {
            wrapper.like(StaffAccount::getName, name);
        }
        if (StringUtils.isNotBlank(role)) {
            wrapper.eq(StaffAccount::getRole, role);
        }
        if (StringUtils.isNotBlank(status)) {
            wrapper.eq(StaffAccount::getStatus, status);
        }
        wrapper.orderByDesc(StaffAccount::getCreateTime);
        return baseMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    public void addStaff(StaffAccount staff) {
        if (baseMapper.selectOne(new LambdaQueryWrapper<StaffAccount>()
                .eq(StaffAccount::getLoginAccount, staff.getLoginAccount())) != null) {
            throw new BusinessException("登录账号已存在");
        }
        if (baseMapper.selectById(staff.getStaffId()) != null) {
            throw new BusinessException("工号已存在");
        }
        staff.setPasswordHash(PasswordUtil.hash(staff.getPasswordHash()));
        staff.setStatus(Constants.STAFF_ACTIVE);
        baseMapper.insert(staff);
    }

    @Override
    public void updateStaff(String staffId, StaffAccount staff) {
        StaffAccount existing = baseMapper.selectById(staffId);
        if (existing == null) {
            throw new BusinessException("账号不存在");
        }
        staff.setStaffId(staffId);
        staff.setLoginAccount(existing.getLoginAccount());
        if (StringUtils.isNotBlank(staff.getPasswordHash()) && !staff.getPasswordHash().startsWith("$2a$")) {
            staff.setPasswordHash(PasswordUtil.hash(staff.getPasswordHash()));
        } else {
            staff.setPasswordHash(existing.getPasswordHash());
        }
        baseMapper.updateById(staff);
    }

    @Override
    public void cancelStaff(String staffId, String currentUserId) {
        if (staffId.equals(currentUserId)) {
            throw new BusinessException("无法注销当前正在使用的账号");
        }
        StaffAccount staff = baseMapper.selectById(staffId);
        if (staff == null) {
            throw new BusinessException("账号不存在");
        }
        staff.setStatus(Constants.STAFF_CANCELLED);
        baseMapper.updateById(staff);
    }

    @Override
    public IPage<OperationLog> listLogs(Integer page, Integer size, String operatorId, String moduleName, String startTime, String endTime) {
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(operatorId)) {
            wrapper.eq(OperationLog::getOperatorId, operatorId);
        }
        if (StringUtils.isNotBlank(moduleName)) {
            wrapper.eq(OperationLog::getModuleName, moduleName);
        }
        if (StringUtils.isNotBlank(startTime)) {
            wrapper.ge(OperationLog::getCreateTime, startTime);
        }
        if (StringUtils.isNotBlank(endTime)) {
            wrapper.le(OperationLog::getCreateTime, endTime);
        }
        wrapper.orderByDesc(OperationLog::getCreateTime);
        return operationLogMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    public void saveLog(String operatorId, String operatorName, String moduleName, String action, String paramSnapshot, String result, String ipAddress) {
        OperationLog log = new OperationLog();
        log.setOperatorId(operatorId);
        log.setOperatorName(operatorName);
        log.setModuleName(moduleName);
        log.setAction(action);
        log.setParamSnapshot(paramSnapshot);
        log.setResult(result);
        log.setIpAddress(ipAddress);
        operationLogMapper.insert(log);
    }
}
