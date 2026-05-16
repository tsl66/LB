import request from './request'
export function getAnnouncementList(p) { return request.get('/announcement', { params: p }) }
export function getPublishedAnnouncements(p) { return request.get('/announcement/published', { params: p }) }
export function getAnnouncementDetail(id) { return request.get(`/announcement/${id}`) }
export function addAnnouncement(d) { return request.post('/announcement', d) }
export function updateAnnouncement(id, d) { return request.put(`/announcement/${id}`, d) }
export function deleteAnnouncement(id) { return request.delete(`/announcement/${id}`) }
