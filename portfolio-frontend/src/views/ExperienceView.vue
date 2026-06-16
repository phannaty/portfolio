<template>
  <div class="relative min-h-screen text-white overflow-hidden">

    <!-- Dot grid -->
    <div
      class="pointer-events-none absolute inset-0 opacity-25"
      style="background-image: radial-gradient(circle, rgba(255,255,255,0.06) 1px, transparent 1px); background-size: 28px 28px;"
    />

    <!-- Atmospheric glows -->
    <div class="pointer-events-none absolute inset-0">
      <div class="absolute -top-32 left-1/4 w-[500px] h-[500px] bg-violet-700/8 blur-[120px] rounded-full" />
      <div class="absolute bottom-0 -right-32 w-[400px] h-[400px] bg-violet-800/10 blur-[100px] rounded-full" />
    </div>

    <div class="relative z-10 max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 pt-8 sm:pt-12 lg:pt-16 pb-24">

      <!-- Header -->
      <div class="mb-12 sm:mb-16">
        <div class="inline-flex items-center gap-2 px-3 py-1.5 rounded-full border border-violet-400/20 bg-violet-500/8 text-violet-300/80 text-xs font-medium mb-5 fade-up">
          <HugeiconsIcon :icon="Building01Icon" :size="11" />
          Career timeline
        </div>
        <h1 class="text-[42px] sm:text-5xl lg:text-6xl font-black tracking-tighter leading-[0.9] mb-4 bg-gradient-to-br from-white via-violet-50 to-violet-300 bg-clip-text text-transparent fade-up d-1">
          Experience
        </h1>
        <p class="text-gray-500 text-sm sm:text-base max-w-md fade-up d-2">
          10+ years building products across banking, fintech, and e-commerce in Southeast Asia.
        </p>
      </div>

      <!-- Loading -->
      <div v-if="loading" class="flex justify-center py-24">
        <div class="animate-spin rounded-full h-10 w-10 border-t-2 border-violet-400"></div>
      </div>

      <!-- Timeline -->
      <div v-else class="relative">
        <!-- Vertical line -->
        <div class="absolute left-[15px] sm:left-5 top-3 bottom-3 w-px bg-gradient-to-b from-violet-500/40 via-violet-400/20 to-transparent" />

        <div class="space-y-8">
          <div
            v-for="(exp, i) in experiences"
            :key="exp.id"
            data-reveal
            :data-delay="Math.min(i + 1, 6)"
            class="relative pl-10 sm:pl-14 group"
          >
            <!-- Timeline dot -->
            <div class="absolute left-0 sm:left-1 top-1.5 w-[30px] sm:w-9 h-[30px] sm:h-9 rounded-full bg-[#031b4e] border-2 flex items-center justify-center transition-all duration-300"
              :class="exp.current ? 'border-violet-400 shadow-[0_0_12px_rgba(167,139,250,0.4)]' : 'border-white/20 group-hover:border-violet-400/50'"
            >
              <div class="w-2 h-2 rounded-full transition-colors duration-300"
                :class="exp.current ? 'bg-violet-400 animate-pulse' : 'bg-white/30 group-hover:bg-violet-400/60'"
              />
            </div>

            <!-- Entry card -->
            <div class="bg-white/4 border border-white/8 hover:border-white/16 rounded-2xl p-5 sm:p-6 transition-all duration-300 hover:-translate-y-0.5 hover:shadow-lg hover:shadow-violet-900/15">
              <!-- Top row -->
              <div class="flex flex-wrap items-start justify-between gap-2 mb-4">
                <div>
                  <h2 class="text-lg sm:text-xl font-bold text-white leading-tight">{{ exp.role }}</h2>
                  <p class="text-violet-400/80 text-sm font-medium mt-0.5">{{ exp.company }}</p>
                </div>
                <div class="flex items-center gap-2 shrink-0">
                  <span v-if="exp.current" class="flex items-center gap-1.5 px-2.5 py-1 rounded-full bg-green-500/10 border border-green-500/20 text-green-400 text-xs font-medium">
                    <span class="w-1.5 h-1.5 rounded-full bg-green-400 animate-pulse" />
                    Current
                  </span>
                  <span class="text-gray-600 text-xs font-mono">{{ exp.periodStart }} — {{ exp.periodEnd }}</span>
                </div>
              </div>

              <!-- Responsibilities -->
              <ul class="space-y-2">
                <li v-for="(item, j) in exp.responsibilities" :key="j" class="flex gap-2.5 text-sm text-gray-400 leading-relaxed">
                  <span class="text-violet-500/70 mt-0.5 shrink-0">
                    <HugeiconsIcon :icon="ArrowRight01Icon" :size="13" />
                  </span>
                  <span>{{ item }}</span>
                </li>
              </ul>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { HugeiconsIcon } from '@hugeicons/vue'
import { ArrowRight01Icon, Building01Icon } from '@hugeicons/core-free-icons'
import { getExperiences } from '@/api/portfolio'
import { useReveal } from '@/composables/useReveal'

const { observe } = useReveal()
const experiences = ref([])
const loading     = ref(true)

onMounted(async () => {
  try {
    const res = await getExperiences()
    experiences.value = res.data
  } finally {
    loading.value = false
    await nextTick()
    observe()
  }
})
</script>
