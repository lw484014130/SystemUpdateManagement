<template>
  <AppLayout
    :current-view="currentView"
    :projects="projects"
    :current-project-id="currentProjectId"
    @navigate="handleNavigate"
    @select-project="onSelectProject"
    @show-create="showCreate = true"
    @show-settings="showSettings = true"
  >
    <PackageListView v-if="currentView === 'list'"
      :projects="projects" :current-project-id="currentProjectId"
      :total-packages="totalPackages"
      @switch-view="currentView = $event"
      @select-project="onSelectProject"
      @show-settings="showSettings = true"
      @show-create="showCreate = true"
    />
    <ProjectManageView v-else-if="currentView === 'projects'"
      :projects="projects"
      @switch-view="currentView = $event"
      @refresh="refreshProjects"
    />
    <!-- 占位页面 -->
    <div v-else class="main-container" style="display:flex;align-items:center;justify-content:center;">
      <div class="empty-state">
        <div class="empty-icon">🚧</div>
        <p>功能开发中，敬请期待</p>
      </div>
    </div>
  </AppLayout>
  <SettingsDialog v-if="showSettings" @close="showSettings = false" />
  <PackageCreateDialog v-if="showCreate"
    :projects="projects" :current-project-id="currentProjectId"
    @close="showCreate = false"
    @created="onPackageCreated"
  />
</template>

<script>
import { ref, onMounted } from 'vue'
import api from './api/index.js'
import AppLayout from './components/AppLayout.vue'
import PackageListView from './views/PackageListView.vue'
import ProjectManageView from './views/ProjectManageView.vue'
import SettingsDialog from './components/SettingsDialog.vue'
import PackageCreateDialog from './components/PackageCreateDialog.vue'

export default {
  name: 'App',
  components: { AppLayout, PackageListView, ProjectManageView, SettingsDialog, PackageCreateDialog },
  setup() {
    const currentView = ref('list')
    const projects = ref([])
    const currentProjectId = ref('')
    const showSettings = ref(false)
    const showCreate = ref(false)
    const totalPackages = ref(0)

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
      currentView.value = 'list'
    }

    function handleNavigate(view) {
      currentView.value = view
    }

    function onPackageCreated() {
      showCreate.value = false
    }

    onMounted(() => refreshProjects())

    return { currentView, projects, currentProjectId, showSettings, showCreate, totalPackages, refreshProjects, onSelectProject, handleNavigate, onPackageCreated }
  }
}
</script>
