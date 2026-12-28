<template>
  <div class="page">
    <h1 class="page-title">Projects</h1>
    <p class="page-intro">Products and platforms I built or helped build, and my part in each one.</p>

    <LoadState :loading="loading" :failed="failed">
      <ul class="mt-12 divide-y divide-navy/15 border-t border-navy/15">
        <li v-for="project in projects" :key="project.id" class="py-10 grid md:grid-cols-[19rem_1fr] gap-x-10 gap-y-5">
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
            <p class="mt-5 max-w-2xl"><span class="font-semibold">Built with:</span> {{ project.stack.join(', ') }}</p>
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
