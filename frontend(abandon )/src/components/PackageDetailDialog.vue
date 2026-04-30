<template>
  <div class="modal-overlay" @click.self="$emit('close')">
    <div class="modal-panel modal-detail">
      <div class="modal-header">
        <h2>{{ pkg.packageName }}</h2>
        <button class="modal-close" @click="$emit('close')">&times;</button>
      </div>
      <div class="modal-body">
        <div class="detail-layout">
          <div class="detail-left">
            <div class="detail-section">
              <div class="detail-section-title">更新说明</div>
              <div class="detail-desc" v-if="pkg.description" v-html="renderedDesc"></div>
              <div class="detail-desc detail-empty" v-else>暂无说明</div>
            </div>
            <div class="detail-section">
              <div class="detail-section-title">包含工程</div>
              <div class="detail-tags">
                <span class="tag" v-for="p in projectNames" :key="p">{{ p }}</span>
                <span class="detail-empty" v-if="projectNames.length === 0">-</span>
              </div>
            </div>
            <div class="detail-section">
              <div class="detail-section-title">基本信息</div>
              <div class="detail-info-grid">
                <div class="detail-info-card">
                  <div class="detail-info-label">状态</div>
                  <div class="detail-info-value">
                    <span class="status-badge" :class="'status-' + pkg.status">{{ statusText }}</span>
                  </div>
                </div>
                <div class="detail-info-card">
                  <div class="detail-info-label">文件大小</div>
                  <div class="detail-info-value">{{ formatSize(pkg.fileSize) }}</div>
                </div>
                <div class="detail-info-card">
                  <div class="detail-info-label">打包时间</div>
                  <div class="detail-info-value">{{ pkg.createTime || '-' }}</div>
                </div>
                <div class="detail-info-card">
                  <div class="detail-info-label">操作人</div>
                  <div class="detail-info-value">{{ pkg.operateUserName || '-' }}</div>
                </div>
              </div>
            </div>
          </div>
          <div class="detail-right">
            <div v-if="loadingStructure" class="tree-empty">
              <div class="spinner"></div><p style="margin-top:12px">加载文件结构...</p>
            </div>
            <div v-else-if="structureProjects.length === 0" class="detail-structure-empty">
              {{ pkg.status === 'completed' ? '空包' : '暂无文件结构' }}
            </div>
            <template v-else>
              <div class="tree-summary">
                <span>共 <strong>{{ totalFiles }}</strong> 个文件</span>
                <span>{{ structureProjects.length }} 个工程</span>
              </div>
              <div class="file-tree">
                <DetailProjectNode v-for="(proj, idx) in structureProjects" :key="idx"
                  :project="proj" />
              </div>
            </template>
          </div>
        </div>
      </div>
      <div class="modal-footer">
        <button class="btn btn-outline" @click="$emit('close')">关闭</button>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted, h } from 'vue'
import { marked } from 'marked'
import api from '../api/index.js'
import { escapeHtml, buildDirTree } from '../utils/treeRender.js'

const DetailProjectNode = {
  name: 'DetailProjectNode',
  props: { project: Object },
  setup(props) {
    return () => {
      const p = props.project
      const children = []
      if (p.groups) {
        for (const g of p.groups) children.push(h(DetailGroupNode, { group: g, key: g.type }))
      }
      return h('div', { class: 'tree-node' }, [
        h('div', { class: 'tree-node-header', style: { cursor: 'default' } }, [
          h('span', { class: 'tree-toggle expanded' }, '▶'),
          h('span', { class: 'tree-icon' }, '📁'),
          h('span', { class: 'tree-label' }, p.mavenName || ''),
          p.totalFiles ? h('span', { class: 'tree-count' }, p.totalFiles) : null
        ]),
        h('div', { class: 'tree-children' }, children)
      ])
    }
  }
}

const ICONS = { java: '☕', resources: '📄', webapp: '🌐' }

