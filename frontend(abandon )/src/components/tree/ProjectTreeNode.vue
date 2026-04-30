<template>
  <div class="tree-node">
    <div class="tree-node-header" @click="tree.toggleExpand(project.id)">
      <span class="tree-toggle" :class="{ expanded: tree.isExpanded(project.id) }">▶</span>
      <input type="checkbox" class="tree-checkbox"
        :checked="allChecked" :style="{ opacity: someChecked && !allChecked ? 0.5 : 1 }"
        @click.stop="tree.toggleProject(project.id, allFiles, $event.target.checked)">
      <span class="tree-icon">📁</span>
      <span class="tree-label">{{ project.label }}</span>
      <span class="tree-root-badge" :class="project.hasChanges ? 'has-changes' : 'no-changes'">
        {{ project.hasChanges ? '有变更' : '无变更' }}
      </span>
      <span class="tree-count" v-if="allFiles.length > 0">{{ allFiles.length }}</span>
    </div>
    <div class="tree-children" :class="{ collapsed: !tree.isExpanded(project.id) }">
      <div v-if="tree.state.loadingFiles[project.id]" class="loading-text">加载文件列表中...</div>
      <template v-else-if="projData && projData.groups">
        <GroupTreeNode v-for="group in projData.groups" :key="group.type"
          :project-id="project.id" :group="group" :tree="tree" />
        <div v-if="projData.groups.length === 0" class="loading-text" style="padding:8px;color:#80868b">无变更文件</div>
      </template>
      <div v-else-if="tree.isExpanded(project.id)" class="loading-text">点击展开后加载文件...</div>
    </div>
  </div>
</template>

<script>
import { computed } from 'vue'
import GroupTreeNode from './GroupTreeNode.vue'

export default {
  name: 'ProjectTreeNode',
  components: { GroupTreeNode },
  props: {
    project: Object,
    tree: Object
  },
  setup(props) {
    const allFiles = computed(() => props.tree.getAllProjectFiles(props.project.id))
    const projData = computed(() => props.tree.getProjectFiles(props.project.id))
    const allChecked = computed(() => props.tree.isProjectAllChecked(props.project.id, allFiles.value))
    const someChecked = computed(() => props.tree.state.checkedFiles[props.project.id]?.size > 0)

    return { allFiles, projData, allChecked, someChecked }
  }
}
</script>
