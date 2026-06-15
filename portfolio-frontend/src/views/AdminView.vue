<template>
  <div class="min-h-screen bg-[#031b4e] text-white">
    <div class="max-w-5xl mx-auto px-6 py-16">

      <!-- Header -->
      <div class="flex items-center justify-between mb-12">
        <div>
          <h1 class="text-3xl font-bold">Admin Dashboard</h1>
          <p class="text-gray-500 text-sm mt-1">Manage your portfolio content</p>
        </div>
        <button
          @click="logout"
          class="inline-flex items-center gap-2 text-sm text-gray-500 hover:text-white transition-colors border border-gray-800 hover:border-gray-600 rounded-lg px-4 py-2"
        >
          <HugeiconsIcon :icon="Logout01Icon" :size="15" /> Sign out
        </button>
      </div>

      <!-- Tab switcher -->
      <div class="flex gap-1 bg-gray-900 border border-gray-800 rounded-xl p-1 mb-8 w-fit">
        <button
          v-for="tab in tabs"
          :key="tab.key"
          @click="activeTab = tab.key"
          class="px-5 py-2 rounded-lg text-sm font-medium transition-colors"
          :class="activeTab === tab.key
            ? 'bg-blue-600 text-white'
            : 'text-gray-400 hover:text-white'"
        >
          {{ tab.label }}
        </button>
      </div>

      <!-- ─── Experiences Tab ─────────────────────────────────────────── -->
      <div v-if="activeTab === 'experiences'">
        <div class="flex items-center justify-between mb-6">
          <h2 class="text-lg font-semibold">Experiences</h2>
          <button @click="openCreate" class="inline-flex items-center gap-1.5 bg-blue-600 hover:bg-blue-500 text-white text-sm font-medium px-4 py-2 rounded-lg transition-colors">
            <HugeiconsIcon :icon="Add01Icon" :size="15" /> Add experience
          </button>
        </div>

        <div v-if="expLoading" class="flex justify-center py-12">
          <div class="animate-spin rounded-full h-8 w-8 border-t-2 border-blue-500"></div>
        </div>

        <div v-else class="space-y-3">
          <div
            v-for="exp in experiences"
            :key="exp.id"
            class="bg-gray-900 border border-gray-800 rounded-xl p-5 flex items-start justify-between gap-4"
          >
            <div class="min-w-0">
              <div class="flex items-center gap-2 flex-wrap">
                <span class="font-semibold">{{ exp.role }}</span>
                <span v-if="exp.current" class="px-2 py-0.5 bg-green-900/40 text-green-400 border border-green-700 rounded-full text-xs">
                  Current
                </span>
              </div>
              <p class="text-blue-400 text-sm">{{ exp.company }}</p>
              <p class="text-gray-500 text-xs mt-1 font-mono">{{ exp.periodStart }} — {{ exp.periodEnd }}</p>
            </div>
            <div class="flex gap-2 shrink-0">
              <button @click="openEdit(exp)" class="border border-gray-700 hover:border-gray-500 text-gray-400 hover:text-white text-sm px-4 py-2 rounded-lg transition-colors">Edit</button>
              <button @click="confirmDelete(exp.id, 'experience')" class="border border-red-800 hover:border-red-600 text-red-500 hover:text-red-400 text-sm px-3 py-1.5 rounded-lg transition-colors">Delete</button>
            </div>
          </div>
        </div>
      </div>

      <!-- ─── Projects Tab ───────────────────────────────────────────── -->
      <div v-if="activeTab === 'projects'">
        <div class="flex items-center justify-between mb-6">
          <h2 class="text-lg font-semibold">Projects</h2>
          <p class="text-gray-500 text-sm">Edit seeded data via the API directly for now.</p>
        </div>

        <div v-if="projLoading" class="flex justify-center py-12">
          <div class="animate-spin rounded-full h-8 w-8 border-t-2 border-blue-500"></div>
        </div>

        <div v-else class="space-y-3">
          <div
            v-for="proj in projects"
            :key="proj.id"
            class="bg-gray-900 border border-gray-800 rounded-xl p-5 flex items-start justify-between gap-4"
          >
            <div>
              <p class="font-semibold">{{ proj.name }}</p>
              <p class="text-blue-400 text-sm">{{ proj.role }}</p>
              <p class="text-gray-500 text-xs mt-1 font-mono">{{ proj.period }}</p>
              <div class="flex flex-wrap gap-1 mt-2">
                <span
                  v-for="t in proj.stack"
                  :key="t"
                  class="px-2 py-0.5 bg-gray-800 text-gray-400 rounded text-xs font-mono"
                >{{ t }}</span>
              </div>
            </div>
            <button @click="confirmDelete(proj.id, 'project')" class="border border-red-800 hover:border-red-600 text-red-500 hover:text-red-400 text-sm px-3 py-1.5 rounded-lg transition-colors shrink-0">Delete</button>
          </div>
        </div>
      </div>

    </div>

    <!-- ─── Experience Form Modal ──────────────────────────────────── -->
    <div
      v-if="modal.open"
      class="fixed inset-0 bg-black/70 flex items-center justify-center z-50 px-6"
      @click.self="modal.open = false"
    >
      <div class="bg-gray-900 border border-gray-700 rounded-2xl p-8 w-full max-w-lg max-h-[90vh] overflow-y-auto">
        <h2 class="text-xl font-bold mb-6">{{ modal.editing ? 'Edit Experience' : 'Add Experience' }}</h2>

        <div class="space-y-4">
          <div>
            <label class="block text-sm text-gray-400 mb-1.5">Company</label>
            <input v-model="modal.form.company" class="w-full bg-gray-800 border border-gray-700 rounded-lg px-4 py-3 text-white placeholder-gray-600 outline-none focus:border-blue-600 transition-colors text-sm" placeholder="Company name" />
          </div>
          <div>
            <label class="block text-sm text-gray-400 mb-1.5">Role</label>
            <input v-model="modal.form.role" class="w-full bg-gray-800 border border-gray-700 rounded-lg px-4 py-3 text-white placeholder-gray-600 outline-none focus:border-blue-600 transition-colors text-sm" placeholder="Job title" />
          </div>
          <div class="grid grid-cols-2 gap-4">
            <div>
              <label class="block text-sm text-gray-400 mb-1.5">Period Start</label>
              <input v-model="modal.form.periodStart" class="w-full bg-gray-800 border border-gray-700 rounded-lg px-4 py-3 text-white placeholder-gray-600 outline-none focus:border-blue-600 transition-colors text-sm" placeholder="January 2022" />
            </div>
            <div>
              <label class="block text-sm text-gray-400 mb-1.5">Period End</label>
              <input v-model="modal.form.periodEnd" class="w-full bg-gray-800 border border-gray-700 rounded-lg px-4 py-3 text-white placeholder-gray-600 outline-none focus:border-blue-600 transition-colors text-sm" placeholder="Present" />
            </div>
          </div>
          <div class="flex items-center gap-3">
            <input
              id="is-current"
              v-model="modal.form.current"
              type="checkbox"
              class="w-4 h-4 accent-blue-600"
            />
            <label for="is-current" class="text-sm text-gray-300">Current position</label>
          </div>
          <div>
            <label class="block text-sm text-gray-400 mb-1.5">Sort Order</label>
            <input v-model.number="modal.form.sortOrder" type="number" class="w-full bg-gray-800 border border-gray-700 rounded-lg px-4 py-3 text-white placeholder-gray-600 outline-none focus:border-blue-600 transition-colors text-sm" placeholder="1" />
          </div>
          <div>
            <label class="block text-sm text-gray-400 mb-1.5">Responsibilities <span class="text-gray-600">(one per line)</span></label>
            <textarea
              v-model="modal.responsibilitiesText"
              rows="6"
              class="w-full bg-gray-800 border border-gray-700 rounded-lg px-4 py-3 text-white placeholder-gray-600 outline-none focus:border-blue-600 transition-colors text-sm resize-none"
              placeholder="Lead development team&#10;Build REST APIs&#10;..."
            />
          </div>
        </div>

        <!-- Form error -->
        <p v-if="modal.error" class="text-red-400 text-sm mt-4">{{ modal.error }}</p>

        <div class="flex gap-3 mt-6">
          <button
            @click="saveExperience"
            :disabled="modal.saving"
            class="flex-1 bg-blue-600 hover:bg-blue-500 text-white text-sm font-medium px-4 py-2 rounded-lg transition-colors disabled:opacity-50"
          >
            {{ modal.saving ? 'Saving…' : (modal.editing ? 'Save changes' : 'Create') }}
          </button>
          <button @click="modal.open = false" class="border border-gray-700 hover:border-gray-500 text-gray-400 hover:text-white text-sm px-6 py-2 rounded-lg transition-colors">Cancel</button>
        </div>
      </div>
    </div>

    <!-- ─── Delete Confirmation Modal ────────────────────────────── -->
    <div
      v-if="deleteConfirm.open"
      class="fixed inset-0 bg-black/70 flex items-center justify-center z-50 px-6"
      @click.self="deleteConfirm.open = false"
    >
      <div class="bg-gray-900 border border-gray-700 rounded-2xl p-8 w-full max-w-sm text-center">
        <p class="text-lg font-semibold mb-2">Delete this item?</p>
        <p class="text-gray-400 text-sm mb-8">This action cannot be undone.</p>
        <div class="flex gap-3">
          <button
            @click="executeDelete"
            :disabled="deleteConfirm.deleting"
            class="flex-1 bg-red-700 hover:bg-red-600 disabled:opacity-50 text-white rounded-lg py-2.5 font-medium transition-colors"
          >
            {{ deleteConfirm.deleting ? 'Deleting…' : 'Yes, delete' }}
          </button>
          <button @click="deleteConfirm.open = false" class="flex-1 border border-gray-700 hover:border-gray-500 text-gray-400 hover:text-white text-sm px-4 py-2 rounded-lg transition-colors">Cancel</button>
        </div>
      </div>
    </div>

  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { HugeiconsIcon } from '@hugeicons/vue'
