<template>
  <div>
    <div class="page">

      <!-- Header -->
      <div class="flex flex-wrap items-center justify-between gap-4 mb-10">
        <div>
          <h1 class="text-3xl sm:text-4xl">Admin dashboard</h1>
          <p class="mt-1">Manage your portfolio content</p>
        </div>
        <button
          @click="logout"
          class="btn-quiet"
        >
          <HugeiconsIcon :icon="Logout01Icon" :size="15" /> Sign out
        </button>
      </div>

      <!-- Tab switcher -->
      <div class="flex gap-6 border-b border-navy/15 mb-8">
        <button
          v-for="tab in tabs"
          :key="tab.key"
          @click="activeTab = tab.key"
          class="py-2 -mb-px border-b-[3px] font-semibold transition-colors"
          :class="activeTab === tab.key
            ? 'border-accent'
            : 'border-transparent hover:border-navy/30'"
        >
          {{ tab.label }}
        </button>
      </div>

      <!-- ─── Experiences Tab ─────────────────────────────────────────── -->
      <div v-if="activeTab === 'experiences'">
        <div class="flex items-center justify-between mb-6">
          <h2 class="text-2xl">Experiences</h2>
          <button @click="openCreate" class="btn-navy">
            <HugeiconsIcon :icon="Add01Icon" :size="15" /> Add experience
          </button>
        </div>

        <div v-if="expLoading" class="flex justify-center py-12">
          <div class="animate-spin rounded-full h-8 w-8 border-t-2 border-navy"></div>
        </div>

        <div v-else class="space-y-3">
          <div
            v-for="exp in experiences"
            :key="exp.id"
            class="bg-white border border-navy/15 rounded-xl p-5 flex flex-wrap items-start justify-between gap-4"
          >
            <div class="min-w-0">
              <div class="flex items-center gap-2 flex-wrap">
                <span class="font-semibold">{{ exp.role }}</span>
                <span v-if="exp.current" class="px-2 py-0.5 border border-navy rounded-full text-sm">
                  Current
                </span>
              </div>
              <p class="">{{ exp.company }}</p>
              <p class="text-sm mt-1">{{ exp.periodStart }} — {{ exp.periodEnd }}</p>
            </div>
            <div class="flex gap-2 shrink-0">
              <button @click="openEdit(exp)" class="btn-quiet">Edit</button>
              <button @click="confirmDelete(exp.id, 'experience')" class="btn-quiet !border-error text-error hover:!bg-error hover:!text-white">Delete</button>
            </div>
          </div>
        </div>
      </div>

      <!-- ─── Projects Tab ───────────────────────────────────────────── -->
      <div v-if="activeTab === 'projects'">
        <div class="flex items-center justify-between mb-6">
          <h2 class="text-2xl">Projects</h2>
          <p class="text-sm">Edit seeded data via the API directly for now.</p>
        </div>

        <div v-if="projLoading" class="flex justify-center py-12">
          <div class="animate-spin rounded-full h-8 w-8 border-t-2 border-navy"></div>
        </div>

        <div v-else class="space-y-3">
          <div
            v-for="proj in projects"
            :key="proj.id"
            class="bg-white border border-navy/15 rounded-xl p-5 flex flex-wrap items-start justify-between gap-4"
          >
            <div>
              <p class="font-semibold">{{ proj.name }}</p>
              <p class="">{{ proj.role }}</p>
              <p class="text-sm mt-1">{{ proj.period }}</p>
              <div class="flex flex-wrap gap-1 mt-2">
                <span
                  v-for="t in proj.stack"
                  :key="t"
                  class="px-2 py-0.5 bg-paper rounded text-sm"
                >{{ t }}</span>
              </div>
            </div>
            <button @click="confirmDelete(proj.id, 'project')" class="btn-quiet !border-error text-error hover:!bg-error hover:!text-white">Delete</button>
          </div>
        </div>
      </div>

    </div>

    <!-- ─── Experience Form Modal ──────────────────────────────────── -->
    <div
      v-if="modal.open"
      class="fixed inset-0 bg-navy/60 flex items-center justify-center z-50 px-5"
      role="dialog" aria-modal="true"
      @click.self="modal.open = false"
    >
      <div class="bg-white rounded-2xl p-6 sm:p-8 w-full max-w-lg max-h-[90vh] overflow-y-auto">
        <h2 class="text-2xl mb-6">{{ modal.editing ? 'Edit Experience' : 'Add Experience' }}</h2>

        <div class="space-y-4">
          <div>
            <label for="exp-1" class="label">Company</label>
            <input id="exp-1" v-model="modal.form.company" class="field" placeholder="Company name" />
          </div>
          <div>
            <label for="exp-2" class="label">Role</label>
            <input id="exp-2" v-model="modal.form.role" class="field" placeholder="Job title" />
          </div>
          <div class="grid grid-cols-2 gap-4">
            <div>
              <label for="exp-3" class="label">Period Start</label>
              <input id="exp-3" v-model="modal.form.periodStart" class="field" placeholder="January 2022" />
            </div>
            <div>
              <label for="exp-4" class="label">Period End</label>
              <input id="exp-4" v-model="modal.form.periodEnd" class="field" placeholder="Present" />
            </div>
          </div>
          <div class="flex items-center gap-3">
            <input
              id="is-current"
              v-model="modal.form.current"
              type="checkbox"
              class="w-4 h-4 accent-accent"
            />
            <label for="is-current" >Current position</label>
          </div>
          <div>
            <label for="exp-5" class="label">Sort Order</label>
            <input id="exp-5" v-model.number="modal.form.sortOrder" type="number" class="field" placeholder="1" />
          </div>
          <div>
            <label for="exp-6" class="label">Responsibilities <span class="font-normal">(one per line)</span></label>
            <textarea id="exp-6" v-model="modal.responsibilitiesText"
              rows="6"
              class="field"
              placeholder="Lead development team&#10;Build REST APIs&#10;..."
            />
          </div>
        </div>

        <!-- Form error -->
        <p v-if="modal.error" class="field-error mt-4">{{ modal.error }}</p>

        <div class="flex gap-3 mt-6">
          <button
            @click="saveExperience"
            :disabled="modal.saving"
            class="flex-1 btn-navy"
          >
            {{ modal.saving ? 'Saving…' : (modal.editing ? 'Save changes' : 'Create') }}
          </button>
          <button @click="modal.open = false" class="btn-quiet">Cancel</button>
        </div>
      </div>
    </div>

    <!-- ─── Delete Confirmation Modal ────────────────────────────── -->
    <div
      v-if="deleteConfirm.open"
      class="fixed inset-0 bg-navy/60 flex items-center justify-center z-50 px-5"
      role="dialog" aria-modal="true"
      @click.self="deleteConfirm.open = false"
    >
      <div class="bg-white rounded-2xl p-6 sm:p-8 w-full max-w-sm text-center">
        <p class="font-title font-bold text-xl mb-2">Delete this item?</p>
        <p class="mb-8">This action cannot be undone.</p>
        <div class="flex gap-3">
          <button
            @click="executeDelete"
            :disabled="deleteConfirm.deleting"
            class="flex-1 btn-navy !bg-error !border-error"
          >
            {{ deleteConfirm.deleting ? 'Deleting…' : 'Yes, delete' }}
          </button>
          <button @click="deleteConfirm.open = false" class="flex-1 btn-quiet">Cancel</button>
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

