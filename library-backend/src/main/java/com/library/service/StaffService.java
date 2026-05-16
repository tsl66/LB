package com.library.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.library.entity.OperationLog;
import com.library.entity.StaffAccount;

public interface StaffService extends IService<StaffAccount> {
    IPage<StaffAccount> listPage(Integer page, Integer size, String staffId, String name, String role, String status);
    void addStaff(StaffAccount staff);
    void updateStaff(String staffId, StaffAccount staff);
    void cancelStaff(String staffId, String currentUserId);
    IPage<OperationLog> listLogs(Integer page, Integer size, String operatorId, String moduleName, String startTime, String endTime);
    void saveLog(String operatorId, String operatorName, String moduleName, String action, String paramSnapshot, String result, String ipAddress);
}
