<template>
  <div class="tree-node">
    <div class="tree-node-header" @click="tree.toggleExpand(expandKey)">
      <span class="tree-toggle" :class="{ expanded: tree.isExpanded(expandKey) }">▶</span>
      <input type="checkbox" class="tree-checkbox"
        :checked="allChecked" :style="{ opacity: someChecked && !allChecked ? 0.5 : 1 }"
        @click.stop="tree.toggleDir(projectId, node, $event.target.checked)">
      <span class="tree-icon">📁</span>
      <span class="tree-label">{{ node.name }}</span>
      <span class="tree-count">{{ fileCount }}</span>
    </div>
    <div class="tree-children" :class="{ collapsed: !tree.isExpanded(expandKey) }">
      <DirTreeNode v-for="name in sortedDirNames" :key="name"
        :project-id="projectId" :group-key="groupKey"
        :node="node.children[name]" :tree="tree" />
      <FileTreeNode v-for="file in node.files" :key="file.path"
        :project-id="projectId" :file="file" :tree="tree" />
    </div>
  </div>
</template>

<script>
import { computed } from 'vue'
import { countFilesInNode } from '../../utils/treeRender.js'
import FileTreeNode from './FileTreeNode.vue'

export default {
  name: 'DirTreeNode',
  components: { FileTreeNode },
  props: {
    projectId: String,
    groupKey: String,
    node: Object,
    tree: Object
  },
  setup(props) {
    const expandKey = computed(() => props.groupKey + '::' + props.node.path)
    const fileCount = computed(() => countFilesInNode(props.node))
    const sortedDirNames = computed(() => Object.keys(props.node.children).sort())
    const allChecked = computed(() => props.tree.isDirAllChecked(props.projectId, props.node))
    const someChecked = computed(() => props.tree.isDirSomeChecked(props.projectId, props.node))

    return { expandKey, fileCount, sortedDirNames, allChecked, someChecked }
  }
}
</script>
