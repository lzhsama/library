import type { RouteRecordRaw } from 'vue-router';
import LoginPage from 'layouts/LoginLayout.vue';
import RegisterPage from 'layouts/RegisterLayout.vue'
import { createRouter, createWebHistory } from 'vue-router'
const routes: RouteRecordRaw[] = [
  {
    path: '/',
    component: () => import('layouts/MainLayout.vue'),
    children: [
      { path: '', redirect: '/announcement' }, // 访问根路径自动跳 announcement
      { path: 'reservation', name: 'reservation', component: () => import('pages/ReservationPage.vue') },
      { path: 'my-reservations', name: 'my-reservations', component: () => import('pages/MyReservationPage.vue') },
      { path: 'announcement', name: 'announcement', component: () => import('pages/AnnouncementPage.vue') },
      { path: 'my-profile', name: 'my-profile', component: () => import('pages/MyProfilePage.vue')},
      { path: 'edit-profile', name: 'edit-profile', component: () => import('pages/EditProfilePage.vue') },
      { path: 'sign-in', name: 'sign-in', component: () => import('pages/SignInPage.vue') },
      { path:'/admin/seats', name:'admin-seats', component: () => import('pages/AdminSeatsPage.vue') },
      { path:'admin/reservations', name:'admin-reservations', component: () => import('pages/AdminReservationPage.vue') },
      { path:'report', name:'report', component: () => import('pages/ReportPage.vue') },
      { path:'admin/report', name:'admin-report', component: () => import('pages/AdminReportPage.vue') },
      { path:'batch-reservation', name:'batch-reservation', component: () => import('pages/BatchReservationPage.vue') },
      { path:'seat-reserved',name:'seat-reserved', component: () => import('pages/SeatReservedPage.vue') },
      { path:'admin/block',name:'admin-block', component: () => import('pages/AdminBlockPage.vue') },
      { path:'reported',name:'admin-reported', component: () => import('pages/MyReportedPage.vue') },
      { path:'my-report',name:'my-report', component: () => import('pages/MyReportPage.vue') },
      { path:'reservation-stat',name:'reservation-stat', component: () => import('pages/RoomReservationStatsPage.vue') },
      { path:'reservation-rank',name:'reservation-rank', component: () => import('pages/RankingPage.vue') },
    ]
  },
  { path: '/login', name: 'login', component: LoginPage },
  { path: '/register', name: 'register', component: RegisterPage }
]
export default routes;
