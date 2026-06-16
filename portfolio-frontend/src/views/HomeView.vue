<template>
  <div class="relative min-h-screen bg-[#031b4e] text-white overflow-hidden">

    <!-- Dot grid texture -->
    <div
      class="pointer-events-none absolute inset-0 opacity-30"
      style="background-image: radial-gradient(circle, rgba(255,255,255,0.06) 1px, transparent 1px); background-size: 28px 28px;"
    ></div>

    <!-- Atmospheric glows -->
    <div class="pointer-events-none absolute inset-0">
      <div class="absolute -top-40 -right-40 w-[600px] h-[600px] bg-blue-700/10 blur-[130px] rounded-full"></div>
      <div class="absolute top-1/2 -left-40 w-[400px] h-[400px] bg-indigo-900/15 blur-[100px] rounded-full"></div>
    </div>

    <!-- Loading -->
    <div v-if="loading" class="flex items-center justify-center min-h-screen">
      <div class="animate-spin rounded-full h-10 w-10 border-t-2 border-blue-400"></div>
    </div>

    <div v-else-if="profile" class="relative max-w-5xl mx-auto px-4 sm:px-6 lg:px-8 pt-8 sm:pt-12 lg:pt-16 pb-10 sm:pb-24">

      <!-- ─── Mobile: Open-to-work badge ───────────────────────────── -->
      <div class="sm:hidden mb-5">
        <div class="inline-flex items-center gap-2 px-3 py-1.5 rounded-full border border-green-500/25 bg-green-500/8 text-green-400 text-xs font-medium">
          <span class="w-1.5 h-1.5 rounded-full bg-green-400 animate-pulse"></span>
          Open to new opportunities
        </div>
      </div>

      <!-- ─── Top bar (desktop only) ───────────────────────────────── -->
      <div class="hidden sm:flex items-center justify-between mb-14">
        <div class="flex items-center gap-2 px-3 py-1.5 rounded-full border border-green-500/25 bg-green-500/8 text-green-400 text-xs font-medium">
          <span class="w-1.5 h-1.5 rounded-full bg-green-400 animate-pulse"></span>
          Open to new opportunities
        </div>
        <div class="hidden md:flex items-center gap-2">
          <a
            :href="`mailto:${profile.email}`"
            class="flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-white/5 border border-white/10 hover:bg-white/10 text-xs text-blue-200/60 hover:text-white transition-all"
          >
            <HugeiconsIcon :icon="Mail01Icon" :size="11" /> {{ profile.email }}
          </a>
          <a
            :href="`https://${profile.website}`"
            target="_blank"
            class="flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-white/5 border border-white/10 hover:bg-white/10 text-xs text-blue-200/60 hover:text-white transition-all"
          >
            <HugeiconsIcon :icon="Globe02Icon" :size="11" /> {{ profile.website }}
          </a>
          <span class="flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-white/5 border border-white/10 text-xs text-blue-200/60">
            <HugeiconsIcon :icon="Location01Icon" :size="11" /> {{ profile.location }}
          </span>
        </div>
      </div>

      <!-- ─── Hero: Name + Photo ───────────────────────────────────── -->
      <div class="grid lg:grid-cols-[1fr_280px] gap-10 items-start mb-10 sm:mb-14">

        <!-- Left column -->
        <div>
          <!-- Mobile: avatar + identity row -->
          <div class="lg:hidden flex items-center gap-3.5 mb-6">
            <div class="w-14 h-14 rounded-full overflow-hidden border-2 border-white/10 shrink-0 bg-white/5">
              <img
                v-if="!photoError"
                src="/profile.jpeg"
                alt="Phanna Ty"
                class="w-full h-full object-cover object-[center_8%]"
                @error="photoError = true"
              />
              <div
                v-else
                class="w-full h-full flex items-center justify-center text-base font-black text-blue-200"
              >
                PT
              </div>
            </div>
            <div>
              <p class="text-sm font-bold text-white leading-tight">{{ profile.name }}</p>
              <p class="text-xs text-blue-300/50 mt-0.5">Web Dev Manager · Fintech</p>
              <div class="flex items-center gap-1 mt-1">
                <HugeiconsIcon :icon="Location01Icon" :size="10" class="text-blue-300/40" />
                <span class="text-[10px] text-blue-200/35">{{ profile.location }}</span>
              </div>
            </div>
          </div>

          <!-- Name -->
          <h1 class="text-[46px] sm:text-[72px] lg:text-[88px] font-black tracking-tighter leading-[0.88] mb-5 bg-gradient-to-br from-white via-blue-50 to-blue-300 bg-clip-text text-transparent">
            {{ profile.name }}
          </h1>

          <!-- Title row -->
          <div class="flex flex-wrap items-center gap-x-2 gap-y-1 text-sm text-blue-200/50 mb-5 sm:mb-7 font-light">
            <span>{{ profile.title }}</span>
            <span class="w-1 h-1 rounded-full bg-blue-400/40 hidden sm:block"></span>
            <span class="hidden sm:inline">Banking & Fintech</span>
            <span class="w-1 h-1 rounded-full bg-blue-400/40"></span>
            <span class="flex items-center gap-1">
              <HugeiconsIcon :icon="CallIcon" :size="11" /> {{ profile.phone }}
            </span>
          </div>

          <!-- Summary -->
          <p class="text-gray-300/70 text-sm sm:text-base leading-relaxed max-w-xl mb-7 sm:mb-10">
            {{ profile.summary }}
          </p>

          <!-- CTA buttons -->
          <div class="flex flex-wrap items-center gap-3 mb-7 sm:mb-10">
            <RouterLink
              to="/experience"
              class="flex items-center justify-center gap-2 px-5 py-3 sm:py-2.5 bg-white text-[#031b4e] text-sm font-bold rounded-xl hover:bg-blue-50 transition-colors shadow-lg w-full sm:w-auto"
            >
              View Experience <HugeiconsIcon :icon="ArrowRight01Icon" :size="14" />
            </RouterLink>
            <RouterLink
              to="/projects"
              class="flex-1 sm:flex-none flex items-center justify-center gap-2 px-5 py-3 sm:py-2.5 bg-white/5 border border-white/15 hover:bg-white/10 hover:border-white/25 text-sm font-semibold rounded-xl transition-all"
            >
              Projects <HugeiconsIcon :icon="RocketIcon" :size="14" />
            </RouterLink>
            <RouterLink
              to="/contact"
              class="flex-1 sm:flex-none flex items-center justify-center gap-2 px-5 py-3 sm:py-2.5 bg-white/5 border border-white/15 hover:bg-white/10 hover:border-white/25 text-sm font-semibold rounded-xl transition-all"
            >
              Contact <HugeiconsIcon :icon="Mail01Icon" :size="14" />
            </RouterLink>
          </div>

          <!-- Open-to-work tags -->
          <div class="flex flex-wrap gap-2">
            <span
              v-for="tag in profile.openToWork"
              :key="tag"
              class="px-3 py-1 rounded-full bg-blue-500/10 border border-blue-400/20 text-blue-200/80 text-xs"
            >
              {{ tag }}
            </span>
          </div>
        </div>

        <!-- Right: Photo card (desktop only) -->
        <div class="hidden lg:block">
          <div class="relative rounded-2xl overflow-hidden aspect-[3/4]">
            <img
              v-if="!photoError"
              src="/profile.jpeg"
              alt="Phanna Ty"
              class="w-full h-full object-cover object-[center_8%]"
              @error="photoError = true"
            />
            <div
              v-else
              class="w-full h-full bg-white/5 flex items-center justify-center text-4xl font-black text-blue-200"
            >
              PT
            </div>
            <div class="absolute inset-x-0 bottom-0 h-32 bg-gradient-to-t from-[#031b4e] via-[#031b4e]/60 to-transparent"></div>
            <div class="absolute bottom-0 inset-x-0 p-4">
              <p class="text-xs font-mono text-blue-300/60 uppercase tracking-widest">Web Dev Manager</p>
              <p class="text-sm font-semibold text-white/80">Banking & Fintech</p>
            </div>
            <div class="absolute inset-0 rounded-2xl border border-white/10 pointer-events-none"></div>
          </div>
        </div>
      </div>

      <!-- ─── Career highlights strip ──────────────────────────────── -->
      <div class="border-t border-b border-white/8 py-4 mb-10 sm:mb-14">
        <div class="flex items-center gap-5 overflow-x-auto milestones-scroll sm:flex-wrap sm:justify-center sm:gap-8">
          <div v-for="(m, i) in milestones" :key="m.title" class="flex items-center gap-2.5 shrink-0">
            <div class="w-7 h-7 rounded-lg bg-white/5 border border-white/10 flex items-center justify-center shrink-0">
              <HugeiconsIcon :icon="m.icon" :size="13" class="text-blue-300/60" />
            </div>
            <div>
              <p class="text-white text-xs font-semibold leading-none mb-0.5">{{ m.title }}</p>
              <p class="text-blue-200/35 text-xs leading-none">{{ m.sub }}</p>
            </div>
            <span v-if="i < milestones.length - 1" class="hidden sm:block text-white/10 ml-2">·</span>
          </div>
        </div>
      </div>

      <!-- ─── Nav cards ────────────────────────────────────────────── -->
      <div class="grid sm:grid-cols-3 gap-3 sm:gap-4 mb-10 sm:mb-14">
        <RouterLink
          v-for="card in navCards"
          :key="card.to"
          :to="card.to"
          class="group relative bg-white/4 hover:bg-white/7 border border-white/8 hover:border-white/15 rounded-2xl p-4 sm:p-6 transition-all duration-200 overflow-hidden"
        >
          <div class="absolute inset-0 opacity-0 group-hover:opacity-100 transition-opacity duration-300 bg-gradient-to-br from-blue-500/5 to-transparent rounded-2xl"></div>

          <!-- Mobile: horizontal list layout -->
          <div class="relative flex sm:block items-center gap-3">
            <div class="w-9 h-9 rounded-lg bg-white/5 border border-white/10 flex items-center justify-center text-blue-300/70 shrink-0 sm:mb-5">
              <HugeiconsIcon :icon="card.icon" :size="17" />
            </div>
            <div class="flex-1 min-w-0">
              <p class="font-semibold text-white mb-0.5 sm:mb-1">{{ card.label }}</p>
              <p class="text-gray-500 text-xs leading-relaxed line-clamp-2 sm:line-clamp-none">{{ card.desc }}</p>
            </div>
            <HugeiconsIcon :icon="ArrowRight01Icon" :size="15" class="text-blue-400/35 sm:hidden shrink-0" />
          </div>

          <!-- Desktop: explore link -->
          <div class="hidden sm:flex mt-5 items-center gap-1 text-blue-400/60 group-hover:text-blue-300 text-xs transition-colors">
            <span>Explore</span>
            <span class="group-hover:translate-x-1 transition-transform inline-block">
              <HugeiconsIcon :icon="ArrowRight01Icon" :size="11" />
            </span>
          </div>
        </RouterLink>
      </div>

      <!-- ─── SaaS Venture ─────────────────────────────────────────── -->
      <div class="mb-10 sm:mb-14">
        <div class="relative rounded-2xl border border-blue-400/20 bg-gradient-to-br from-blue-500/8 to-indigo-600/5 overflow-hidden">

          <div class="flex items-center justify-between px-4 sm:px-7 pt-4 sm:pt-5 pb-3 sm:pb-4 border-b border-white/6">
            <span class="text-xs font-mono text-blue-400/50 uppercase tracking-widest">SaaS Venture</span>
            <span class="flex items-center gap-1.5 px-2.5 py-1 rounded-full bg-green-500/10 border border-green-500/20 text-green-400 text-xs font-medium">
              <span class="w-1.5 h-1.5 rounded-full bg-green-400 animate-pulse"></span>
              Live · Raising Seed
            </span>
          </div>

          <div class="px-4 sm:px-7 py-5 sm:py-6">
            <div class="flex flex-wrap items-start justify-between gap-3 mb-3">
              <div>
                <h3 class="text-xl font-bold text-white">Serei POS</h3>
                <p class="text-blue-300/50 text-sm mt-0.5">Multi-tenant SaaS POS for service businesses in Southeast Asia</p>
              </div>
              <a
                href="https://pos.serei.me"
                target="_blank"
                class="flex items-center gap-1.5 px-3 py-1.5 rounded-lg bg-white/5 border border-white/10 hover:border-blue-400/30 text-xs text-blue-300/60 hover:text-blue-300 transition-all"
              >
                <HugeiconsIcon :icon="ArrowUpRight01Icon" :size="12" /> pos.serei.me
              </a>
            </div>

            <p class="text-gray-400/80 text-sm leading-relaxed mb-5 sm:mb-6">
              Complete digital operating system for car washes, salons, auto shops, and cafés — replacing notebooks and spreadsheets with point-of-sale, appointment scheduling, CRM, inventory, staff management, RFM customer segmentation, and real-time analytics. Native ABA Payway QR integration out of the box.
            </p>

            <!-- Stats: 2×2 grid on mobile, row on desktop -->
            <div class="grid grid-cols-2 sm:flex sm:flex-wrap gap-3 sm:gap-x-6 sm:gap-y-3 mb-5 sm:mb-6">
              <div
                v-for="s in sereiStats"
                :key="s.label"
                class="flex flex-col gap-0.5 p-3 sm:p-0 rounded-xl sm:rounded-none bg-white/4 sm:bg-transparent border sm:border-0 border-white/6"
              >
                <span class="text-xl sm:text-2xl font-black text-white tracking-tight">{{ s.value }}</span>
                <span class="text-gray-500 text-xs leading-snug">{{ s.label }}</span>
              </div>
            </div>

            <div class="flex flex-wrap gap-2">
              <span
                v-for="tech in sereiStack"
                :key="tech"
                class="px-2.5 py-1 bg-white/5 border border-white/8 hover:border-blue-400/25 rounded-lg text-xs text-gray-400 font-mono transition-colors cursor-default"
              >{{ tech }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- ─── DevOps & Infrastructure ──────────────────────────────── -->
      <div class="mb-10 sm:mb-14">
        <div class="rounded-2xl border border-white/8 bg-white/3 px-4 sm:px-7 py-5 sm:py-6">
          <p class="text-xs font-mono text-blue-300/40 uppercase tracking-widest mb-4 sm:mb-5">Infrastructure & DevOps</p>
          <div class="grid sm:grid-cols-2 lg:grid-cols-3 gap-3 mb-5 sm:mb-6">
            <div
              v-for="item in devops"
              :key="item.title"
              class="flex items-start gap-3 p-3.5 rounded-xl bg-white/3 border border-white/6 hover:border-white/12 transition-colors"
            >
              <div class="w-7 h-7 rounded-lg bg-white/5 border border-white/10 flex items-center justify-center shrink-0 mt-0.5">
                <HugeiconsIcon :icon="item.icon" :size="13" class="text-blue-300/60" />
              </div>
              <div>
                <p class="text-white text-xs font-semibold leading-none mb-1.5">{{ item.title }}</p>
                <p class="text-gray-500 text-xs leading-relaxed">{{ item.desc }}</p>
              </div>
            </div>
          </div>
          <div class="flex flex-wrap gap-2">
            <span
              v-for="tool in devopsTools"
              :key="tool"
              class="px-2.5 py-1 bg-white/4 border border-white/8 rounded-lg text-xs text-gray-400 font-mono"
            >{{ tool }}</span>
          </div>
        </div>
      </div>

      <!-- ─── Built with ───────────────────────────────────────────── -->
      <div class="rounded-2xl border border-white/8 bg-white/3 px-4 sm:px-7 py-5 sm:py-6">
        <p class="text-xs font-mono text-blue-300/40 uppercase tracking-widest mb-4 sm:mb-5">
          Portfolio API stack
        </p>
        <div class="flex flex-wrap gap-2 mb-5 sm:mb-6">
          <span
            v-for="tech in builtWith"
            :key="tech.label"
            class="flex items-center gap-1.5 px-3 py-1.5 bg-white/4 border border-white/8 hover:border-white/15 rounded-lg text-xs text-gray-300 transition-colors cursor-default"
          >
            <span class="text-blue-300/60"><HugeiconsIcon :icon="tech.icon" :size="12" /></span>
            <span class="font-medium">{{ tech.label }}</span>
            <span class="text-gray-600">{{ tech.version }}</span>
          </span>
        </div>
        <p class="text-gray-600 text-xs leading-relaxed">
          REST API in <span class="text-blue-300/70">Java 17 + Spring Boot 3.5</span> — JWT auth, Flyway migrations, Spring Security.
          Frontend: <span class="text-blue-300/70">Vue 3 + Vite + Tailwind CSS v4</span>.
          Built while learning Spring Boot after 10 years of Laravel.
        </p>
      </div>

    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { RouterLink } from 'vue-router'
import { HugeiconsIcon } from '@hugeicons/vue'
import {
  Mail01Icon,
  CallIcon,
  Globe02Icon,
  Location01Icon,
  Building01Icon,
  RocketIcon,
  Settings01Icon,
  ArrowRight01Icon,
  ArrowUpRight01Icon,
  TerminalIcon,
  ServerStack01Icon,
  ShieldKeyIcon,
  Database01Icon,
  DatabaseSync01Icon,
  CodeIcon,
  PaintBrush01Icon,
} from '@hugeicons/core-free-icons'
import { getProfile } from '@/api/portfolio'

const profile    = ref(null)
const loading    = ref(true)
const photoError = ref(false)

const milestones = [
  { icon: Building01Icon, title: 'Web Dev Manager',     sub: 'Banking & Fintech'       },
  { icon: RocketIcon,     title: 'Founder · Serei POS', sub: 'SaaS · Seed stage'       },
  { icon: CodeIcon,       title: '10+ Yrs Full-Stack',  sub: 'Laravel · Vue · Flutter' },
]

const navCards = [
  { to: '/experience', icon: Building01Icon, label: 'Experience', desc: '10+ years across banking, fintech & e-commerce' },
  { to: '/projects',   icon: RocketIcon,      label: 'Projects',   desc: 'Products I built from idea to production'       },
  { to: '/skills',     icon: Settings01Icon,  label: 'Skills',     desc: 'Backend, frontend, mobile & infrastructure'     },
]

const devops = [
  { icon: ServerStack01Icon,  title: 'Cloud Infrastructure',   desc: 'AWS and DigitalOcean — provisioning, scaling, and managing 6+ live production environments across multiple projects.' },
  { icon: TerminalIcon,       title: 'Linux & Nginx',          desc: 'Ubuntu server administration, Nginx reverse proxy, SSL/TLS termination, virtual hosts, and performance tuning.' },
  { icon: DatabaseSync01Icon, title: 'Self-hosted / Synology', desc: 'Synology NAS configured for local and remote corporate web hosting, backups, and internal file management.' },
  { icon: Mail01Icon,         title: 'Mail Server',            desc: 'Configured and maintained corporate mail for 500+ staff — delivery monitoring, spam filtering, and ongoing optimization.' },
  { icon: RocketIcon,         title: 'Production Operations',  desc: 'Deployment pipelines, uptime monitoring, incident response, and security patching across all live products.' },
  { icon: ShieldKeyIcon,      title: 'BCP & Recovery',         desc: 'Business continuity team member — ensured rapid core system recovery during bank-level activation events.' },
]

const devopsTools = ['AWS', 'DigitalOcean', 'Nginx', 'Ubuntu', 'Linux', 'Synology', 'SSL / Certbot', 'Bash', 'Git']

const sereiStats = [
  { value: '12',       label: 'Feature modules'     },
  { value: '$29–$99',  label: '/ mo per business'   },
  { value: '85K+',     label: 'SMEs targeted'       },
  { value: '$30–50K',  label: 'Seed raising'        },
]

const sereiStack = [
  'Laravel 13', 'Vue 3', 'Inertia.js', 'MySQL',
  'ABA Payway', 'Twilio SMS', 'Telegram Bot',
  'Multi-tenant', 'RFM Segmentation',
]

const builtWith = [
  { icon: TerminalIcon,       label: 'Java',            version: '17'         },
  { icon: ServerStack01Icon,  label: 'Spring Boot',      version: '3.5'        },
  { icon: ShieldKeyIcon,      label: 'Spring Security', version: 'JWT'        },
  { icon: Database01Icon,     label: 'MySQL',            version: '+ H2 dev'  },
  { icon: DatabaseSync01Icon, label: 'Flyway',           version: 'migrations' },
  { icon: CodeIcon,           label: 'Vue 3',            version: 'Vite'       },
  { icon: PaintBrush01Icon,   label: 'Tailwind CSS',     version: 'v4'         },
]

onMounted(async () => {
  try {
    const res = await getProfile()
    profile.value = res.data
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.milestones-scroll {
  -ms-overflow-style: none;
  scrollbar-width: none;
}
.milestones-scroll::-webkit-scrollbar {
  display: none;
}
</style>
