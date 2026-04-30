<template>
  <div class="filter-bar">
    <div class="filter-selects">
      <CustomSelect
        v-model="statusFilter"
        :options="statusOptions"
        placeholder="全部状态"
        @change="doFilter"
      />
      <CustomSelect
        v-if="projects.length > 0"
        v-model="projectFilter"
        :options="projectOptions"
        placeholder="全部系统"
        @change="doFilter"
      />
    </div>
    <div class="filter-right">
      <div class="filter-search">
        <span class="filter-search-icon">🔍</span>
        <input type="text" class="filter-search-input" v-model="searchQuery" placeholder="搜索更新包名称" @keyup.enter="doFilter" />
      </div>
      <button class="btn btn-primary" @click="$emit('showCreate')">＋ 新增更新包</button>
    </div>
  </div>
</template>

<script>
import { ref, computed } from 'vue'
import CustomSelect from './CustomSelect.vue'

export default {
  name: 'FilterBar',
  components: { CustomSelect },
  props: {
    projects: { type: Array, default: () => [] }
  },
  emits: ['filter', 'showCreate'],
  setup(props, { emit }) {
    const statusFilter = ref('')
    const projectFilter = ref('')
    const searchQuery = ref('')

    const statusOptions = [
      { label: '全部状态', value: '' },
      { label: '已完成', value: 'completed' },
      { label: '打包失败', value: 'failed' },
      { label: '已推送', value: 'pushed' }
    ]

    const projectOptions = computed(() => [
      { label: '全部系统', value: '' },
      ...props.projects.map(p => ({ label: p.projectName, value: p.projectId }))
    ])

    function doFilter() {
      emit('filter', { status: statusFilter.value, search: searchQuery.value, project: projectFilter.value })
    }

    return { statusFilter, projectFilter, searchQuery, statusOptions, projectOptions, doFilter }
  }
}
</script>
