<template>
  <div class="page">
    <h1 class="page-title">Skills</h1>
    <p class="page-intro">The tools I use to build, ship and maintain software.</p>

    <LoadState :loading="loading" :failed="failed">
      <dl class="mt-12 divide-y divide-navy/15 border-t border-navy/15">
        <div v-for="category in skills" :key="category.id" class="py-7 grid md:grid-cols-[19rem_1fr] gap-x-10 gap-y-3">
          <dt class="font-title font-bold text-xl">{{ category.name }}</dt>
          <dd>
            <ul class="grid sm:grid-cols-2 lg:grid-cols-3 gap-x-8 gap-y-2 text-lg">
              <li v-for="item in category.items" :key="item">{{ item }}</li>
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
