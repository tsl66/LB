package com.library.controller;

import com.library.annotation.RequireRole;
import com.library.common.Constants;
import com.library.common.PageResult;
import com.library.common.Result;
import com.library.entity.OperationLog;
import com.library.entity.StaffAccount;
import com.library.entity.SystemRule;
import com.library.service.StaffService;
import com.library.service.SystemRuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/staff")
@RequireRole({Constants.ROLE_HR})
public class StaffController {

    @Autowired
    private StaffService staffService;
    @Autowired
    private SystemRuleService systemRuleService;

    @GetMapping
    public Result<PageResult<StaffAccount>> list(@RequestParam(defaultValue = "1") Integer page,
                                                  @RequestParam(defaultValue = "10") Integer size,
                                                  String staffId, String name, String role, String status) {
        return Result.success(PageResult.of(staffService.listPage(page, size, staffId, name, role, status)));
    }

    @PostMapping
    public Result<?> add(@RequestBody StaffAccount staff) {
        staffService.addStaff(staff);
        return Result.success();
    }

    @PutMapping("/{staffId}")
    public Result<?> update(@PathVariable String staffId, @RequestBody StaffAccount staff) {
        staffService.updateStaff(staffId, staff);
        return Result.success();
    }

    @PutMapping("/{staffId}/cancel")
    public Result<?> cancel(@PathVariable String staffId, HttpServletRequest req) {
        staffService.cancelStaff(staffId, (String) req.getAttribute("userId"));
        return Result.success();
    }

    @GetMapping("/logs")
    public Result<PageResult<OperationLog>> logs(@RequestParam(defaultValue = "1") Integer page,
                                                  @RequestParam(defaultValue = "10") Integer size,
                                                  String operatorId, String moduleName,
                                                  String startTime, String endTime) {
        return Result.success(PageResult.of(staffService.listLogs(page, size, operatorId, moduleName, startTime, endTime)));
    }

    @GetMapping("/rules")
    public Result<List<SystemRule>> rules() {
        return Result.success(systemRuleService.listAllRules());
    }

    @PutMapping("/rules/{ruleKey}")
    public Result<?> updateRule(@PathVariable String ruleKey, @RequestBody Map<String, String> body) {
        systemRuleService.updateRule(ruleKey, body.get("ruleValue"));
        return Result.success();
    }
}
