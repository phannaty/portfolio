<template>
  <div class="relative min-h-screen text-white overflow-hidden">

    <!-- Dot grid -->
    <div
      class="pointer-events-none absolute inset-0 opacity-25"
      style="background-image: radial-gradient(circle, rgba(255,255,255,0.06) 1px, transparent 1px); background-size: 28px 28px;"
    />

    <!-- Atmospheric glows -->
    <div class="pointer-events-none absolute inset-0">
      <div class="absolute top-0 right-0 w-[450px] h-[450px] bg-violet-600/8 blur-[110px] rounded-full" />
      <div class="absolute bottom-0 -left-20 w-[400px] h-[400px] bg-violet-800/10 blur-[100px] rounded-full" />
    </div>

    <div class="relative z-10 max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 pt-8 sm:pt-12 lg:pt-16 pb-24">

      <!-- Header -->
      <div class="mb-12 sm:mb-16">
        <div class="inline-flex items-center gap-2 px-3 py-1.5 rounded-full border border-violet-400/20 bg-violet-500/8 text-violet-300/80 text-xs font-medium mb-5 fade-up">
          <HugeiconsIcon :icon="Settings01Icon" :size="11" />
          Technical proficiency
        </div>
        <h1 class="text-[42px] sm:text-5xl lg:text-6xl font-black tracking-tighter leading-[0.9] mb-4 bg-gradient-to-br from-white via-violet-50 to-violet-300 bg-clip-text text-transparent fade-up d-1">
          Skills
        </h1>
        <p class="text-gray-500 text-sm sm:text-base max-w-md fade-up d-2">
          Backend, frontend, mobile, and infrastructure — across 10+ years of production software.
        </p>
      </div>

      <!-- Loading -->
      <div v-if="loading" class="flex justify-center py-24">
        <div class="animate-spin rounded-full h-10 w-10 border-t-2 border-violet-400"></div>
      </div>

      <!-- Skills grid -->
      <div v-else class="grid sm:grid-cols-2 gap-4 sm:gap-5">
        <div
          v-for="(category, i) in skills"
          :key="category.id"
          data-reveal
          :data-delay="Math.min(i + 1, 6)"
          class="group bg-white/4 border border-white/8 hover:border-white/16 rounded-2xl p-5 sm:p-6 transition-all duration-300 hover:-translate-y-0.5 hover:shadow-lg hover:shadow-violet-900/15"
        >
          <!-- Category label -->
          <div class="flex items-center gap-2.5 mb-5">
            <div class="w-1.5 h-1.5 rounded-full bg-violet-400/60 shrink-0" />
            <h2 class="text-xs font-mono text-violet-400/70 uppercase tracking-widest">
              {{ category.name }}
            </h2>
            <span class="ml-auto text-[10px] text-gray-700 font-mono tabular-nums">
              {{ category.items.length }}
            </span>
          </div>

          <!-- Tags -->
          <div class="flex flex-wrap gap-2">
            <span
              v-for="(item, j) in category.items"
              :key="item"
              class="px-3 py-1.5 bg-white/5 hover:bg-violet-500/10 border border-white/8 hover:border-violet-400/30 text-gray-300 hover:text-white rounded-xl text-sm transition-all cursor-default"
              :style="{ transitionDelay: `${j * 20}ms` }"
            >
              {{ item }}
            </span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { HugeiconsIcon } from '@hugeicons/vue'
import { Settings01Icon } from '@hugeicons/core-free-icons'
import { getSkills } from '@/api/portfolio'
import { useReveal } from '@/composables/useReveal'

const { observe } = useReveal()
const skills  = ref([])
const loading = ref(true)

onMounted(async () => {
  try {
    const res = await getSkills()
    skills.value = res.data
  } finally {
    loading.value = false
    await nextTick()
    observe()
  }
})
</script>
