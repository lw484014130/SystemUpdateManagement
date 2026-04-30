<template>
  <div class="file-tree-container">
    <div v-if="tree.state.loadingProjects" class="tree-empty">
      <div class="spinner"></div><p style="margin-top:12px">正在扫描工程...</p>
    </div>
    <div v-else-if="tree.state.projects.length === 0" class="tree-empty">
      <div class="tree-empty-icon">📂</div><p>请先点击"扫描工程"</p>
    </div>
    <template v-else>
      <div class="tree-summary">
        <span>已选 <strong>{{ tree.getTotalChecked() }}</strong> / {{ totalFiles }} 个文件</span>
        <span>{{ tree.state.projects.length }} 个工程</span>
      </div>
      <div class="file-tree">
        <ProjectTreeNode v-for="proj in tree.state.projects" :key="proj.id"
          :project="proj" :tree="tree" />
      </div>
    </template>
  </div>
</template>

<script>
import { computed } from 'vue'
import ProjectTreeNode from './tree/ProjectTreeNode.vue'

export default {
  name: 'FileTree',
  components: { ProjectTreeNode },
  props: { tree: Object },
  setup(props) {
    const totalFiles = computed(() => {
      return props.tree.state.fileData.reduce((sum, f) => sum + f.totalFiles, 0)
    })
    return { totalFiles }
  }
}
</script>
