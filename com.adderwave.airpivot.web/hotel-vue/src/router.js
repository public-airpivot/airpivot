import { createRouter, createWebHistory } from 'vue-router'
import HotelMain from './views/HotelMain.vue'
import HotelSearch from './views/HotelSearch.vue'
import HotelDetail from './views/HotelDetail.vue'
import HotelBooking from './views/HotelBooking.vue'
import BookingComplete from './views/BookingComplete.vue'
import BookingDetailPage from './views/BookingDetailPage.vue'
import BookingLookup from './views/BookingLookup.vue'

const routes = [
  { path: '/user/hotel', component: HotelMain },
  { path: '/user/hotel/search', component: HotelSearch },
  { path: '/user/hotel/detail/:code', component: HotelDetail },
  { path: '/user/hotel/booking', component: HotelBooking },
  { path: '/user/hotel/booking/:bookingNo', component: BookingDetailPage },
  { path: '/user/hotel/complete', component: BookingComplete },
  { path: '/user/hotel/lookup', component: BookingLookup }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() { return { top: 0 } }
})

router.afterEach((to) => {
  const sub = document.getElementById('apSubSearch')
  if (!sub) return
  const hide = /\/booking|\/complete/.test(to.path)
  sub.style.display = hide ? 'none' : ''
})

export default router
