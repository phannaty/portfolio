<template>
  <div class="min-h-screen bg-[#031b4e]">
    <!-- Top nav -->
    <nav class="fixed top-0 inset-x-0 z-50 bg-[#031b4e]/80 backdrop-blur-sm border-b border-white/8">
      <div class="max-w-5xl mx-auto px-4 sm:px-6 h-14 flex items-center justify-between">
        <RouterLink to="/" class="flex items-center hover:opacity-80 transition-opacity">
          <img src="/logo-icon-light.png" alt="Phanna Ty" class="h-8 w-auto" />
        </RouterLink>
        <!-- Desktop nav links -->
        <div class="hidden sm:flex items-center gap-6 text-sm text-gray-400">
          <RouterLink
            v-for="link in links"
            :key="link.to"
            :to="link.to"
            class="hover:text-white transition-colors"
            active-class="text-white"
          >
            {{ link.label }}
          </RouterLink>
        </div>
      </div>
    </nav>

    <!-- Page content -->
    <main class="pt-14 pb-20 sm:pb-0">
      <RouterView />
    </main>

    <!-- Mobile bottom tab nav -->
    <nav class="sm:hidden fixed bottom-0 inset-x-0 z-50 bg-[#031b4e]/95 backdrop-blur-md border-t border-white/8">
      <div class="flex items-center justify-around h-16 max-w-md mx-auto px-2">
        <RouterLink
          v-for="link in mobileLinks"
          :key="link.to"
          :to="link.to"
          :class="[
            'flex flex-col items-center gap-1 py-2 px-3 rounded-xl transition-colors',
            isActive(link.to) ? 'text-blue-400' : 'text-gray-500'
          ]"
        >
          <HugeiconsIcon :icon="link.icon" :size="20" />
          <span class="text-[10px] font-medium">{{ link.label }}</span>
        </RouterLink>
      </div>
    </nav>
  </div>
</template>

<script setup>
import { RouterLink, RouterView, useRoute } from 'vue-router'
import { HugeiconsIcon } from '@hugeicons/vue'
import {
  Home01Icon,
  Building01Icon,
  RocketIcon,
  Settings01Icon,
  Mail01Icon,
} from '@hugeicons/core-free-icons'

const route = useRoute()

const isActive = (to) => {
  if (to === '/') return route.path === '/'
  return route.path.startsWith(to)
}

const links = [
  { to: '/experience', label: 'Experience' },
  { to: '/projects',   label: 'Projects'   },
  { to: '/skills',     label: 'Skills'     },
  { to: '/contact',    label: 'Contact'    },
]

const mobileLinks = [
  { to: '/',           icon: Home01Icon,     label: 'Home'       },
  { to: '/experience', icon: Building01Icon, label: 'Experience' },
  { to: '/projects',   icon: RocketIcon,     label: 'Projects'   },
  { to: '/skills',     icon: Settings01Icon, label: 'Skills'     },
  { to: '/contact',    icon: Mail01Icon,     label: 'Contact'    },
]
</script>
