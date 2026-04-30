<template>
  <div class="tree-node">
    <div class="tree-node-header" @click="tree.toggleFile(projectId, file.path)">
      <span class="tree-toggle placeholder">▶</span>
      <input type="checkbox" class="tree-checkbox"
        :checked="checked" @click.stop="tree.toggleFile(projectId, file.path)">
      <span class="tree-icon file">–</span>
      <span class="tree-label" :title="file.path">{{ displayName }}</span>
      <span v-if="file.fileStatus === 'committed'" class="file-status status-committed" :title="file.commitTime || ''">已提交</span>
      <span v-else-if="file.fileStatus === 'uncommitted'" class="file-status status-uncommitted">未提交</span>
    </div>
  </div>
</template>

<script>
import { computed } from 'vue'

export default {
  name: 'FileTreeNode',
  props: {
    projectId: String,
    file: Object,
    tree: Object
  },
  setup(props) {
    const checked = computed(() => props.tree.isChecked(props.projectId, props.file.path))
    const displayName = computed(() => {
      const name = props.file.name || props.file.path
      const idx = name.lastIndexOf('/')
      return idx >= 0 ? name.substring(idx + 1) : name
    })
    return { checked, displayName }
  }
}
</script>
