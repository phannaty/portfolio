<template>
  <div class="min-h-screen flex flex-col">
    <a href="#main" class="sr-only focus:not-sr-only focus:fixed focus:top-2 focus:left-2 focus:z-50 btn-navy">Skip to content</a>

    <header class="sticky top-3 z-40 wrap mt-3">
      <div class="glass-bar h-16 pl-5 pr-2.5 flex items-center justify-between">
        <RouterLink to="/" class="flex items-center gap-3 font-title font-bold text-xl">
          <img src="/logo-icon-light.png" alt="" width="36" height="36" class="h-9 w-auto" />
          Phanna Ty
        </RouterLink>
        <nav aria-label="Main" class="hidden sm:flex items-center gap-1">
          <RouterLink
            v-for="link in links.slice(1)"
            :key="link.to"
            :to="link.to"
            class="px-4 py-2 rounded-full border border-transparent hover:bg-white/60 transition-colors"
            active-class="!bg-white !border-white font-semibold shadow-sm"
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

    <!-- Home and Contact already end with their own action -->
    <section v-if="showContact" class="wrap">
      <div class="glass-navy p-7 sm:p-10 flex flex-wrap items-center justify-between gap-x-10 gap-y-6">
        <div>
          <h2 class="text-3xl sm:text-4xl">Are you hiring?</h2>
          <p class="mt-3 text-lg">Tell me about the role and your team.</p>
        </div>
        <RouterLink to="/contact" class="btn-primary">Contact me</RouterLink>
      </div>
    </section>

    <footer class="wrap pt-10 pb-28 sm:pb-8 flex flex-wrap justify-between gap-x-6 gap-y-2">
      <p>Phanna Ty, Phnom Penh, Cambodia</p>
      <a href="https://github.com/phannaty/portfolio" target="_blank" rel="noopener" class="link">Source code on GitHub</a>
    </footer>

    <!-- Phone navigation, within thumb reach -->
    <nav aria-label="Main" class="sm:hidden fixed bottom-3 inset-x-3 z-40 glass-bar p-1.5">
      <div class="grid grid-cols-5 h-14">
        <RouterLink
          v-for="link in links"
          :key="link.to"
          :to="link.to"
          class="flex flex-col items-center justify-center gap-0.5 text-xs rounded-full"
          :class="{ 'font-bold bg-white/80': isActive(link.to) }"
        >
          <HugeiconsIcon :icon="link.icon" :size="22" :class="isActive(link.to) ? 'text-accent' : 'text-navy'" />
          {{ link.label }}
        </RouterLink>
      </div>
    </nav>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { RouterLink, RouterView, useRoute } from 'vue-router'
import { HugeiconsIcon } from '@hugeicons/vue'
import {
  Home01Icon, Building01Icon, RocketIcon, Settings01Icon, Mail01Icon,
} from '@hugeicons/core-free-icons'

const route = useRoute()
const isActive = (to) => (to === '/' ? route.path === '/' : route.path.startsWith(to))

const showContact = computed(() => ['/experience', '/projects', '/skills'].includes(route.path))

const links = [
  { to: '/',           icon: Home01Icon,     label: 'Home'       },
  { to: '/experience', icon: Building01Icon, label: 'Experience' },
  { to: '/projects',   icon: RocketIcon,     label: 'Projects'   },
  { to: '/skills',     icon: Settings01Icon, label: 'Skills'     },
  { to: '/contact',    icon: Mail01Icon,     label: 'Contact'    },
]
</script>
