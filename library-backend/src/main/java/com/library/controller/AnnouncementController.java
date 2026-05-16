package com.library.controller;

import com.library.annotation.RequireRole;
import com.library.common.Constants;
import com.library.common.PageResult;
import com.library.common.Result;
import com.library.entity.Announcement;
import com.library.service.AnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/announcement")
public class AnnouncementController {

    @Autowired
    private AnnouncementService announcementService;

    @GetMapping
    public Result<PageResult<Announcement>> list(@RequestParam(defaultValue = "1") Integer page,
                                                  @RequestParam(defaultValue = "10") Integer size,
                                                  String title, String status) {
        return Result.success(PageResult.of(announcementService.listPage(page, size, title, status)));
    }

    @GetMapping("/published")
    public Result<PageResult<Announcement>> published(@RequestParam(defaultValue = "1") Integer page,
                                                       @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(PageResult.of(announcementService.listPublished(page, size)));
    }

    @GetMapping("/{id}")
    public Result<Announcement> get(@PathVariable Long id) {
        return Result.success(announcementService.getById(id));
    }

    @PostMapping
    @RequireRole({Constants.ROLE_STAFF})
    public Result<?> add(@RequestBody Announcement announcement, HttpServletRequest req) {
        announcement.setPublisherId((String) req.getAttribute("userId"));
        announcement.setStatus(Constants.ANNOUNCEMENT_PUBLISHED);
        announcementService.addAnnouncement(announcement);
        return Result.success();
    }

    @PutMapping("/{id}")
    @RequireRole({Constants.ROLE_STAFF})
    public Result<?> update(@PathVariable Long id, @RequestBody Announcement announcement) {
        announcementService.updateAnnouncement(id, announcement);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @RequireRole({Constants.ROLE_STAFF})
    public Result<?> delete(@PathVariable Long id) {
        announcementService.deleteAnnouncement(id);
        return Result.success();
    }
}
