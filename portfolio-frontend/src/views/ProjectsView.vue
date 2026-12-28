<template>
  <div class="page">
    <h1 class="page-title">Projects</h1>
    <p class="page-intro">Products and platforms I built or helped build, and my part in each one.</p>

    <LoadState :loading="loading" :failed="failed">
      <ul class="mt-10 grid gap-5">
        <li v-for="project in projects" :key="project.id" class="glass p-7 sm:p-10 grid md:grid-cols-[17rem_1fr] gap-x-10 gap-y-6">
          <div class="self-start">
            <h2 class="text-2xl">{{ project.name }}</h2>
            <p class="mt-2 font-semibold">{{ project.role }}</p>
            <p>{{ project.period }}</p>
            <p v-if="project.url || project.appStoreUrl || project.playStoreUrl" class="mt-3 flex flex-wrap gap-x-5 gap-y-2">
              <a v-if="project.url" :href="`https://${project.url}`" target="_blank" rel="noopener" class="link">{{ project.url }}</a>
              <a v-if="project.appStoreUrl" :href="project.appStoreUrl" target="_blank" rel="noopener" class="link">App Store</a>
              <a v-if="project.playStoreUrl" :href="project.playStoreUrl" target="_blank" rel="noopener" class="link">Google Play</a>
            </p>
          </div>
          <div>
            <ul class="bullets">
              <li v-for="item in project.highlights" :key="item">{{ item }}</li>
            </ul>
            <ul aria-label="Built with" class="mt-6 flex flex-wrap gap-2">
              <li v-for="tool in project.stack" :key="tool" class="chip">{{ tool }}</li>
            </ul>
          </div>
        </li>
      </ul>
    </LoadState>
  </div>
</template>

<script setup>
import { getProjects } from '@/api/portfolio'
import { useLoad } from '@/composables/useLoad'
import LoadState from '@/components/LoadState.vue'

const { data: projects, loading, failed } = useLoad(getProjects, [])
</script>
