<template>
  <aside class="sidebar">
    <div class="sidebar-header">
      <img class="sidebar-logo" src="../img/icon_sys.png" alt="" />
      <div class="sidebar-title">项目管理平台</div>
    </div>
    <nav class="sidebar-nav">
      <div
        class="nav-item"
        :class="{ active: !currentProjectId }"
        @click="$emit('selectProject', '')"
      >
        全部项目
      </div>
      <div
        v-for="p in projects"
        :key="p.projectId"
        class="nav-item"
        :class="{ active: currentProjectId === p.projectId }"
        @click="$emit('selectProject', p.projectId)"
      >
        <span style="flex:1;overflow:hidden;text-overflow:ellipsis;white-space:nowrap">{{ p.projectName }}</span>
      </div>
    </nav>
    <div class="sidebar-footer">
      <button class="btn-add-project" @click="$emit('navigate', 'projects')">
        <span>⚙</span> 项目管理
      </button>
      <button class="btn-settings" @click="$emit('showSettings')">
        <span>⚙</span> 全局配置
      </button>
      <button class="btn-shutdown" @click="handleShutdown">
        <span>⏻</span> 关闭服务
      </button>
    </div>
  </aside>
</template>

<script>
export default {
  name: 'AppSidebar',
  props: {
    currentView: String,
    projects: Array,
    currentProjectId: String
  },
  emits: ['navigate', 'selectProject', 'showCreate', 'showSettings'],
  methods: {
    async handleShutdown() {
      if (!confirm('确定要关闭服务吗？关闭后页面将无法访问。')) return
      try {
        await fetch('/shutdown', { method: 'POST' })
        document.body.innerHTML = '<div style="display:flex;align-items:center;justify-content:center;height:100vh;font-size:18px;color:#6C8CFF;">服务已关闭</div>'
      } catch (e) {
        document.body.innerHTML = '<div style="display:flex;align-items:center;justify-content:center;height:100vh;font-size:18px;color:#6C8CFF;">服务已关闭</div>'
      }
    }
  }
}
</script>
