<template>
  <div class="page grid md:grid-cols-[1fr_1.2fr] gap-12 md:gap-16 items-start">
    <div>
      <h1 class="page-title">Let's talk</h1>
      <p class="page-intro">
        I'm open to fintech, digital banking and leadership roles. Send me a message and I'll
        reply within 24 hours.
      </p>
      <dl class="mt-10 grid gap-6">
        <div v-for="item in contactItems" :key="item.label" class="flex items-start gap-4">
          <HugeiconsIcon :icon="item.icon" :size="24" class="text-accent shrink-0 mt-0.5" />
          <div>
            <dt class="font-semibold">{{ item.label }}</dt>
            <dd class="text-lg">
              <a v-if="item.href" :href="item.href" class="link">{{ item.value }}</a>
              <template v-else>{{ item.value }}</template>
            </dd>
          </div>
        </div>
      </dl>
    </div>

    <div class="bg-white border border-navy/15 rounded-2xl p-6 sm:p-9">
      <div v-if="success" role="status">
        <h2 class="text-2xl">Message sent</h2>
        <p class="mt-3 mb-7">{{ success }}</p>
        <button type="button" class="btn-quiet" @click="success = null">Send another message</button>
      </div>

      <form v-else novalidate class="grid gap-5" @submit.prevent="submit">
        <div>
          <label for="name" class="label">Name</label>
          <input id="name" v-model="form.name" type="text" autocomplete="name" class="field"
            :aria-invalid="!!errors.name" aria-describedby="name-error" />
          <p v-if="errors.name" id="name-error" class="field-error">{{ errors.name }}</p>
        </div>
        <div>
          <label for="email" class="label">Email</label>
          <input id="email" v-model="form.email" type="email" autocomplete="email" class="field"
            :aria-invalid="!!errors.email" aria-describedby="email-error" />
          <p v-if="errors.email" id="email-error" class="field-error">{{ errors.email }}</p>
        </div>
        <div>
          <label for="message" class="label">Message</label>
          <textarea id="message" v-model="form.message" rows="6" maxlength="2000" class="field resize-y"
            placeholder="Tell me about the role or project"
            :aria-invalid="!!errors.message" aria-describedby="message-error message-count" />
          <p v-if="errors.message" id="message-error" class="field-error">{{ errors.message }}</p>
          <p id="message-count" class="mt-1 text-sm tabular-nums">{{ form.message.length }} of 2000 characters</p>
        </div>
        <p v-if="failure" role="alert" class="field-error">{{ failure }}</p>
        <button type="submit" class="btn-primary" :disabled="submitting">
          {{ submitting ? 'Sending…' : 'Send message' }}
        </button>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { HugeiconsIcon } from '@hugeicons/vue'
import { Mail01Icon, CallIcon, Location01Icon } from '@hugeicons/core-free-icons'
import { sendContact } from '@/api/portfolio'

const form       = reactive({ name: '', email: '', message: '' })
const errors     = ref({})
const failure    = ref(null)
const submitting = ref(false)
const success    = ref(null)

const contactItems = [
  { label: 'Email',    icon: Mail01Icon,     value: 'phanna.ty88@gmail.com', href: 'mailto:phanna.ty88@gmail.com' },
  { label: 'Phone',    icon: CallIcon,       value: '+855 98 889 007',       href: 'tel:+85598889007'             },
  { label: 'Location', icon: Location01Icon, value: 'Phnom Penh, Cambodia',  href: null                           },
]

async function submit() {
  errors.value = {}
  failure.value = null
  submitting.value = true
  try {
    const res = await sendContact(form)
    success.value = res.data.message
    Object.assign(form, { name: '', email: '', message: '' })
  } catch (err) {
    const status = err.response?.status
    if (status === 422) {
      errors.value = err.response.data.fields
    } else if (status === 429) {
      failure.value = 'Too many messages in a short time. Wait a minute, then send again.'
    } else {
      failure.value = "Your message wasn't sent. Try again, or email me directly."
    }
  } finally {
    submitting.value = false
  }
}
</script>
