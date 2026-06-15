<template>
  <div class="min-h-screen bg-[#031b4e]">
    <!-- Navigation -->
    <nav class="fixed top-0 inset-x-0 z-50 bg-[#031b4e]/80 backdrop-blur-sm border-b border-gray-800">
      <div class="max-w-4xl mx-auto px-6 h-14 flex items-center justify-between">
        <RouterLink to="/" class="flex items-center hover:opacity-80 transition-opacity">
          <img src="/logo-icon-light.png" alt="Phanna Ty" class="h-8 w-auto" />
        </RouterLink>
        <div class="flex items-center gap-6 text-sm text-gray-400">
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

    <!-- Page content (padded for fixed nav) -->
    <main class="pt-14">
      <RouterView />
    </main>
  </div>
</template>

<script setup>
import { RouterLink, RouterView } from 'vue-router'

const links = [
  { to: '/experience', label: 'Experience' },
  { to: '/projects',   label: 'Projects'   },
  { to: '/skills',     label: 'Skills'     },
  { to: '/contact',    label: 'Contact'    },
]
</script>
