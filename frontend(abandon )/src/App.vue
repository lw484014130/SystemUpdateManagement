<template>
  <div id="app-root">
    <PackageListView v-if="currentView === 'list'"
      :projects="projects" :current-project-id="currentProjectId"
      @switch-view="currentView = $event"
      @select-project="onSelectProject"
      @show-settings="showSettings = true"
      @show-create="showCreate = true"
    />
    <ProjectManageView v-else
      :projects="projects"
      @switch-view="currentView = $event"
      @refresh="refreshProjects"
    />
    <ThemeSwitcher />
    <SettingsDialog v-if="showSettings" @close="showSettings = false" />
    <PackageCreateDialog v-if="showCreate"
      :projects="projects" :current-project-id="currentProjectId"
      @close="showCreate = false"
      @created="onPackageCreated"
    />
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import api from './api/index.js'
import PackageListView from './views/PackageListView.vue'
import ProjectManageView from './views/ProjectManageView.vue'
import ThemeSwitcher from './components/ThemeSwitcher.vue'
import SettingsDialog from './components/SettingsDialog.vue'
import PackageCreateDialog from './components/PackageCreateDialog.vue'

export default {
  name: 'App',
  components: { PackageListView, ProjectManageView, ThemeSwitcher, SettingsDialog, PackageCreateDialog },
  setup() {
    const currentView = ref('list')
    const projects = ref([])
    const currentProjectId = ref('')
    const showSettings = ref(false)
    const showCreate = ref(false)

    async function refreshProjects() {
      try {
        const data = await api.listProjects()
        projects.value = data.rows || []
        for (const p of projects.value) {
          if (p.isDefault === 1) {
            currentProjectId.value = p.projectId
            break
          }
        }
      } catch (e) { /* ignore */ }
    }

    function onSelectProject(id) {
      currentProjectId.value = id
    }

    function onPackageCreated() {
      showCreate.value = false
    }

    onMounted(() => refreshProjects())

    return { currentView, projects, currentProjectId, showSettings, showCreate, refreshProjects, onSelectProject, onPackageCreated }
  }
}
</script>
