<template>
  <div class="min-h-screen bg-[#031b4e] text-white">
    <div class="max-w-4xl mx-auto px-6 py-16">
      <h1 class="text-3xl font-bold mb-12 text-white">Experience</h1>

      <div v-if="loading" class="flex justify-center py-24">
        <div class="animate-spin rounded-full h-12 w-12 border-t-2 border-blue-500"></div>
      </div>

      <div v-else class="space-y-12">
        <div v-for="exp in experiences" :key="exp.id" class="border-l-2 border-blue-700 pl-8 relative">
          <!-- Timeline dot -->
          <div class="absolute -left-[9px] top-1 w-4 h-4 rounded-full bg-blue-600 border-2 border-gray-950"></div>

          <div class="flex flex-wrap items-start justify-between gap-2 mb-3">
            <div>
              <h2 class="text-xl font-semibold text-white">{{ exp.role }}</h2>
              <p class="text-blue-400 font-medium">{{ exp.company }}</p>
            </div>
            <span class="text-gray-500 text-sm font-mono whitespace-nowrap">
              {{ exp.periodStart }} — {{ exp.periodEnd }}
              <span v-if="exp.current" class="ml-2 px-2 py-0.5 bg-green-900/40 text-green-400 border border-green-700 rounded-full text-xs">
                Current
              </span>
            </span>
          </div>

          <ul class="space-y-2">
            <li
              v-for="(item, i) in exp.responsibilities"
              :key="i"
              class="text-gray-400 text-sm leading-relaxed flex gap-2"
            >
              <span class="text-blue-500 mt-0.5 shrink-0"><HugeiconsIcon :icon="ArrowRight01Icon" :size="14" /></span>
              <span>{{ item }}</span>
            </li>
          </ul>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { HugeiconsIcon } from '@hugeicons/vue'
import { ArrowRight01Icon } from '@hugeicons/core-free-icons'
import { getExperiences } from '@/api/portfolio'

const experiences = ref([])
const loading = ref(true)

onMounted(async () => {
  try {
    const res = await getExperiences()
    experiences.value = res.data
  } finally {
    loading.value = false
  }
})
</script>
