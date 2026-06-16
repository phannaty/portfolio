<template>
  <div class="relative min-h-screen text-white overflow-hidden">

    <!-- Dot grid -->
    <div
      class="pointer-events-none absolute inset-0 opacity-25"
      style="background-image: radial-gradient(circle, rgba(255,255,255,0.07) 1px, transparent 1px); background-size: 28px 28px;"
    />

    <!-- Atmospheric glows -->
    <div class="pointer-events-none absolute inset-0">
      <div class="absolute -top-32 -left-32 w-[520px] h-[520px] bg-violet-700/10 blur-[120px] rounded-full" />
      <div class="absolute bottom-0 right-0 w-[400px] h-[400px] bg-violet-800/12 blur-[100px] rounded-full" />
    </div>

    <!-- Content -->
    <div class="relative z-10 max-w-5xl mx-auto px-4 sm:px-6 lg:px-8 pt-8 sm:pt-12 lg:pt-16 pb-24">

      <!-- Top badge -->
      <div class="inline-flex items-center gap-2 px-3 py-1.5 rounded-full border border-green-500/25 bg-green-500/8 text-green-400 text-xs font-medium mb-10 sm:mb-12 fade-up">
        <span class="w-1.5 h-1.5 rounded-full bg-green-400 animate-pulse" />
        Open to new opportunities
      </div>

      <!-- Two-column grid -->
      <div class="grid lg:grid-cols-[1fr_1.25fr] gap-12 lg:gap-20 items-start">

        <!-- Left: identity + contact info -->
        <div class="slide-left d-1">
          <h1 class="text-[52px] sm:text-[64px] lg:text-[72px] font-black tracking-tighter leading-[0.88] mb-6 bg-gradient-to-br from-white via-violet-50 to-violet-300 bg-clip-text text-transparent">
            Let's<br>connect.
          </h1>

          <p class="text-gray-400 text-sm sm:text-base leading-relaxed mb-10 max-w-xs">
            Open to fintech, digital banking, and leadership roles. Drop me a message and I'll get back within 24 hours.
          </p>

          <!-- Contact rows -->
          <div class="space-y-4 mb-10">
            <a
              v-for="item in contactItems"
              :key="item.label"
              :href="item.href || undefined"
              :target="item.external ? '_blank' : undefined"
              :rel="item.external ? 'noopener' : undefined"
              :class="['flex items-center gap-4 group', item.href ? 'cursor-pointer' : 'cursor-default']"
            >
              <div class="w-8 h-8 rounded-lg bg-white/5 border border-white/10 flex items-center justify-center shrink-0 text-violet-300/50 group-hover:border-white/22 group-hover:text-violet-300/80 transition-all">
                <HugeiconsIcon :icon="item.icon" :size="14" />
              </div>
              <div class="min-w-0">
                <p class="text-[10px] uppercase tracking-widest text-gray-600 leading-none mb-1">{{ item.label }}</p>
                <p class="text-sm text-gray-300/80 group-hover:text-white transition-colors truncate">{{ item.value }}</p>
              </div>
              <HugeiconsIcon v-if="item.external" :icon="ArrowUpRight01Icon" :size="12"
                class="text-violet-400/0 group-hover:text-violet-400/60 transition-colors ml-auto shrink-0" />
            </a>
          </div>

          <!-- Response time note -->
          <div class="flex items-start gap-3 p-4 rounded-xl bg-white/3 border border-white/6">
            <div class="w-1.5 h-1.5 rounded-full bg-violet-400/50 mt-1.5 shrink-0" />
            <p class="text-xs text-gray-500 leading-relaxed">
              Best reached via <span class="text-gray-300 font-medium">email</span>.
              Response time within <span class="text-gray-300 font-medium">24 hours</span>.
            </p>
          </div>
        </div>

        <!-- Right: form card -->
        <div class="fade-up d-3">
          <div class="bg-white/4 border border-white/8 rounded-2xl p-6 sm:p-8">

            <!-- Success -->
            <div v-if="success" class="flex flex-col items-center text-center py-8">
              <div class="w-14 h-14 rounded-full bg-green-500/10 border border-green-500/20 flex items-center justify-center mb-5 scale-in">
                <HugeiconsIcon :icon="CheckmarkCircle01Icon" :size="26" class="text-green-400" />
              </div>
              <h3 class="text-lg font-bold text-white mb-2">Message sent!</h3>
              <p class="text-gray-400 text-sm leading-relaxed mb-7 max-w-xs">{{ success }}</p>
              <button @click="success = null"
                class="inline-flex items-center gap-2 px-5 py-2.5 rounded-xl bg-white/5 border border-white/10 hover:bg-white/10 text-sm font-medium transition-all">
                Send another
              </button>
            </div>

            <!-- Form -->
            <form v-else @submit.prevent="submit" class="space-y-5">
              <p class="text-xs font-mono text-violet-300/35 uppercase tracking-widest mb-6">Send a message</p>

              <!-- Name -->
              <div>
                <label class="block text-xs font-medium text-gray-500 mb-2">Name</label>
                <div class="relative">
                  <div class="absolute left-3.5 top-1/2 -translate-y-1/2 text-violet-300/35 pointer-events-none">
                    <HugeiconsIcon :icon="User02Icon" :size="15" />
                  </div>
                  <input v-model="form.name" type="text" placeholder="Your full name" autocomplete="name"
                    class="w-full bg-white/4 border rounded-xl pl-10 pr-4 py-3 text-sm text-white placeholder-white/18 outline-none transition-all duration-150"
                    :class="errors.name ? 'border-red-500/50 bg-red-500/4' : 'border-white/10 hover:border-white/20 focus:border-violet-400/55 focus:bg-white/6'" />
                </div>
                <p v-if="errors.name" class="text-red-400/75 text-xs mt-1.5">{{ errors.name }}</p>
              </div>

              <!-- Email -->
              <div>
                <label class="block text-xs font-medium text-gray-500 mb-2">Email</label>
                <div class="relative">
                  <div class="absolute left-3.5 top-1/2 -translate-y-1/2 text-violet-300/35 pointer-events-none">
                    <HugeiconsIcon :icon="Mail01Icon" :size="15" />
                  </div>
                  <input v-model="form.email" type="email" placeholder="your@email.com" autocomplete="email"
                    class="w-full bg-white/4 border rounded-xl pl-10 pr-4 py-3 text-sm text-white placeholder-white/18 outline-none transition-all duration-150"
                    :class="errors.email ? 'border-red-500/50 bg-red-500/4' : 'border-white/10 hover:border-white/20 focus:border-violet-400/55 focus:bg-white/6'" />
                </div>
                <p v-if="errors.email" class="text-red-400/75 text-xs mt-1.5">{{ errors.email }}</p>
              </div>

              <!-- Message -->
              <div>
                <label class="block text-xs font-medium text-gray-500 mb-2">Message</label>
                <div class="relative">
                  <textarea v-model="form.message" rows="5" placeholder="Tell me about the role, project, or just say hello…" maxlength="1000"
                    class="w-full bg-white/4 border rounded-xl px-4 pt-3 pb-7 text-sm text-white placeholder-white/18 outline-none resize-none leading-relaxed transition-all duration-150"
                    :class="errors.message ? 'border-red-500/50 bg-red-500/4' : 'border-white/10 hover:border-white/20 focus:border-violet-400/55 focus:bg-white/6'" />
                  <span class="absolute bottom-2.5 right-3.5 text-[10px] text-gray-700 pointer-events-none tabular-nums">
                    {{ form.message.length }}/1000
                  </span>
                </div>
                <p v-if="errors.message" class="text-red-400/75 text-xs mt-1.5">{{ errors.message }}</p>
              </div>

              <!-- Submit -->
              <button type="submit" :disabled="submitting"
                class="w-full flex items-center justify-center gap-2 px-6 py-3.5 rounded-xl font-semibold text-sm transition-all duration-200 mt-2"
                :class="submitting
                  ? 'bg-white/8 text-white/35 cursor-not-allowed border border-white/8'
                  : 'bg-white text-[#031b4e] hover:bg-violet-50 hover:-translate-y-0.5 shadow-lg shadow-violet-900/20 hover:shadow-violet-400/10'"
              >
                <span>{{ submitting ? 'Sending…' : 'Send message' }}</span>
                <svg v-if="submitting" class="w-4 h-4 animate-spin opacity-40" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
                  <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4" />
                  <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8v4a4 4 0 00-4 4H4z" />
                </svg>
                <HugeiconsIcon v-else :icon="ArrowRight01Icon" :size="15" />
              </button>
            </form>
          </div>
        </div>

      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { HugeiconsIcon } from '@hugeicons/vue'
