import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/',           name: 'home',       component: HomeView },
    { path: '/experience', name: 'experience', component: () => import('../views/ExperienceView.vue') },
    { path: '/projects',   name: 'projects',   component: () => import('../views/ProjectsView.vue')  },
    { path: '/skills',     name: 'skills',     component: () => import('../views/SkillsView.vue')    },
    { path: '/contact',    name: 'contact',    component: () => import('../views/ContactView.vue')   },
    { path: '/login',      name: 'login',      component: () => import('../views/LoginView.vue')     },
    {
      path: '/admin',
      name: 'admin',
      component: () => import('../views/AdminView.vue'),
      meta: { requiresAuth: true },
    },
  ],
  scrollBehavior: () => ({ top: 0 }),
})

// Navigation guard — like Laravel's auth middleware
// Laravel: Route::middleware('auth')->group(...)
router.beforeEach((to) => {
  const isLoggedIn = !!localStorage.getItem('token')

  if (to.meta.requiresAuth && !isLoggedIn) {
    return { name: 'login' }
  }

  // Redirect already-logged-in users away from /login
  if (to.name === 'login' && isLoggedIn) {
    return { name: 'admin' }
  }
})

export default router
