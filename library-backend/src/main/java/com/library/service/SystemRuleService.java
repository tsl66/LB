package com.library.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.library.entity.SystemRule;
import java.util.List;

public interface SystemRuleService extends IService<SystemRule> {
    List<SystemRule> listAllRules();
    void updateRule(String ruleKey, String ruleValue);
    String getRuleValue(String ruleKey);
}
