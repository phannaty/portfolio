<template>
  <div class="page !max-w-md">
    <div class="glass p-7 sm:p-9">
    <h1 class="text-3xl">Admin sign in</h1>

    <p v-if="error" role="alert" class="field-error mt-6">{{ error }}</p>

    <form class="mt-6 grid gap-5" @submit.prevent="submit">
      <div>
        <label for="username" class="label">Username</label>
        <input id="username" v-model="form.username" type="text" autocomplete="username" class="field" />
      </div>
      <div>
        <label for="password" class="label">Password</label>
        <input id="password" v-model="form.password" type="password" autocomplete="current-password" class="field" />
      </div>
      <button type="submit" class="btn-primary" :disabled="loading">
        {{ loading ? 'Signing in…' : 'Sign in' }}
      </button>
    </form>

    <RouterLink to="/" class="mt-8 inline-block link">Back to portfolio</RouterLink>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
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
    } else if (err.response?.status === 429) {
      error.value = 'Too many attempts. Wait a minute, then try again.'
    } else {
      error.value = 'Something went wrong. Please try again.'
    }
  } finally {
    loading.value = false
  }
}
</script>
