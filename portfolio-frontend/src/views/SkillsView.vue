<template>
  <div class="page">
    <h1 class="page-title">Skills</h1>
    <p class="page-intro">The tools I use to build, ship and maintain software.</p>

    <LoadState :loading="loading" :failed="failed">
      <dl class="mt-10 flex flex-wrap gap-5">
        <div v-for="category in skills" :key="category.id" class="glass p-7 flex-[1_1_19rem]">
          <dt class="font-title font-bold text-2xl">{{ category.name }}</dt>
          <dd>
            <ul class="mt-5 flex flex-wrap gap-2">
              <li v-for="item in category.items" :key="item" class="chip">{{ item }}</li>
            </ul>
          </dd>
        </div>
      </dl>
    </LoadState>
  </div>
</template>

<script setup>
import { getSkills } from '@/api/portfolio'
import { useLoad } from '@/composables/useLoad'
import LoadState from '@/components/LoadState.vue'

const { data: skills, loading, failed } = useLoad(getSkills, [])
</script>
