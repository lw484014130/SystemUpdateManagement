<template>
  <div class="page-header">
    <div class="page-header-left">
      <h1>系统更新包管理</h1>
      <p>扫描 Maven 工程，一键生成增量更新包</p>
    </div>
    <div class="project-selector">
      <button class="btn btn-header-outline" @click="$emit('showSettings')">&#9881; 设置</button>
      <button class="btn btn-primary" @click="$emit('showCreate')">+ 新建更新包</button>
    </div>
  </div>

  <div class="tab-bar">
    <div class="tab-item" v-for="p in projects" :key="p.projectId"
         :class="{ active: currentProjectId === p.projectId }"
         @click="$emit('selectProject', p.projectId)">
      {{ p.projectName }}
      <span class="tab-default-dot" v-if="p.isDefault === 1"></span>
    </div>
    <div class="tab-item tab-manage" @click="$emit('switchView', 'projects')">&#9881; 管理</div>
  </div>

  <div class="main-container">
    <div class="pkg-grid" v-if="packages.length > 0">
      <PackageCard v-for="pkg in packages" :key="pkg.rowguid"
        :pkg="pkg" @action="handleAction" />
    </div>
    <div class="empty-state" v-else>
      <div class="empty-icon">📦</div>
      <p>暂无更新包，点击上方按钮创建</p>
    </div>

    <div class="pagination" v-if="total > 0">
      <div class="pagination-stats">
        <span>共 {{ total }} 个更新包</span>
        <span class="pagination-stat-sep">|</span>
        <span>已完成 {{ completedCount }}</span>
        <span class="pagination-stat-sep">|</span>
        <span>总大小 {{ totalFileSize }}</span>
      </div>
      <div class="pagination-pages">
        <button class="page-btn" :disabled="pageIndex === 0" @click="loadPackages(pageIndex - 1)">&laquo;</button>
        <template v-for="p in pageNumbers" :key="p">
          <span v-if="p === '...'" class="page-ellipsis">...</span>
          <button v-else class="page-btn" :class="{ active: p - 1 === pageIndex }" @click="loadPackages(p - 1)">{{ p }}</button>
        </template>
        <button class="page-btn" :disabled="pageIndex >= totalPages - 1" @click="loadPackages(pageIndex + 1)">&raquo;</button>
      </div>
    </div>
  </div>

  <PackageDetailDialog v-if="detailPkg" :pkg="detailPkg" @close="detailPkg = null" />
</template>

<script>
import { ref, computed, watch, onMounted } from 'vue'
import api, { STATUS, PAGE_SIZE } from '../api/index.js'
import PackageCard from '../components/PackageCard.vue'
import PackageDetailDialog from '../components/PackageDetailDialog.vue'

export default {
  name: 'PackageListView',
  components: { PackageCard, PackageDetailDialog },
  props: {
    projects: Array,
    currentProjectId: String
  },
  emits: ['switchView', 'selectProject', 'showSettings', 'showCreate'],
  setup(props) {
    const packages = ref([])
    const pageIndex = ref(0)
    const total = ref(0)
    const detailPkg = ref(null)

    const completedCount = computed(() => packages.value.filter(p => p.status === STATUS.COMPLETED).length)
    const totalFileSize = computed(() => formatSize(packages.value.reduce((s, p) => s + (p.fileSize || 0), 0)))
    const totalPages = computed(() => Math.ceil(total.value / PAGE_SIZE))
    const pageNumbers = computed(() => {
      const pages = totalPages.value
      const current = pageIndex.value + 1
      if (pages <= 7) {
        return Array.from({ length: pages }, (_, i) => i + 1)
      }
      const result = []
      result.push(1)
      if (current > 4) result.push('...')
      const start = Math.max(2, current - 2)
      const end = Math.min(pages - 1, current + 2)
      for (let i = start; i <= end; i++) result.push(i)
      if (current < pages - 3) result.push('...')
      result.push(pages)
      return result
    })

    function formatSize(bytes) {
      if (!bytes) return '-'
      if (bytes < 1024) return bytes + ' B'
      if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB'
      return (bytes / 1024 / 1024).toFixed(1) + ' MB'
    }

    async function loadPackages(page) {
      if (page === undefined) page = 0
      try {
        const data = await api.listPackages(page, PAGE_SIZE, props.currentProjectId || undefined)
        packages.value = data.rows || []
        total.value = data.total || 0
        pageIndex.value = page
      } catch (e) {
        console.error('加载列表失败', e)
      }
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
      const Swal = (await import('sweetalert2')).default
      const { isConfirmed } = await Swal.fire({
        title: '确认删除', text: `确定要删除更新包「${pkg.packageName}」吗？`,
        icon: 'warning', showCancelButton: true, confirmButtonText: '删除', cancelButtonText: '取消',
        confirmButtonColor: '#d93025'
      })
      if (!isConfirmed) return
      try {
        await api.deletePackage(pkg.rowguid)
        loadPackages()
      } catch (e) { console.error(e) }
    }

    async function retryPackage(pkg) {
      const Swal = (await import('sweetalert2')).default
      const { isConfirmed } = await Swal.fire({
        title: '重新打包', text: `确定要对「${pkg.packageName}」重新打包吗？`,
        icon: 'question', showCancelButton: true, confirmButtonText: '确定', cancelButtonText: '取消',
        confirmButtonColor: '#1a73e8'
      })
      if (!isConfirmed) return

      Swal.fire({
        title: '正在重新打包...', html: '<div class="pack-progress"><div class="spinner"></div><p class="pack-progress-text">正在编译并打包变更文件，请稍候...</p></div>',
        allowOutsideClick: false, showConfirmButton: false
      })

      try {
        const res = await api.retryPackage(pkg.rowguid)
        pollBuildStatus(res.rowguid || pkg.rowguid, Swal)
      } catch (e) {
        Swal.close()
        console.error(e)
        loadPackages()
      }
    }

    function pollBuildStatus(rowguid, Swal) {
      const interval = setInterval(async () => {
        try {
          const detail = await api.getPackageDetail(rowguid)
          if (detail.status === 'completed') {
            clearInterval(interval)
            Swal.close()
            loadPackages()
          } else if (detail.status === 'failed') {
            clearInterval(interval)
            Swal.close()
            loadPackages()
          }
        } catch (e) { /* retry */ }
      }, 2000)
    }

    return { packages, pageIndex, total, totalPages, pageNumbers, completedCount, totalFileSize, detailPkg, loadPackages, handleAction }
  }
}
</script>
