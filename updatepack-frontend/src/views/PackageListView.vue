<template>
  <div class="page-header">
    <div class="page-title">
      更新包管理
      <span class="page-title-count">共 {{ total }} 个更新包</span>
    </div>
  </div>

  <FilterBar :projects="projects" @filter="applyFilter" @show-create="$emit('showCreate')" />

  <div class="main-container">
    <div class="pkg-loading" v-if="loading">
      <div class="spinner"></div>
      <p>加载中...</p>
    </div>
    <template v-else>
    <div class="pkg-grid" v-if="filteredPackages.length > 0">
      <PackageCard v-for="pkg in filteredPackages" :key="pkg.rowguid"
        :pkg="pkg" @action="handleAction" />
    </div>
    <div class="empty-state" v-else>
      <p>暂无更新包，点击"新增更新包"创建</p>
    </div>
    </template>
  </div>

  <Pagination
    v-if="total > 0"
    :page-index="pageIndex"
    :total="total"
    :page-size="PAGE_SIZE"
    @change="loadPackages"
  />

  <PackageDetailDialog v-if="detailPkg" :pkg="detailPkg" @close="detailPkg = null" />
  <ConfirmDialog v-if="confirmState.visible"
    :title="confirmState.title"
    :message="confirmState.message"
    :type="confirmState.type"
    :confirm-text="confirmState.confirmText"
    @confirm="confirmState.resolve(true)"
    @cancel="confirmState.resolve(false)"
  />
</template>

<script>
import { ref, computed, watch, onMounted, reactive } from 'vue'
import api, { STATUS, PAGE_SIZE } from '../api/index.js'
import PackageCard from '../components/PackageCard.vue'
import PackageDetailDialog from '../components/PackageDetailDialog.vue'
import ConfirmDialog from '../components/ConfirmDialog.vue'
import FilterBar from '../components/FilterBar.vue'
import Pagination from '../components/Pagination.vue'

export default {
  name: 'PackageListView',
  components: { PackageCard, PackageDetailDialog, ConfirmDialog, FilterBar, Pagination },
  props: {
    projects: Array,
    currentProjectId: String,
    totalPackages: Number
  },
  emits: ['switchView', 'selectProject', 'showSettings', 'showCreate'],
  setup(props) {
    const packages = ref([])
    const pageIndex = ref(0)
    const total = ref(0)
    const detailPkg = ref(null)
    const filterStatus = ref('')
    const filterSearch = ref('')
    const filterProject = ref('')

    const confirmState = reactive({
      visible: false, title: '', message: '', type: 'warning',
      confirmText: '确认', resolve: () => {}
    })

    function confirm(title, message, type = 'warning', confirmText = '确认') {
      return new Promise(resolve => {
        Object.assign(confirmState, { visible: true, title, message, type, confirmText, resolve })
      })
    }

    const filteredPackages = computed(() => {
      let list = packages.value
      if (filterStatus.value) {
        list = list.filter(p => p.status === filterStatus.value)
      }
      if (filterSearch.value) {
        const q = filterSearch.value.toLowerCase()
        list = list.filter(p => (p.packageName || '').toLowerCase().includes(q))
      }
      return list
    })

    const loading = ref(false)

    async function loadPackages(page) {
      if (page === undefined) page = 0
      loading.value = true
      try {
        const projectId = filterProject.value || props.currentProjectId || undefined
        const data = await api.listPackages(page, PAGE_SIZE, projectId)
        packages.value = data.rows || []
        total.value = data.total || 0
        pageIndex.value = page
      } catch (e) {
        console.error('加载列表失败', e)
      } finally {
        loading.value = false
      }
    }

    function applyFilter({ status, search, project }) {
      filterStatus.value = status
      filterSearch.value = search
      filterProject.value = project
      loadPackages(0)
    }

    watch(() => props.currentProjectId, () => loadPackages(0))
    onMounted(() => loadPackages(0))

    function handleAction({ type, pkg }) {
      if (type === 'detail') detailPkg.value = pkg
      else if (type === 'download') api.downloadPackage(pkg.rowguid)
      else if (type === 'delete') deletePackage(pkg)
      else if (type === 'retry') retryPackage(pkg)
    }

    async function deletePackage(pkg) {
      const ok = await confirm('确认删除', `确定要删除更新包「${pkg.packageName}」吗？`, 'warning', '删除')
      if (!ok) return
      try {
        await api.deletePackage(pkg.rowguid)
        loadPackages()
      } catch (e) { console.error(e) }
    }

    async function retryPackage(pkg) {
      const ok = await confirm('重新打包', `确定要对「${pkg.packageName}」重新打包吗？`, 'question', '确定')
      if (!ok) return
      try {
        const res = await api.retryPackage(pkg.rowguid)
        pollBuildStatus(res.rowguid || pkg.rowguid)
      } catch (e) {
        console.error(e)
        loadPackages()
      }
    }

    function pollBuildStatus(rowguid) {
      const interval = setInterval(async () => {
        try {
          const detail = await api.getPackageDetail(rowguid)
          if (detail.status === 'completed' || detail.status === 'failed') {
            clearInterval(interval)
            loadPackages()
          }
        } catch (e) { /* retry */ }
      }, 2000)
    }

    return {
      packages, pageIndex, total, detailPkg, confirmState, loading,
      filteredPackages, PAGE_SIZE,
      loadPackages, applyFilter, handleAction
    }
  }
}
</script>
