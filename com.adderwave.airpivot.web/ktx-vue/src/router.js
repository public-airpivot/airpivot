import { createRouter, createWebHistory } from 'vue-router';
import BookingList from './components/BookingList.vue';

const routes = [
  { path: '/user/ktx-booking-list', component: BookingList }
]

export default createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() { return { top: 0 } }
})