import { Add01Icon, Logout01Icon } from '@hugeicons/core-free-icons'
import {
  getExperiences, createExperience, updateExperience, deleteExperience,
  getProjects, deleteProject,
} from '@/api/portfolio'

const router = useRouter()

// ─── Tabs ──────────────────────────────────────────────────────────────────
const tabs = [
  { key: 'experiences', label: 'Experiences' },
  { key: 'projects',    label: 'Projects'    },
]
const activeTab = ref('experiences')

// ─── Experiences state ──────────────────────────────────────────────────────
const experiences = ref([])
const expLoading  = ref(false)

async function loadExperiences() {
  expLoading.value = true
  try {
    const res = await getExperiences()
    experiences.value = res.data
  } finally {
    expLoading.value = false
  }
}

// ─── Projects state ─────────────────────────────────────────────────────────
const projects   = ref([])
const projLoading = ref(false)

async function loadProjects() {
  projLoading.value = true
  try {
    const res = await getProjects()
    projects.value = res.data
  } finally {
    projLoading.value = false
  }
}

// Load data when tab changes
watch(activeTab, (tab) => {
  if (tab === 'experiences' && experiences.value.length === 0) loadExperiences()
  if (tab === 'projects'    && projects.value.length === 0)    loadProjects()
}, { immediate: true })

