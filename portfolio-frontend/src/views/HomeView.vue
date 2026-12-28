<template>
  <div>
    <!-- Intro -->
    <section class="max-w-[68rem] mx-auto px-5 pt-10 sm:pt-16 pb-16 grid md:grid-cols-[1fr_19rem] gap-10 md:gap-14 items-center">
      <div>
        <p class="text-lg font-semibold">Phanna Ty, Full-stack Developer</p>
        <h1 class="mt-4 text-[2.5rem] sm:text-6xl tracking-tight">
          I build web and mobile systems for <span class="text-accent">banking</span> and business.
        </h1>
        <p class="mt-6 text-lg max-w-xl">
          I have 10+ years with Laravel, Vue.js and Flutter. Most recently I was Web Development
          Manager at HH Bank, where I built the Staff Portal and connected it to core banking.
        </p>
        <p class="mt-4 text-lg max-w-xl">
          I'm open to new roles in fintech and digital banking.
        </p>
        <div class="mt-8 flex flex-wrap items-center gap-x-7 gap-y-4">
          <RouterLink to="/contact" class="btn-primary">Contact me</RouterLink>
          <RouterLink to="/projects" class="link font-semibold">See my projects</RouterLink>
        </div>
      </div>
      <img
        src="/profile.jpeg" alt="Phanna Ty" width="852" height="1280"
        class="order-first md:order-none w-32 md:w-full aspect-square md:aspect-[4/5] object-cover object-[center_12%] rounded-2xl"
      />
    </section>

    <!-- Selected work -->
    <section class="bg-white border-y border-navy/15">
      <div class="max-w-[68rem] mx-auto px-5 py-16">
        <h2 class="text-3xl sm:text-4xl">Selected work</h2>
        <LoadState :loading="loading" :failed="failed">
          <ul class="mt-8 divide-y divide-navy/15">
            <li v-for="project in selected" :key="project.id" class="py-7 grid md:grid-cols-[19rem_1fr] gap-x-10 gap-y-2">
              <div>
                <h3 class="text-xl">{{ project.name }}</h3>
                <p class="mt-1">{{ project.role }}</p>
                <p>{{ project.period }}</p>
              </div>
              <p class="max-w-2xl">{{ project.highlights[0] }}</p>
            </li>
          </ul>
        </LoadState>
        <RouterLink to="/projects" class="mt-6 btn-quiet">All projects</RouterLink>
      </div>
    </section>

    <!-- Serei POS -->
    <section class="bg-navy text-white">
      <div class="max-w-[68rem] mx-auto px-5 py-16 grid md:grid-cols-[19rem_1fr] gap-10">
        <div class="bg-paper rounded-2xl grid place-items-center p-8 max-w-[12rem] md:max-w-none">
          <img src="/logo-icon-light.png" alt="Serei POS logo" class="w-24 md:w-40" />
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
      </div>
    </section>

    <!-- Operations -->
    <section class="max-w-[68rem] mx-auto px-5 py-16">
      <h2 class="text-3xl sm:text-4xl">I also keep it running</h2>
      <dl class="mt-8 grid sm:grid-cols-2 gap-x-14 gap-y-8">
        <div v-for="item in operations" :key="item.title">
          <dt class="font-title font-bold text-lg">{{ item.title }}</dt>
          <dd class="mt-1">{{ item.desc }}</dd>
        </div>
      </dl>
    </section>

    <!-- Code sample -->
    <section class="border-t border-navy/15">
      <div class="max-w-[68rem] mx-auto px-5 py-16 grid md:grid-cols-2 gap-14">
        <div>
          <h2 class="text-2xl sm:text-3xl">This site is a code sample</h2>
          <p class="mt-4">
            It is my first Java project, built to learn Spring Boot after 10 years of Laravel.
            The API uses Java 17, Spring Boot 3.5, Spring Security with JWT, Flyway and MySQL.
            The pages use Vue 3, Vite and Tailwind CSS.
          </p>
          <a href="https://github.com/phannaty/portfolio" target="_blank" rel="noopener" class="mt-5 btn-quiet">Read the code on GitHub</a>
        </div>
        <div>
          <h2 class="text-2xl sm:text-3xl">Are you hiring?</h2>
          <p class="mt-4">Tell me about the role and your team. I reply within 24 hours.</p>
          <RouterLink to="/contact" class="mt-5 btn-primary">Contact me</RouterLink>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { RouterLink } from 'vue-router'
import { getProjects } from '@/api/portfolio'
import { useLoad } from '@/composables/useLoad'
import LoadState from '@/components/LoadState.vue'

const { data: projects, loading, failed } = useLoad(getProjects, [])

// Serei POS has its own section below
const selected = computed(() => projects.value.filter((p) => p.name !== 'Serei POS').slice(0, 3))

const operations = [
  { title: 'Cloud servers',         desc: 'I set up and manage 6+ live production environments on AWS and DigitalOcean.' },
  { title: 'Linux and web servers', desc: 'I run Ubuntu servers with Nginx, HTTPS and virtual hosts, and tune them for speed.' },
  { title: 'Releases and incidents', desc: 'I handle deployments, uptime monitoring, incident response and security updates.' },
  { title: 'Bank recovery team',    desc: "I was part of the bank's business continuity team, restoring core systems quickly during activations." },
  { title: 'Company email',         desc: 'I set up and maintained mail servers for 500+ staff.' },
  { title: 'Self-hosted storage',   desc: 'I configured Synology servers for company web hosting, backups and files.' },
]
</script>
