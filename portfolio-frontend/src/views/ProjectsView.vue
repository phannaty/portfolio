<template>
  <div class="min-h-screen bg-[#031b4e] text-white">
    <div class="max-w-4xl mx-auto px-6 py-16">
      <h1 class="text-3xl font-bold mb-12 text-white">Projects</h1>

      <div v-if="loading" class="flex justify-center py-24">
        <div class="animate-spin rounded-full h-12 w-12 border-t-2 border-blue-500"></div>
      </div>

      <div v-else class="grid gap-6">
        <div
          v-for="project in projects"
          :key="project.id"
          class="bg-white/5 hover:bg-white/8 border border-white/10 hover:border-blue-400/40 rounded-xl p-6 transition-colors"
        >
          <div class="flex flex-wrap items-start justify-between gap-3 mb-4">
            <div>
              <div class="flex flex-wrap items-center gap-2 mb-1">
                <h2 class="text-xl font-semibold">{{ project.name }}</h2>
                <a
                  v-if="project.url"
                  :href="`https://${project.url}`"
                  target="_blank"
                  class="flex items-center gap-1 text-blue-400 hover:text-blue-300 text-sm transition-colors"
                >
                  <HugeiconsIcon :icon="ArrowUpRight01Icon" :size="13" /> {{ project.url }}
                </a>
              </div>
              <!-- App store badges -->
              <div v-if="project.appStoreUrl || project.playStoreUrl" class="flex flex-wrap gap-2 mt-2 mb-1">
                <a
                  v-if="project.appStoreUrl"
                  :href="project.appStoreUrl"
                  target="_blank"
                  class="flex items-center gap-1.5 px-3 py-1 bg-white/5 border border-white/10 hover:border-blue-400/40 hover:bg-white/10 rounded-lg text-xs text-gray-300 hover:text-white transition-all"
                >
                  <HugeiconsIcon :icon="AppStoreIcon" :size="13" class="text-blue-300" /> App Store
                </a>
                <a
                  v-if="project.playStoreUrl"
                  :href="project.playStoreUrl"
                  target="_blank"
                  class="flex items-center gap-1.5 px-3 py-1 bg-white/5 border border-white/10 hover:border-green-400/40 hover:bg-white/10 rounded-lg text-xs text-gray-300 hover:text-white transition-all"
                >
                  <HugeiconsIcon :icon="PlayStoreIcon" :size="13" class="text-green-400" /> Google Play
                </a>
              </div>
              <p class="text-blue-400 text-sm">{{ project.role }}</p>
            </div>
            <span class="text-gray-500 text-sm font-mono">{{ project.period }}</span>
          </div>

          <!-- Tech stack tags -->
          <div class="flex flex-wrap gap-2 mb-4">
            <span
              v-for="tech in project.stack"
              :key="tech"
              class="px-2 py-1 bg-white/5 border border-white/10 text-gray-300 rounded text-xs font-mono"
            >
              {{ tech }}
            </span>
          </div>

          <!-- Highlights -->
          <ul class="space-y-1">
            <li
              v-for="(highlight, i) in project.highlights"
              :key="i"
              class="text-gray-400 text-sm leading-relaxed flex gap-2"
            >
              <span class="text-blue-500 mt-0.5 shrink-0"><HugeiconsIcon :icon="ArrowRight01Icon" :size="14" /></span>
              <span>{{ highlight }}</span>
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
import { ArrowRight01Icon, ArrowUpRight01Icon, AppStoreIcon, PlayStoreIcon } from '@hugeicons/core-free-icons'
import { getProjects } from '@/api/portfolio'

const projects = ref([])
const loading = ref(true)

onMounted(async () => {
  try {
    const res = await getProjects()
    projects.value = res.data
  } finally {
    loading.value = false
  }
})
</script>
