<template>
  <div class="tree-node">
    <div class="tree-node-header" @click="tree.toggleExpand(groupKey)">
      <span class="tree-toggle" :class="{ expanded: tree.isExpanded(groupKey) }">▶</span>
      <input type="checkbox" class="tree-checkbox"
        :checked="allChecked" :style="{ opacity: someChecked && !allChecked ? 0.5 : 1 }"
        @click.stop="tree.toggleGroup(projectId, group.files, $event.target.checked)">
      <span class="tree-icon" :class="group.type">{{ icon }}</span>
      <span class="tree-label">{{ group.label }}</span>
      <span class="tree-count">{{ group.files.length }}</span>
    </div>
    <div class="tree-children" :class="{ collapsed: !tree.isExpanded(groupKey) }">
      <DirTreeNode v-for="name in sortedDirNames" :key="name"
        :project-id="projectId" :group-key="groupKey"
        :node="dirTree.children[name]" :tree="tree" />
      <FileTreeNode v-for="file in dirTree.files" :key="file.path"
        :project-id="projectId" :file="file" :tree="tree" />
    </div>
  </div>
</template>

<script>
import { computed } from 'vue'
import { buildDirTree } from '../../utils/treeRender.js'
import DirTreeNode from './DirTreeNode.vue'
import FileTreeNode from './FileTreeNode.vue'

const ICONS = { java: '☕', resources: '📄', webapp: '🌐' }

export default {
  name: 'GroupTreeNode',
  components: { DirTreeNode, FileTreeNode },
  props: {
    projectId: String,
    group: Object,
    tree: Object
  },
  setup(props) {
    const groupKey = computed(() => props.projectId + '|' + props.group.type)
    const icon = computed(() => ICONS[props.group.type] || '📄')
    const dirTree = computed(() => buildDirTree(props.group.files, props.group.type))
    const sortedDirNames = computed(() => Object.keys(dirTree.value.children).sort())
    const allChecked = computed(() => props.tree.isGroupAllChecked(props.projectId, props.group.files))
    const someChecked = computed(() => {
      const set = props.tree.state.checkedFiles[props.projectId]
      if (!set || set.size === 0) return false
      return props.group.files.some(f => set.has(f.path))
    })

    return { groupKey, icon, dirTree, sortedDirNames, allChecked, someChecked }
  }
}
</script>