// ─── Experience modal ──────────────────────────────────────────────────────
const blankForm = () => ({
  company: '', role: '', periodStart: '', periodEnd: '',
  current: false, sortOrder: 1, responsibilities: [],
})

const modal = reactive({
  open: false,
  editing: false,
  editingId: null,
  form: blankForm(),
  responsibilitiesText: '',
  saving: false,
  error: null,
})

function openCreate() {
  modal.editing = false
  modal.editingId = null
  modal.form = blankForm()
  modal.responsibilitiesText = ''
  modal.error = null
  modal.open = true
}

function openEdit(exp) {
  modal.editing = true
  modal.editingId = exp.id
  modal.form = {
    company: exp.company,
    role: exp.role,
    periodStart: exp.periodStart,
    periodEnd: exp.periodEnd,
    current: exp.current,
    sortOrder: exp.sortOrder,
    responsibilities: [...exp.responsibilities],
  }
  // Convert array to textarea text
  // Laravel: implode("\n", $responsibilities)
  modal.responsibilitiesText = exp.responsibilities.join('\n')
  modal.error = null
  modal.open = true
}

async function saveExperience() {
  modal.error = null
  modal.saving = true

  // Convert textarea lines back to array
  // Laravel: explode("\n", $text)
  const responsibilities = modal.responsibilitiesText
    .split('\n')
    .map(s => s.trim())
    .filter(s => s.length > 0)

  const payload = { ...modal.form, responsibilities }

  try {
    if (modal.editing) {
      await updateExperience(modal.editingId, payload)
    } else {
      await createExperience(payload)
    }
    modal.open = false
    await loadExperiences()
  } catch (err) {
    modal.error = err.response?.data?.message ?? 'Failed to save. Please try again.'
  } finally {
    modal.saving = false
  }
}

// ─── Delete confirmation ────────────────────────────────────────────────────
const deleteConfirm = reactive({
  open: false,
  id: null,
  type: null,
  deleting: false,
})

function confirmDelete(id, type) {
  deleteConfirm.id = id
  deleteConfirm.type = type
  deleteConfirm.deleting = false
  deleteConfirm.open = true
}

async function executeDelete() {
  deleteConfirm.deleting = true
  try {
    if (deleteConfirm.type === 'experience') {
      await deleteExperience(deleteConfirm.id)
      await loadExperiences()
    } else if (deleteConfirm.type === 'project') {
      await deleteProject(deleteConfirm.id)
      await loadProjects()
    }
    deleteConfirm.open = false
  } finally {
    deleteConfirm.deleting = false
  }
}

// ─── Logout ────────────────────────────────────────────────────────────────
function logout() {
  localStorage.removeItem('token')
  router.push('/login')
}

onMounted(() => {
  if (!localStorage.getItem('token')) {
    router.push('/login')
  }
})
</script>

