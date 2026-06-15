<template>
  <div class="min-h-screen bg-[#031b4e] text-white">
    <div class="max-w-4xl mx-auto px-6 py-16">
      <h1 class="text-3xl font-bold mb-12 text-white">Skills</h1>

      <div v-if="loading" class="flex justify-center py-24">
        <div class="animate-spin rounded-full h-12 w-12 border-t-2 border-blue-500"></div>
      </div>

      <div v-else class="grid sm:grid-cols-2 gap-6">
        <div
          v-for="category in skills"
          :key="category.id"
          class="bg-white/5 border border-white/10 rounded-xl p-6"
        >
          <h2 class="text-sm font-mono text-blue-400 uppercase tracking-widest mb-4">
            {{ category.name }}
          </h2>
          <div class="flex flex-wrap gap-2">
            <span
              v-for="item in category.items"
              :key="item"
              class="px-3 py-1.5 bg-white/5 hover:bg-white/10 border border-white/10 text-gray-200 rounded-lg text-sm transition-colors"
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
import { ref, onMounted } from 'vue'
import { getSkills } from '@/api/portfolio'

const skills = ref([])
const loading = ref(true)

onMounted(async () => {
  try {
    const res = await getSkills()
    skills.value = res.data
  } finally {
    loading.value = false
  }
})
</script>
