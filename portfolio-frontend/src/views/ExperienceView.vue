<template>
  <div class="page">
    <h1 class="page-title">Experience</h1>
    <p class="page-intro">10+ years building software for banking, e-commerce and small businesses.</p>

    <LoadState :loading="loading" :failed="failed">
      <ol class="mt-12 divide-y divide-navy/15 border-t border-navy/15">
        <li v-for="exp in experiences" :key="exp.id" class="py-10 grid md:grid-cols-[19rem_1fr] gap-x-10 gap-y-5">
          <div class="md:sticky md:top-24 self-start">
            <h2 class="text-2xl">{{ exp.role }}</h2>
            <p class="mt-2 font-semibold">{{ exp.company }}</p>
            <p>{{ exp.periodStart }} to {{ exp.current ? 'now' : exp.periodEnd }}</p>
          </div>
          <ul class="bullets">
            <li v-for="item in exp.responsibilities" :key="item">{{ item }}</li>
          </ul>
        </li>
      </ol>
    </LoadState>
  </div>
</template>

<script setup>
import { getExperiences } from '@/api/portfolio'
import { useLoad } from '@/composables/useLoad'
import LoadState from '@/components/LoadState.vue'

const { data: experiences, loading, failed } = useLoad(getExperiences, [])
</script>
