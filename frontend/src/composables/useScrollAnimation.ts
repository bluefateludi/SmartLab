import { onMounted, onUnmounted, type Ref } from 'vue'

export function useScrollAnimation(containerRef?: Ref<HTMLElement | null>) {
  let observer: IntersectionObserver | null = null

  function init() {
    observer = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            entry.target.classList.add('is-visible')
            observer?.unobserve(entry.target)
          }
        })
      },
      { threshold: 0.1, rootMargin: '0px 0px -50px 0px' }
    )

    const root = containerRef?.value ?? document
    const elements = root.querySelectorAll('.scroll-reveal')
    elements.forEach((el) => observer?.observe(el))
  }

  onMounted(() => {
    requestAnimationFrame(init)
  })

  onUnmounted(() => {
    observer?.disconnect()
    observer = null
  })

  return { init }
}
