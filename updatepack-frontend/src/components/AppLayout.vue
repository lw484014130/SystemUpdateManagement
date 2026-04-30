<template>
  <div class="app-layout">
    <AppSidebar
      :current-view="currentView"
      :projects="projects"
      :current-project-id="currentProjectId"
      @navigate="$emit('navigate', $event)"
      @select-project="$emit('selectProject', $event)"
      @show-create="$emit('showCreate')"
      @show-settings="$emit('showSettings')"
    />
    <main class="main-content" :class="{ 'hide-orb': currentView !== 'list' }">
      <slot />
    </main>
  </div>
</template>

<script>
import AppSidebar from './AppSidebar.vue'

export default {
  name: 'AppLayout',
  components: { AppSidebar },
  props: {
    currentView: String,
    projects: Array,
    currentProjectId: String
  },
  emits: ['navigate', 'selectProject', 'showCreate', 'showSettings']
}
</script>
