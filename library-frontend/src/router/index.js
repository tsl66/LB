import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../store/user'

const routes = [
  { path: '/login', name: 'Login', component: () => import('../views/Login.vue') },
  {
    path: '/', component: () => import('../views/Layout.vue'), redirect: '/dashboard',
    meta: { requiresAuth: true },
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('../views/staff/Dashboard.vue'), meta: { title: '首页', roles: ['STAFF', 'HR'] } },
      { path: 'staff/borrow', name: 'BorrowManage', component: () => import('../views/staff/BorrowManage.vue'), meta: { title: '借还书办理', roles: ['STAFF'] } },
      { path: 'staff/borrow-query', name: 'BorrowQuery', component: () => import('../views/staff/BorrowQuery.vue'), meta: { title: '借阅记录查询', roles: ['STAFF'] } },
      { path: 'staff/books', name: 'BookManage', component: () => import('../views/staff/BookManage.vue'), meta: { title: '图书管理', roles: ['STAFF'] } },
      { path: 'staff/readers', name: 'ReaderManage', component: () => import('../views/staff/ReaderManage.vue'), meta: { title: '读者管理', roles: ['STAFF'] } },
      { path: 'staff/categories', name: 'CategoryManage', component: () => import('../views/staff/CategoryManage.vue'), meta: { title: '类型管理', roles: ['STAFF'] } },
      { path: 'staff/announcements', name: 'AnnouncementManage', component: () => import('../views/staff/AnnouncementManage.vue'), meta: { title: '公告管理', roles: ['STAFF'] } },
      { path: 'staff/violations', name: 'ViolationManage', component: () => import('../views/staff/ViolationManage.vue'), meta: { title: '违章管理', roles: ['STAFF'] } },
      { path: 'hr/staff', name: 'StaffManage', component: () => import('../views/hr/StaffManage.vue'), meta: { title: '馆员管理', roles: ['HR'] } },
      { path: 'hr/logs', name: 'OperationLog', component: () => import('../views/hr/OperationLog.vue'), meta: { title: '操作日志', roles: ['HR'] } },
      { path: 'hr/rules', name: 'SystemRule', component: () => import('../views/hr/SystemRule.vue'), meta: { title: '系统规则', roles: ['HR'] } },
      { path: 'reader/my-borrow', name: 'MyBorrow', component: () => import('../views/reader/MyBorrow.vue'), meta: { title: '我的借阅', roles: ['READER'] } },
      { path: 'reader/self-borrow', name: 'SelfBorrow', component: () => import('../views/reader/SelfBorrow.vue'), meta: { title: '自助借书', roles: ['READER'] } },
      { path: 'reader/self-return', name: 'SelfReturn', component: () => import('../views/reader/SelfReturn.vue'), meta: { title: '自助还书', roles: ['READER'] } },
      { path: 'reader/search', name: 'BookSearch', component: () => import('../views/reader/BookSearch.vue'), meta: { title: '图书查询', roles: ['READER'] } },
      { path: 'reader/announcements', name: 'ReaderAnnouncement', component: () => import('../views/reader/ReaderAnnouncement.vue'), meta: { title: '公告查看', roles: ['READER'] } },
    ]
  }
]

const router = createRouter({ history: createWebHistory(), routes })

router.beforeEach((to, from, next) => {
  if (to.meta.requiresAuth) {
    const userStore = useUserStore()
    if (!userStore.isLoggedIn) { next('/login'); return }
    if (to.meta.roles && !to.meta.roles.includes(userStore.role)) {
      if (userStore.role === 'READER') { next('/reader/announcements'); return }
      next('/dashboard'); return
    }
  }
  if (to.path === '/') {
    const userStore = useUserStore()
    if (userStore.role === 'READER') { next('/reader/announcements'); return }
  }
  next()
})

export default router
