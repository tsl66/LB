package com.library.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.library.common.BusinessException;
import com.library.common.Constants;
import com.library.entity.Announcement;
import com.library.mapper.AnnouncementMapper;
import com.library.service.AnnouncementService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service
public class AnnouncementServiceImpl extends ServiceImpl<AnnouncementMapper, Announcement> implements AnnouncementService {

    @Override
    public IPage<Announcement> listPage(Integer page, Integer size, String title, String status) {
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(title)) {
            wrapper.like(Announcement::getTitle, title);
        }
        if (StringUtils.isNotBlank(status)) {
            wrapper.eq(Announcement::getStatus, status);
        }
        wrapper.orderByDesc(Announcement::getCreateTime);
        return baseMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    public IPage<Announcement> listPublished(Integer page, Integer size) {
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<Announcement>()
                .eq(Announcement::getStatus, Constants.ANNOUNCEMENT_PUBLISHED)
                .orderByDesc(Announcement::getIsTop)
                .orderByDesc(Announcement::getCreateTime);
        return baseMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    public void addAnnouncement(Announcement announcement) {
        baseMapper.insert(announcement);
    }

    @Override
    public void updateAnnouncement(Long id, Announcement announcement) {
        Announcement existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("公告不存在");
        }
        announcement.setId(id);
        baseMapper.updateById(announcement);
    }

    @Override
    public void deleteAnnouncement(Long id) {
        if (baseMapper.selectById(id) == null) {
            throw new BusinessException("公告不存在");
        }
        baseMapper.deleteById(id);
    }
}
