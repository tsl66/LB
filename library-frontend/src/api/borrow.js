import request from './request'
export function staffBorrow(d) { return request.post('/borrow/staff-borrow', d) }
export function staffReturn(d) { return request.post('/borrow/staff-return', d) }
export function abnormalReturn(d) { return request.post('/borrow/abnormal-return', d) }
export function selfBorrow(d) { return request.post('/borrow/self-borrow', d) }
export function selfReturn(d) { return request.post('/borrow/self-return', d) }
export function getBorrowRecords(p) { return request.get('/borrow/records', { params: p }) }
export function getMyRecords(p) { return request.get('/borrow/my-records', { params: p }) }
export function renewBorrow(d) { return request.post('/borrow/renew', d) }
export function getViolations(p) { return request.get('/borrow/violations', { params: p }) }
