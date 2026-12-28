<template>
  <p v-if="loading" role="status" class="py-16 text-navy/75">Loading…</p>
  <p v-else-if="failed" role="alert" class="py-16">
    This part of the page didn't load. Refresh the page to try again.
  </p>
  <slot v-else />
</template>

<script setup>
defineProps({ loading: Boolean, failed: Boolean })
</script>
