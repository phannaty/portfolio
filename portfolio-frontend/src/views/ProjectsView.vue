<template>
  <div class="relative min-h-screen text-white overflow-hidden">

    <!-- Dot grid -->
    <div
      class="pointer-events-none absolute inset-0 opacity-25"
      style="background-image: radial-gradient(circle, rgba(255,255,255,0.06) 1px, transparent 1px); background-size: 28px 28px;"
    />

    <!-- Atmospheric glows -->
    <div class="pointer-events-none absolute inset-0">
      <div class="absolute -top-32 -right-32 w-[500px] h-[500px] bg-violet-700/8 blur-[120px] rounded-full" />
      <div class="absolute bottom-0 left-0 w-[400px] h-[400px] bg-violet-800/10 blur-[100px] rounded-full" />
    </div>

    <div class="relative z-10 max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 pt-8 sm:pt-12 lg:pt-16 pb-24">

      <!-- Header -->
      <div class="mb-12 sm:mb-16">
        <div class="inline-flex items-center gap-2 px-3 py-1.5 rounded-full border border-violet-400/20 bg-violet-500/8 text-violet-300/80 text-xs font-medium mb-5 fade-up">
          <HugeiconsIcon :icon="RocketIcon" :size="11" />
          Portfolio
        </div>
        <h1 class="text-[42px] sm:text-5xl lg:text-6xl font-black tracking-tighter leading-[0.9] mb-4 bg-gradient-to-br from-white via-violet-50 to-violet-300 bg-clip-text text-transparent fade-up d-1">
          Projects
        </h1>
        <p class="text-gray-500 text-sm sm:text-base max-w-md fade-up d-2">
          Products and platforms I built from idea to production.
        </p>
      </div>

      <!-- Loading -->
      <div v-if="loading" class="flex justify-center py-24">
        <div class="animate-spin rounded-full h-10 w-10 border-t-2 border-violet-400"></div>
      </div>

      <!-- Projects grid -->
      <div v-else class="grid gap-5">
        <div
          v-for="(project, i) in projects"
          :key="project.id"
          data-reveal
          :data-delay="Math.min(i + 1, 5)"
          class="group bg-white/4 border border-white/8 hover:border-violet-400/30 rounded-2xl p-5 sm:p-6 transition-all duration-300 hover:-translate-y-1 hover:shadow-xl hover:shadow-violet-900/20 hover:bg-white/6"
        >
          <!-- Top: name + link + period -->
          <div class="flex flex-wrap items-start justify-between gap-3 mb-4">
            <div class="min-w-0">
              <div class="flex flex-wrap items-center gap-2.5 mb-1">
                <h2 class="text-xl font-bold text-white">{{ project.name }}</h2>
                <a
                  v-if="project.url"
                  :href="`https://${project.url}`"
                  target="_blank"
                  class="flex items-center gap-1 text-violet-400/70 hover:text-violet-300 text-xs font-medium transition-colors"
                >
                  <HugeiconsIcon :icon="ArrowUpRight01Icon" :size="12" />
                  {{ project.url }}
                </a>
              </div>
              <!-- App store badges -->
              <div v-if="project.appStoreUrl || project.playStoreUrl" class="flex flex-wrap gap-2 mt-2 mb-1.5">
                <a v-if="project.appStoreUrl" :href="project.appStoreUrl" target="_blank"
                  class="flex items-center gap-1.5 px-3 py-1 bg-white/5 border border-white/10 hover:border-violet-400/30 hover:bg-white/10 rounded-lg text-xs text-gray-300 hover:text-white transition-all">
                  <HugeiconsIcon :icon="AppStoreIcon" :size="12" class="text-violet-300" /> App Store
                </a>
                <a v-if="project.playStoreUrl" :href="project.playStoreUrl" target="_blank"
                  class="flex items-center gap-1.5 px-3 py-1 bg-white/5 border border-white/10 hover:border-green-400/30 hover:bg-white/10 rounded-lg text-xs text-gray-300 hover:text-white transition-all">
                  <HugeiconsIcon :icon="PlayStoreIcon" :size="12" class="text-green-400" /> Google Play
                </a>
              </div>
              <p class="text-violet-400/70 text-sm">{{ project.role }}</p>
            </div>
            <span class="text-gray-600 text-xs font-mono shrink-0 mt-0.5">{{ project.period }}</span>
          </div>

          <!-- Stack tags -->
          <div class="flex flex-wrap gap-1.5 mb-4">
            <span
              v-for="tech in project.stack"
              :key="tech"
              class="px-2.5 py-1 bg-white/5 border border-white/8 hover:border-violet-400/25 text-gray-400 rounded-lg text-xs font-mono transition-colors cursor-default"
            >
              {{ tech }}
            </span>
          </div>

          <!-- Highlights -->
          <ul class="space-y-2">
            <li v-for="(h, j) in project.highlights" :key="j" class="flex gap-2.5 text-sm text-gray-400 leading-relaxed">
              <span class="text-violet-500/70 mt-0.5 shrink-0"><HugeiconsIcon :icon="ArrowRight01Icon" :size="13" /></span>
              <span>{{ h }}</span>
            </li>
          </ul>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { HugeiconsIcon } from '@hugeicons/vue'
import { ArrowRight01Icon, ArrowUpRight01Icon, RocketIcon, AppStoreIcon, PlayStoreIcon } from '@hugeicons/core-free-icons'
import { getProjects } from '@/api/portfolio'
import { useReveal } from '@/composables/useReveal'

const { observe } = useReveal()
const projects = ref([])
const loading  = ref(true)

onMounted(async () => {
  try {
    const res = await getProjects()
    projects.value = res.data
  } finally {
    loading.value = false
    await nextTick()
    observe()
  }
})
</script>
