<template>
  <div class="min-h-screen bg-[#031b4e] flex items-center justify-center px-6">
    <div class="w-full max-w-sm">
      <!-- Header -->
      <div class="text-center mb-10">
        <h1 class="text-2xl font-bold text-white mb-1">Admin Login</h1>
        <p class="text-gray-500 text-sm">Phanna Ty — Portfolio Admin</p>
      </div>

      <!-- Error banner -->
      <div v-if="error" class="bg-red-900/40 border border-red-700 rounded-lg px-4 py-3 mb-6 text-red-400 text-sm">
        {{ error }}
      </div>

      <!-- Login form -->
      <form @submit.prevent="submit" class="space-y-4">
        <div>
          <label class="block text-sm text-gray-400 mb-1.5">Username</label>
          <input
            v-model="form.username"
            type="text"
            autocomplete="username"
            placeholder="admin"
            class="w-full bg-gray-900 border border-gray-700 rounded-lg px-4 py-3 text-white placeholder-gray-600 outline-none focus:border-blue-600 transition-colors"
          />
        </div>

        <div>
          <label class="block text-sm text-gray-400 mb-1.5">Password</label>
          <input
            v-model="form.password"
            type="password"
            autocomplete="current-password"
            placeholder="••••••••"
            class="w-full bg-gray-900 border border-gray-700 rounded-lg px-4 py-3 text-white placeholder-gray-600 outline-none focus:border-blue-600 transition-colors"
          />
        </div>

        <button
          type="submit"
          :disabled="loading"
          class="w-full bg-blue-600 hover:bg-blue-500 disabled:opacity-50 disabled:cursor-not-allowed text-white font-medium py-3 rounded-lg transition-colors mt-2"
        >
          {{ loading ? 'Signing in…' : 'Sign in' }}
        </button>
      </form>

      <div class="mt-6 text-center">
        <RouterLink to="/" class="text-gray-600 hover:text-gray-400 text-sm transition-colors inline-flex items-center gap-1.5">
          <HugeiconsIcon :icon="ArrowLeft01Icon" :size="14" /> Back to portfolio
        </RouterLink>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { HugeiconsIcon } from '@hugeicons/vue'
import { ArrowLeft01Icon } from '@hugeicons/core-free-icons'
import { login } from '@/api/portfolio'

const router = useRouter()
const form = reactive({ username: '', password: '' })
const loading = ref(false)
const error = ref(null)

async function submit() {
  error.value = null
  loading.value = true
  try {
    const res = await login(form)
    // Store token — client.js picks it up automatically for future requests
    // Laravel equivalent: session(['token' => $response->token])
    localStorage.setItem('token', res.data.token)
    router.push('/admin')
  } catch (err) {
    if (err.response?.status === 401) {
      error.value = 'Invalid username or password'
    } else {
      error.value = 'Something went wrong. Please try again.'
    }
  } finally {
    loading.value = false
  }
}
</script>