import {
  Mail01Icon, CallIcon, Globe02Icon, Location01Icon,
  ArrowRight01Icon, ArrowUpRight01Icon,
  CheckmarkCircle01Icon, User02Icon,
} from '@hugeicons/core-free-icons'
import { sendContact } from '@/api/portfolio'

const form       = reactive({ name: '', email: '', message: '' })
const errors     = ref({})
const submitting = ref(false)
const success    = ref(null)

const contactItems = [
  { label: 'Email',    icon: Mail01Icon,     value: 'phanna.ty88@gmail.com', href: 'mailto:phanna.ty88@gmail.com' },
  { label: 'Phone',    icon: CallIcon,       value: '+855 98 889 007',        href: 'tel:+85598889007'            },
  { label: 'Website',  icon: Globe02Icon,    value: 'serei.me',              href: 'https://serei.me', external: true },
  { label: 'Location', icon: Location01Icon, value: 'Phnom Penh, Cambodia',  href: null                          },
]

async function submit() {
  errors.value = {}
  submitting.value = true
  try {
    const res = await sendContact(form)
    success.value = res.data.message
    Object.assign(form, { name: '', email: '', message: '' })
  } catch (err) {
    if (err.response?.status === 422) {
      errors.value = err.response.data.fields
    }
  } finally {
    submitting.value = false
  }
}
</script>
