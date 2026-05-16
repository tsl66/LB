import request from './request'
export function getStaffList(p) { return request.get('/staff', { params: p }) }
export function addStaff(d) { return request.post('/staff', d) }
export function updateStaff(id, d) { return request.put(`/staff/${id}`, d) }
export function cancelStaff(id) { return request.put(`/staff/${id}/cancel`) }
export function getOperationLogs(p) { return request.get('/staff/logs', { params: p }) }
export function getSystemRules() { return request.get('/staff/rules') }
export function updateSystemRule(key, d) { return request.put(`/staff/rules/${key}`, d) }
