import request from './request'
export function getSpuList(p) { return request.get('/book/spu', { params: p }) }
export function getSpuDetail(isbn) { return request.get(`/book/spu/${isbn}`) }
export function addSpu(d) { return request.post('/book/spu', d) }
export function updateSpu(isbn, d) { return request.put(`/book/spu/${isbn}`, d) }
export function deleteSpu(isbn) { return request.delete(`/book/spu/${isbn}`) }
export function getSkuList(p) { return request.get('/book/sku', { params: p }) }
export function addSku(d) { return request.post('/book/sku', d) }
export function updateSku(barcode, d) { return request.put(`/book/sku/${barcode}`, d) }
export function deleteSku(barcode) { return request.delete(`/book/sku/${barcode}`) }
export function getAvailableBooks(p) { return request.get('/book/available', { params: p }) }
