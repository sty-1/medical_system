import { createRouter, createWebHistory } from 'vue-router'
import Login from '@/views/Login.vue'
import Register from '@/views/Register.vue'
import Landing from '@/views/Landing.vue'

const routes = [
  {
    path: '/',
    name: 'Landing',
    component: Landing
  },
  {
    path: '/login',
    name: 'Login',
    component: Login
  },
  {
    path: '/register',
    name: 'Register',
    component: Register
  },
  {
    path: '/app',
    name: 'Layout',
    component: () => import('@/views/Layout.vue'),
    redirect: '/app/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue')
      },
      {
        path: 'doctors',
        name: 'Doctors',
        component: () => import('@/views/Doctors.vue')
      },
      {
        path: 'appointments',
        name: 'Appointments',
        component: () => import('@/views/Appointments.vue')
      },
      {
        path: 'records',
        name: 'Records',
        component: () => import('@/views/Records.vue')
      },
      {
        path: 'consultation',
        name: 'Consultation',
        component: () => import('@/views/Consultation.vue')
      },
      {
        path: 'ai-consultation',
        name: 'AiConsultation',
        component: () => import('@/views/AiConsultation.vue')
      },
      {
        path: 'patients',
        name: 'Patients',
        component: () => import('@/views/Patients.vue')
      },
      {
        path: 'doctors-admin',
        name: 'DoctorsAdmin',
        component: () => import('@/views/DoctorsAdmin.vue')
      },
      {
        path: 'medicines',
        name: 'Medicines',
        component: () => import('@/views/Medicines.vue')
      },
      {
        path: 'suppliers',
        name: 'Suppliers',
        component: () => import('@/views/Suppliers.vue')
      },
      {
        path: 'departments',
        name: 'Departments',
        component: () => import('@/views/Departments.vue')
      },
      {
        path: 'prescriptions',
        name: 'Prescriptions',
        component: () => import('@/views/Prescriptions.vue')
      },
      {
        path: 'schedules',
        name: 'Schedules',
        component: () => import('@/views/Schedules.vue')
      },
      {
        path: 'statistics',
        name: 'Statistics',
        component: () => import('@/views/Statistics.vue')
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/Profile.vue')
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) {
      return savedPosition
    } else if (to.hash) {
      return {
        el: to.hash,
        behavior: 'smooth'
      }
    } else {
      return { top: 0, behavior: 'smooth' }
    }
  }
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const publicPages = ['/', '/login', '/register']
  
  if (!publicPages.includes(to.path) && !token) {
    next('/login')
  } else if (to.path === '/login' && token) {
    next('/app')
  } else if (to.path === '/app' && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
