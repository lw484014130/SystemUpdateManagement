<template>
  <div class="pkg-card" :class="'pkg-card-' + pkg.status">
    <div class="pkg-card-top">
      <span class="pkg-card-name">{{ pkg.packageName }}</span>
      <span class="status-badge" :class="'status-' + pkg.status">
        <span class="status-icon spinner-icon" v-if="pkg.status === 'packing'">⟳</span>
        {{ statusText(pkg.status) }}
      </span>
    </div>
    <div class="pkg-card-tags">
      <span class="tag" v-for="p in simplifyProjects(pkg.projects)" :key="p">{{ p }}</span>
    </div>
    <div class="pkg-card-meta">
      <span>{{ pkg.createTime }}</span>
      <span>{{ formatSize(pkg.fileSize) }}</span>
    </div>
    <div class="pkg-card-actions">
      <button class="btn btn-sm btn-info" @click="$emit('action', { type: 'detail', pkg })">详情</button>
      <button class="btn btn-sm btn-outline" v-if="pkg.status === 'completed'" @click="$emit('action', { type: 'download', pkg })">下载</button>
      <button class="btn btn-sm btn-push" v-if="pkg.status === 'completed'" @click="pushPkg">推送</button>
      <button class="btn btn-sm btn-retry" v-if="pkg.status === 'failed'" @click="$emit('action', { type: 'retry', pkg })">重新打包</button>
      <button class="btn btn-sm btn-danger" v-if="pkg.status !== 'packing'" @click="$emit('action', { type: 'delete', pkg })">删除</button>
    </div>
  </div>
</template>

<script>
export default {
  name: 'PackageCard',
  props: { pkg: Object },
  emits: ['action'],
  setup() {
    function statusText(status) {
      const map = { completed: '已完成', packing: '打包中', failed: '打包失败', pushed: '已推送', update_success: '更新成功', update_failed: '更新失败' }
      return map[status] || status
    }
    function formatSize(bytes) {
      if (!bytes) return '-'
      if (bytes < 1024) return bytes + ' B'
      if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB'
      return (bytes / 1024 / 1024).toFixed(1) + ' MB'
    }
    function simplifyProjects(projectsJson) {
      if (!projectsJson) return []
      try {
        const arr = JSON.parse(projectsJson)
        const flat = []
        for (const item of arr) {
          if (Array.isArray(item)) flat.push(...item)
          else flat.push(item)
        }
        return flat.map(p => { const parts = String(p).split('/'); return parts[parts.length - 1] })
      } catch (e) { return [] }
    }
    function pushPkg() { /* TODO */ }
    return { statusText, formatSize, simplifyProjects, pushPkg }
  }
}
</script>
