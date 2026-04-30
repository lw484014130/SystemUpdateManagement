<template>
  <div class="pkg-card" :class="'pkg-card-' + pkg.status">
    <div class="pkg-card-top">
      <img
        class="pkg-card-icon"
        :src="pkg.status === 'failed' ? failIcon : successIcon"
        alt=""
      />
      <div class="pkg-card-info">
        <div class="pkg-card-name">{{ pkg.packageName }}</div>
        <div class="pkg-card-field">
          <span class="pkg-card-label">所属项目</span>
          <span class="pkg-card-value" :title="pkg.projectName || '-'">{{ pkg.projectName || '-' }}</span>
        </div>
        <div class="pkg-card-field">
          <span class="pkg-card-label">关联应用</span>
          <span class="pkg-card-value" :title="projectNames.length > 0 ? projectNames.join('、') : '-'">{{ projectNames.length > 0 ? projectNames.join('、') : '-' }}</span>
        </div>
        <div class="pkg-card-field">
          <span class="pkg-card-label">打包状态</span>
          <span class="status-badge" :class="'status-' + pkg.status">{{ statusLabel }}</span>
        </div>
      </div>
    </div>
    <div class="pkg-card-meta">
      <span>{{ pkg.createTime || '-' }}</span>
      <span>{{ formatSize(pkg.fileSize) }}</span>
    </div>
    <div class="pkg-card-actions">
      <button class="action-btn" @click="$emit('action', { type: 'detail', pkg })">📄 详情</button>
      <button class="action-btn" v-if="pkg.status === 'completed'" @click="$emit('action', { type: 'download', pkg })">⬇ 下载</button>
      <button class="action-btn" v-if="pkg.status === 'completed'" @click="$emit('action', { type: 'push', pkg })">📡 推送</button>
      <button class="action-btn" v-if="pkg.status === 'failed'" @click="$emit('action', { type: 'retry', pkg })">↻ 重打包</button>
      <button class="action-btn action-delete" v-if="pkg.status !== 'packing'" @click="$emit('action', { type: 'delete', pkg })">✕ 删除</button>
    </div>
  </div>
</template>

<script>
import { computed } from 'vue'
import { formatSize, statusText, simplifyProjects } from '../utils/format.js'
import successIcon from '../img/icon_pk_success.png'
import failIcon from '../img/icon_pk_fail.png'

export default {
  name: 'PackageCard',
  props: { pkg: Object },
  emits: ['action'],
  setup(props) {
    const statusLabel = computed(() => statusText(props.pkg.status))
    const projectNames = computed(() => simplifyProjects(props.pkg.projects))

    return { statusLabel, projectNames, successIcon, failIcon, formatSize }
  }
}
</script>
