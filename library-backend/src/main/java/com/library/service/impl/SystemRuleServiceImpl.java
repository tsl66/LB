package com.library.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.library.common.BusinessException;
import com.library.entity.SystemRule;
import com.library.mapper.SystemRuleMapper;
import com.library.service.SystemRuleService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SystemRuleServiceImpl extends ServiceImpl<SystemRuleMapper, SystemRule> implements SystemRuleService {

    @Override
    public List<SystemRule> listAllRules() {
        return baseMapper.selectList(new LambdaQueryWrapper<SystemRule>().orderByAsc(SystemRule::getRuleKey));
    }

    @Override
    public void updateRule(String ruleKey, String ruleValue) {
        SystemRule rule = baseMapper.selectById(ruleKey);
        if (rule == null) {
            throw new BusinessException("规则不存在");
        }
        rule.setRuleValue(ruleValue);
        rule.setLastModified(LocalDateTime.now());
        baseMapper.updateById(rule);
    }

    @Override
    public String getRuleValue(String ruleKey) {
        SystemRule rule = baseMapper.selectById(ruleKey);
        return rule != null ? rule.getRuleValue() : null;
    }
}
