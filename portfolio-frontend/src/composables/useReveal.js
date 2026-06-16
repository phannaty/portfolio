import { onMounted, onUnmounted } from 'vue'

export function useReveal() {
  let observer = null

  function observe() {
    if (!observer) return
    document.querySelectorAll('[data-reveal]:not(.revealed)').forEach((el) =>
      observer.observe(el)
    )
  }

  onMounted(() => {
    observer = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            entry.target.classList.add('revealed')
            observer.unobserve(entry.target)
          }
        })
      },
      { threshold: 0.08, rootMargin: '0px 0px -30px 0px' }
    )
    observe()
  })

  onUnmounted(() => observer?.disconnect())

  return { observe }
}
