<template>
  <div class="min-h-screen flex flex-col">
    <a href="#main" class="sr-only focus:not-sr-only focus:fixed focus:top-2 focus:left-2 focus:z-50 btn-navy">Skip to content</a>

    <header class="sticky top-0 z-40 bg-paper border-b border-navy/15">
      <div class="max-w-[68rem] mx-auto px-5 h-16 flex items-center justify-between">
        <RouterLink to="/" class="flex items-center gap-3 font-title font-bold text-xl">
          <img src="/logo-icon-light.png" alt="" width="36" height="36" class="h-9 w-auto" />
          Phanna Ty
        </RouterLink>
        <nav aria-label="Main" class="hidden sm:flex items-center gap-7">
          <RouterLink
            v-for="link in links.slice(1)"
            :key="link.to"
            :to="link.to"
            class="py-1 border-b-[3px] border-transparent hover:border-navy/30 transition-colors"
            active-class="!border-accent font-semibold"
          >{{ link.label }}</RouterLink>
        </nav>
      </div>
    </header>

    <main id="main" class="flex-1">
      <RouterView v-slot="{ Component }">
        <Transition name="page" mode="out-in">
          <component :is="Component" :key="route.path" />
        </Transition>
      </RouterView>
    </main>

    <footer class="border-t border-navy/15 pb-20 sm:pb-0">
      <div class="max-w-[68rem] mx-auto px-5 py-6 flex flex-wrap justify-between gap-x-6 gap-y-2">
        <p>Phanna Ty, Phnom Penh, Cambodia</p>
        <a href="https://github.com/phannaty/portfolio" target="_blank" rel="noopener" class="link">Source code on GitHub</a>
      </div>
    </footer>

    <!-- Phone navigation, within thumb reach -->
    <nav aria-label="Main" class="sm:hidden fixed bottom-0 inset-x-0 z-40 bg-white border-t border-navy/15">
      <div class="grid grid-cols-5 h-16">
        <RouterLink
          v-for="link in links"
          :key="link.to"
          :to="link.to"
          class="flex flex-col items-center justify-center gap-0.5 text-xs"
          :class="{ 'font-bold': isActive(link.to) }"
        >
          <HugeiconsIcon :icon="link.icon" :size="22" :class="isActive(link.to) ? 'text-accent' : 'text-navy'" />
          {{ link.label }}
        </RouterLink>
      </div>
    </nav>
  </div>
</template>

<script setup>
import { RouterLink, RouterView, useRoute } from 'vue-router'
import { HugeiconsIcon } from '@hugeicons/vue'
import {
  Home01Icon, Building01Icon, RocketIcon, Settings01Icon, Mail01Icon,
} from '@hugeicons/core-free-icons'

const route = useRoute()
const isActive = (to) => (to === '/' ? route.path === '/' : route.path.startsWith(to))

const links = [
  { to: '/',           icon: Home01Icon,     label: 'Home'       },
  { to: '/experience', icon: Building01Icon, label: 'Experience' },
  { to: '/projects',   icon: RocketIcon,     label: 'Projects'   },
  { to: '/skills',     icon: Settings01Icon, label: 'Skills'     },
  { to: '/contact',    icon: Mail01Icon,     label: 'Contact'    },
]
</script>
