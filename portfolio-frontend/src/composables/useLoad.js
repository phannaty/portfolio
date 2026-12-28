import { ref, onMounted } from 'vue'

// Loads one API resource for a page and tracks its loading and error state.
export function useLoad(request, initial) {
  const data    = ref(initial)
  const loading = ref(true)
  const failed  = ref(false)

  onMounted(async () => {
    try {
      data.value = (await request()).data
    } catch {
      failed.value = true
    } finally {
      loading.value = false
    }
  })

  return { data, loading, failed }
}
