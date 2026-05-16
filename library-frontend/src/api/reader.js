import request from './request'
export function getReaderList(p) { return request.get('/reader', { params: p }) }
export function getReaderDetail(id) { return request.get(`/reader/${id}`) }
export function addReader(d) { return request.post('/reader', d) }
export function updateReader(id, d) { return request.put(`/reader/${id}`, d) }
export function deleteReader(id) { return request.delete(`/reader/${id}`) }
export function updateReaderStatus(id, d) { return request.put(`/reader/${id}/status`, d) }
export function getReaderStats(id) { return request.get(`/reader/${id}/stats`) }
