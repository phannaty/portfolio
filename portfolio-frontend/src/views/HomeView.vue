<template>
  <div class="wrap grid gap-5 pb-4">
    <!-- Intro -->
    <section class="pt-10 sm:pt-16 pb-10 sm:pb-14 grid md:grid-cols-[1fr_21rem] gap-10 md:gap-14 items-center">
      <div>
        <p class="text-lg font-semibold">Phanna Ty, Full-stack Developer</p>
        <h1 class="mt-4 text-[2.5rem] sm:text-6xl tracking-[-0.03em]">
          I build web and mobile systems for <span class="text-accent">banking</span> and business.
        </h1>
        <p class="mt-6 text-lg max-w-xl">
          I have 10+ years with Laravel, Vue.js and Flutter. Most recently I was Web Development
          Manager at HH Bank, where I built the Staff Portal and connected it to core banking.
        </p>
        <p class="mt-4 text-lg max-w-xl">
          I'm open to new roles in fintech and digital banking.
        </p>
        <div class="mt-8 flex flex-wrap items-center gap-3">
          <RouterLink to="/contact" class="btn-primary">Contact me</RouterLink>
          <RouterLink to="/projects" class="btn-quiet !px-6 !py-3">See my projects</RouterLink>
        </div>
      </div>
      <div class="glass order-first md:order-none w-36 md:w-full p-2 md:p-3.5 md:!rounded-[2.25rem]">
        <img
          src="/profile.jpeg" alt="Phanna Ty" width="852" height="1280"
          class="w-full aspect-square md:aspect-[4/5] object-cover object-[center_12%] rounded-[1.35rem] md:rounded-[1.5rem]"
        />
      </div>
    </section>

    <!-- Selected work -->
    <section>
      <div class="mb-6 flex flex-wrap items-center justify-between gap-4">
        <h2 class="text-3xl sm:text-4xl">Selected work</h2>
        <RouterLink to="/projects" class="btn-quiet">All projects</RouterLink>
      </div>
      <LoadState :loading="loading" :failed="failed">
        <ul class="grid md:grid-cols-2 gap-5">
          <li
            v-for="(project, i) in selected" :key="project.id"
            class="glass p-7" :class="{ 'md:row-span-2 md:p-10 md:flex md:flex-col md:justify-end': i === 0 }"
          >
            <h3 :class="i === 0 ? 'text-2xl md:text-4xl' : 'text-2xl'">{{ project.name }}</h3>
            <p class="mt-2 font-semibold">{{ project.role }}</p>
            <p>{{ project.period }}</p>
            <p class="mt-4" :class="{ 'md:text-lg': i === 0 }">{{ project.highlights[0] }}</p>
          </li>
        </ul>
      </LoadState>
    </section>

    <!-- Serei POS -->
    <section class="glass-navy p-7 sm:p-10 grid md:grid-cols-[17rem_1fr] gap-8 md:gap-12 items-center">
      <div class="bg-paper rounded-3xl grid place-items-center w-36 md:w-full aspect-square">
        <img src="/logo-icon-light.png" alt="Serei POS logo" class="w-20 md:w-36" />
      </div>
      <div>
        <h2 class="text-3xl sm:text-4xl">Serei POS, my own product</h2>
        <p class="mt-5 text-lg max-w-2xl">
          A point-of-sale system for car washes, salons, auto shops and cafés. It replaces
          notebooks and spreadsheets with sales, appointments, inventory, staff management and
          reports, and takes ABA PayWay QR payments.
        </p>
        <p class="mt-4 text-lg max-w-2xl">
          I run all of it: the Laravel and Vue code, the servers, and customer support.
        </p>
        <a href="https://pos.serei.me" target="_blank" rel="noopener" class="mt-6 inline-block link font-semibold">Visit pos.serei.me</a>
      </div>
    </section>

    <!-- Operations -->
    <section class="glass p-7 sm:p-10">
      <h2 class="text-3xl sm:text-4xl">I also keep it running</h2>
      <dl class="mt-8 grid sm:grid-cols-2 lg:grid-cols-3 gap-x-10 gap-y-9">
        <div v-for="item in operations" :key="item.title">
          <dt class="font-title font-bold text-lg flex items-center gap-3">
            <span class="icon-tile"><HugeiconsIcon :icon="item.icon" :size="22" /></span>
            {{ item.title }}
          </dt>
          <dd class="mt-3">{{ item.desc }}</dd>
        </div>
      </dl>
    </section>

    <div class="grid md:grid-cols-2 gap-5">
      <!-- Code sample -->
      <section class="glass p-7 sm:p-10 flex flex-col items-start">
        <h2 class="text-2xl sm:text-3xl">This site is a code sample</h2>
        <p class="mt-4 mb-7">
          It is my first Java project, built to learn Spring Boot after 10 years of Laravel.
          The API uses Java 17, Spring Boot 3.5, Spring Security with JWT, Flyway and MySQL.
          The pages use Vue 3, Vite and Tailwind CSS.
        </p>
        <a href="https://github.com/phannaty/portfolio" target="_blank" rel="noopener" class="mt-auto btn-quiet">Read the code on GitHub</a>
      </section>
      <section class="glass-navy p-7 sm:p-10 flex flex-col items-start">
        <h2 class="text-2xl sm:text-3xl">Are you hiring?</h2>
        <p class="mt-4 mb-7 text-lg">Tell me about the role and your team. I reply within 24 hours.</p>
        <RouterLink to="/contact" class="mt-auto btn-primary">Contact me</RouterLink>
      </section>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { RouterLink } from 'vue-router'
import { HugeiconsIcon } from '@hugeicons/vue'
import {
  CloudServerIcon, ServerStack01Icon, Activity01Icon, Shield01Icon, Mail01Icon, HardDriveIcon,
} from '@hugeicons/core-free-icons'
import { getProjects } from '@/api/portfolio'
import { useLoad } from '@/composables/useLoad'
import LoadState from '@/components/LoadState.vue'

const { data: projects, loading, failed } = useLoad(getProjects, [])

// Serei POS has its own section below
const selected = computed(() => projects.value.filter((p) => p.name !== 'Serei POS').slice(0, 3))

const operations = [
  { icon: CloudServerIcon, title: 'Cloud servers',         desc: 'I set up and manage 6+ live production environments on AWS and DigitalOcean.' },
  { icon: ServerStack01Icon, title: 'Linux and web servers', desc: 'I run Ubuntu servers with Nginx, HTTPS and virtual hosts, and tune them for speed.' },
  { icon: Activity01Icon, title: 'Releases and incidents', desc: 'I handle deployments, uptime monitoring, incident response and security updates.' },
  { icon: Shield01Icon, title: 'Bank recovery team',    desc: "I was part of the bank's business continuity team, restoring core systems quickly during activations." },
  { icon: Mail01Icon, title: 'Company email',         desc: 'I set up and maintained mail servers for 500+ staff.' },
  { icon: HardDriveIcon, title: 'Self-hosted storage',   desc: 'I configured Synology servers for company web hosting, backups and files.' },
]
</script>