const DetailGroupNode = {
  name: 'DetailGroupNode',
  props: { group: Object },
  setup(props) {
    return () => {
      const g = props.group
      return h('div', { class: 'tree-node' }, [
        h('div', { class: 'tree-node-header', style: { cursor: 'default' } }, [
          h('span', { class: 'tree-toggle expanded' }, '▶'),
          h('span', { class: 'tree-icon ' + g.type }, ICONS[g.type] || '📄'),
          h('span', { class: 'tree-label' }, g.label),
          h('span', { class: 'tree-count' }, g.files.length)
        ]),
        h('div', { class: 'tree-children' }, [
          h(DetailDirNode, { node: buildDirTree(g.files, g.type) })
        ])
      ])
    }
  }
}

const DetailDirNode = {
  name: 'DetailDirNode',
  props: { node: Object },
  setup(props) {
    return () => {
      const node = props.node
      const children = []
      for (const name of Object.keys(node.children).sort()) {
        children.push(h(DetailDirNode, { node: node.children[name], key: name }))
      }
      for (const f of node.files) {
        let fileName = f.name || f.path || ''
        const idx = fileName.lastIndexOf('/')
        if (idx >= 0) fileName = fileName.substring(idx + 1)
        children.push(
          h('div', { class: 'tree-node', key: f.path }, [
            h('div', { class: 'tree-node-header', style: { cursor: 'default' } }, [
              h('span', { class: 'tree-toggle placeholder' }, '▶'),
              h('span', { class: 'tree-icon file' }, '–'),
              h('span', { class: 'tree-label', title: f.path || f.name || '' }, fileName)
            ])
          ])
        )
      }
      if (children.length === 0 && !node.name) return null
      if (!node.name) return h('div', children)
      return h('div', { class: 'tree-node' }, [
        h('div', { class: 'tree-node-header', style: { cursor: 'default' } }, [
          h('span', { class: 'tree-toggle expanded' }, '▶'),
          h('span', { class: 'tree-icon' }, '📁'),
          h('span', { class: 'tree-label' }, node.name)
        ]),
        h('div', { class: 'tree-children' }, children)
      ])
    }
  }
}

export default {
  name: 'PackageDetailDialog',
  components: { DetailProjectNode },
  props: { pkg: Object },
  emits: ['close'],
  setup(props) {
    const loadingStructure = ref(false)
    const structureProjects = ref([])

    const renderedDesc = computed(() => {
      return props.pkg.description ? marked.parse(props.pkg.description) : ''
    })

    const projectNames = computed(() => {
      try {
        const parsed = JSON.parse(props.pkg.projects)
        const list = Array.isArray(parsed) && parsed.length > 0 && Array.isArray(parsed[0]) ? parsed[0] : parsed
        return list.map(p => String(p).split('/').pop())
      } catch (e) {
        return []
      }
    })

    const statusText = computed(() => {
      return { completed: '已完成', packing: '打包中', failed: '打包失败', pushed: '已推送' }[props.pkg.status] || props.pkg.status
    })

    const totalFiles = computed(() => {
      return structureProjects.value.reduce((sum, p) => sum + (p.totalFiles || 0), 0)
    })

    onMounted(async () => {
      if (props.pkg.status !== 'completed') return
      loadingStructure.value = true
      try {
        const data = await api.getPackageStructure(props.pkg.rowguid)
        structureProjects.value = Array.isArray(data) ? data : []
      } catch (e) {
        console.error('加载文件结构失败', e)
      } finally {
        loadingStructure.value = false
      }
    })

    function formatSize(bytes) {
      if (!bytes) return '-'
      if (bytes < 1024) return bytes + ' B'
      if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB'
      return (bytes / 1024 / 1024).toFixed(1) + ' MB'
    }

    return { loadingStructure, structureProjects, renderedDesc, projectNames, statusText, totalFiles, formatSize }
  }
}
</script>
