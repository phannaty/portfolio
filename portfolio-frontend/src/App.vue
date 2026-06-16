<template>
  <div
    class="min-h-screen bg-[#031b4e]"
    @mousemove="onMouseMove"
    @mouseleave="onMouseLeave"
  >
    <!-- Global particle network (fixed, covers every page) -->
    <canvas ref="canvasEl" class="pointer-events-none fixed inset-0 z-0 w-full h-full" />
    <div ref="spotlightEl" class="pointer-events-none fixed inset-0 z-0" />

    <!-- Top nav -->
    <nav class="fixed top-0 inset-x-0 z-50 bg-[#031b4e]/80 backdrop-blur-sm border-b border-white/8">
      <div class="max-w-5xl mx-auto px-4 sm:px-6 h-14 flex items-center justify-between">
        <RouterLink to="/" class="flex items-center hover:opacity-80 transition-opacity">
          <img src="/logo-icon-light.png" alt="Phanna Ty" class="h-8 w-auto" />
        </RouterLink>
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
    <main class="relative z-10 pt-14 pb-20 sm:pb-0">
      <RouterView v-slot="{ Component }">
        <Transition name="page" mode="out-in">
          <component :is="Component" :key="route.path" />
        </Transition>
      </RouterView>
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
            isActive(link.to) ? 'text-violet-400' : 'text-gray-500'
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
import { ref, onMounted, onUnmounted } from 'vue'
import { RouterLink, RouterView, useRoute } from 'vue-router'
import { HugeiconsIcon } from '@hugeicons/vue'
import {
  Home01Icon,
  Building01Icon,
  RocketIcon,
  Settings01Icon,
  Mail01Icon,
} from '@hugeicons/core-free-icons'

// ── Nav ───────────────────────────────────────────────────────────────────────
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

// ── Particle network ──────────────────────────────────────────────────────────
const canvasEl    = ref(null)
const spotlightEl = ref(null)

const PARTICLE_COUNT = 65
const CONNECT_DIST   = 120
const MOUSE_DIST     = 180

let mouse     = { x: -3000, y: -3000 }
let particles = []
let rafId     = null

function makeParticle(w, h) {
  return {
    x:  Math.random() * w,
    y:  Math.random() * h,
    vx: (Math.random() - 0.5) * 0.3,
    vy: (Math.random() - 0.5) * 0.3,
    r:  Math.random() * 1.1 + 0.5,
  }
}

function initCanvas() {
  const canvas = canvasEl.value
  if (!canvas) return
  canvas.width  = window.innerWidth
  canvas.height = window.innerHeight
  particles = Array.from({ length: PARTICLE_COUNT }, () =>
    makeParticle(canvas.width, canvas.height)
  )
}

function draw() {
  const canvas = canvasEl.value
  if (!canvas) return
  const ctx = canvas.getContext('2d')
  const W   = canvas.width
  const H   = canvas.height
  const mx  = mouse.x
  const my  = mouse.y

  ctx.clearRect(0, 0, W, H)

  for (let i = 0; i < particles.length; i++) {
    const p = particles[i]

    // Line → cursor
    const dxm = mx - p.x
    const dym = my - p.y
    const dm  = Math.sqrt(dxm * dxm + dym * dym)
    if (dm < MOUSE_DIST) {
      const a = (1 - dm / MOUSE_DIST) * 0.45
      ctx.beginPath()
      ctx.moveTo(p.x, p.y)
      ctx.lineTo(mx, my)
      ctx.strokeStyle = `rgba(167,139,250,${a})`
      ctx.lineWidth = 0.7
      ctx.stroke()
    }

    // Lines between nearby particles
    for (let j = i + 1; j < particles.length; j++) {
      const q  = particles[j]
      const dx = q.x - p.x
      const dy = q.y - p.y
      const d  = Math.sqrt(dx * dx + dy * dy)
      if (d < CONNECT_DIST) {
        const a = (1 - d / CONNECT_DIST) * 0.11
        ctx.beginPath()
        ctx.moveTo(p.x, p.y)
        ctx.lineTo(q.x, q.y)
        ctx.strokeStyle = `rgba(167,139,250,${a})`
        ctx.lineWidth = 0.5
        ctx.stroke()
      }
    }

    // Dot
    ctx.beginPath()
    ctx.arc(p.x, p.y, p.r, 0, Math.PI * 2)
    ctx.fillStyle = 'rgba(167,139,250,0.28)'
    ctx.fill()

    // Move & bounce
    p.x += p.vx
    p.y += p.vy
    if (p.x < 0 || p.x > W) p.vx *= -1
    if (p.y < 0 || p.y > H) p.vy *= -1
  }

  rafId = requestAnimationFrame(draw)
}

function onMouseMove(e) {
  mouse.x = e.clientX
  mouse.y = e.clientY
  if (spotlightEl.value) {
    spotlightEl.value.style.background =
      `radial-gradient(340px circle at ${e.clientX}px ${e.clientY}px, rgba(124,58,237,0.06), transparent 70%)`
  }
}

function onMouseLeave() {
  mouse.x = -3000
  mouse.y = -3000
  if (spotlightEl.value) spotlightEl.value.style.background = 'none'
}

function onResize() {
  initCanvas()
}

onMounted(() => {
  initCanvas()
  draw()
  window.addEventListener('resize', onResize)
})

onUnmounted(() => {
  if (rafId) cancelAnimationFrame(rafId)
  window.removeEventListener('resize', onResize)
})
</script>
