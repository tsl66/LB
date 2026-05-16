import request from './request'
export function staffLogin(data) { return request.post('/auth/login/staff', data) }
export function readerLogin(data) { return request.post('/auth/login/reader', data) }
