<template>
  <div class="min-h-screen bg-[#031b4e] text-white">
    <div class="max-w-lg mx-auto px-6 py-16">
      <h1 class="text-3xl font-bold mb-4">Get in touch</h1>
      <p class="text-gray-400 mb-12">Open to fintech and digital banking opportunities.</p>

      <!-- Success state -->
      <div v-if="success" class="bg-green-900/40 border border-green-700 rounded-xl p-6 text-center">
        <p class="text-green-400 text-lg font-medium">{{ success }}</p>
        <button @click="success = null" class="mt-4 text-sm text-gray-400 hover:text-white transition-colors">
          Send another message
        </button>
      </div>

      <!-- Form -->
      <form v-else @submit.prevent="submit" class="space-y-5">
        <div>
          <label class="block text-sm text-gray-400 mb-1.5">Name</label>
          <input
            v-model="form.name"
            type="text"
            placeholder="Your name"
            class="w-full bg-white/5 border rounded-lg px-4 py-3 text-white placeholder-white/20 outline-none focus:border-blue-400 transition-colors"
            :class="errors.name ? 'border-red-500' : 'border-white/10'"
          />
          <p v-if="errors.name" class="text-red-400 text-xs mt-1">{{ errors.name }}</p>
        </div>

        <div>
          <label class="block text-sm text-gray-400 mb-1.5">Email</label>
          <input
            v-model="form.email"
            type="email"
            placeholder="your@email.com"
            class="w-full bg-white/5 border rounded-lg px-4 py-3 text-white placeholder-white/20 outline-none focus:border-blue-400 transition-colors"
            :class="errors.email ? 'border-red-500' : 'border-white/10'"
          />
          <p v-if="errors.email" class="text-red-400 text-xs mt-1">{{ errors.email }}</p>
        </div>

        <div>
          <label class="block text-sm text-gray-400 mb-1.5">Message</label>
          <textarea
            v-model="form.message"
            rows="5"
            placeholder="Tell me about the role or project..."
            class="w-full bg-white/5 border rounded-lg px-4 py-3 text-white placeholder-white/20 outline-none focus:border-blue-400 transition-colors resize-none"
            :class="errors.message ? 'border-red-500' : 'border-white/10'"
          />
          <p v-if="errors.message" class="text-red-400 text-xs mt-1">{{ errors.message }}</p>
        </div>

        <button
          type="submit"
          :disabled="submitting"
          class="w-full bg-blue-600 hover:bg-blue-500 disabled:opacity-50 disabled:cursor-not-allowed text-white font-medium py-3 rounded-lg transition-colors"
        >
          {{ submitting ? 'Sending...' : 'Send message' }}
        </button>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { sendContact } from '@/api/portfolio'

const form = reactive({ name: '', email: '', message: '' })
const errors = ref({})
const submitting = ref(false)
const success = ref(null)

async function submit() {
  errors.value = {}
  submitting.value = true
  try {
    const res = await sendContact(form)
    success.value = res.data.message
    Object.assign(form, { name: '', email: '', message: '' })
  } catch (err) {
    // Spring Boot returns { status: 422, fields: { name: '...', email: '...' } }
    if (err.response?.status === 422) {
      errors.value = err.response.data.fields
    }
  } finally {
    submitting.value = false
  }
}
</script>
