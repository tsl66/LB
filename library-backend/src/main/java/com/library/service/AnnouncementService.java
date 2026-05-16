package com.library.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.library.entity.Announcement;

public interface AnnouncementService extends IService<Announcement> {
    IPage<Announcement> listPage(Integer page, Integer size, String title, String status);
    IPage<Announcement> listPublished(Integer page, Integer size);
    void addAnnouncement(Announcement announcement);
    void updateAnnouncement(Long id, Announcement announcement);
    void deleteAnnouncement(Long id);
}
