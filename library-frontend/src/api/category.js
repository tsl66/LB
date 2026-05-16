import request from './request'
export function getCategoryList(p) { return request.get('/category', { params: p }) }
export function getAllCategories() { return request.get('/category/all') }
export function addCategory(d) { return request.post('/category', d) }
export function updateCategory(id, d) { return request.put(`/category/${id}`, d) }
export function deleteCategory(id) { return request.delete(`/category/${id}`) }
