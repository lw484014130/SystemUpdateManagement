<template>
  <div class="modal-overlay" @click.self="$emit('close')">
    <div class="modal-panel modal-create">
      <div class="modal-header">
        <h2>新建更新包</h2>
        <button class="modal-close" @click="$emit('close')">&times;</button>
      </div>
      <div class="modal-body">
        <div class="pack-layout">
          <div class="pack-left">
            <div class="form-group">
              <label>更新包名称 *</label>
              <input type="text" v-model="form.packageName" placeholder="例如：虹口新大厅_运营平台优化">
            </div>
            <div class="form-group form-group-flex">
              <label>更新说明 <span class="md-hint">(支持 Markdown)</span>
                <span class="md-syntax-hint">?
                  <span class="md-help-tooltip">
                    <table><tbody>
                      <tr><td>**粗体**</td><td>粗体</td></tr>
                      <tr><td>*斜体*</td><td>斜体</td></tr>
                      <tr><td>~~删除线~~</td><td>删除线</td></tr>
                      <tr><td># 标题</td><td>一级标题</td></tr>
                      <tr><td>- 列表项</td><td>无序列表</td></tr>
                      <tr><td>`代码`</td><td>行内代码</td></tr>
                    </tbody></table>
                  </span>
                </span>
              </label>
              <div class="md-shortcuts">
                <button v-for="btn in mdButtons" :key="btn.label" class="md-sc-btn" :title="btn.title" @click="insertMd(btn.before, btn.after)">{{ btn.label }}</button>
              </div>
              <textarea ref="descRef" v-model="form.description" placeholder="支持 Markdown 语法"></textarea>
            </div>
            <div class="form-group">
              <label>项目路径</label>
              <div class="dir-row">
                <input type="text" v-model="form.projectDir" placeholder="输入根目录或具体工程路径">
                <button class="btn btn-outline btn-sm" :disabled="scanning" @click="scanProjects">
                  {{ scanning ? '扫描中...' : '扫描' }}
                </button>
              </div>
              <div class="dir-hint">输入根目录扫描所有工程，或输入具体工程路径直接加载该工程</div>
            </div>
          </div>
          <div class="pack-right">
            <FileTree :tree="tree" />
          </div>
        </div>
      </div>
      <div class="modal-footer">
        <span class="modal-footer-info" v-if="tree.getTotalChecked() > 0">
          已选 {{ tree.getTotalChecked() }} 个文件
        </span>
        <button class="btn btn-outline" @click="$emit('close')">取消</button>
        <button class="btn btn-primary" :disabled="submitting || !canSubmit" @click="doCreatePackage">
          {{ submitting ? '打包中...' : '开始打包' }}
        </button>
      </div>
    </div>
  </div>
</template>

<script>
import { reactive, ref, computed } from 'vue'
import api from '../api/index.js'
import { useTreeState } from '../composables/useTreeState.js'
import FileTree from './FileTree.vue'

export default {
  name: 'PackageCreateDialog',
  components: { FileTree },
  props: {
    projects: Array,
    currentProjectId: String
  },
  emits: ['close', 'created'],
  setup(props, { emit }) {
    const tree = useTreeState()
    const scanning = ref(false)
    const submitting = ref(false)
    const descRef = ref(null)

    const form = reactive({
      packageName: '',
      description: '',
      projectDir: getDefaultDir()
    })

    const canSubmit = computed(() => {
      return form.packageName.trim() && tree.getTotalChecked() > 0
    })

    const mdButtons = [
      { label: 'B', title: '粗体', before: '**', after: '**' },
      { label: 'I', title: '斜体', before: '*', after: '*' },
      { label: 'S', title: '删除线', before: '~~', after: '~~' },
      { label: 'H1', title: '标题1', before: '# ', after: '' },
      { label: 'H2', title: '标题2', before: '## ', after: '' },
      { label: 'H3', title: '标题3', before: '### ', after: '' },
      { label: '•', title: '无序列表', before: '- ', after: '' },
      { label: '1.', title: '有序列表', before: '1. ', after: '' },
      { label: '<>', title: '行内代码', before: '`', after: '`' },
      { label: '```', title: '代码块', before: '```\n', after: '\n```' },
    ]

    function insertMd(before, after) {
      const el = descRef.value
      if (!el) return
      const start = el.selectionStart
      const end = el.selectionEnd
      const selected = form.description.substring(start, end)
      const replacement = before + (selected || '文本') + after
      form.description = form.description.substring(0, start) + replacement + form.description.substring(end)
      const newPos = start + before.length + (selected || '文本').length
      el.focus()
      requestAnimationFrame(() => el.setSelectionRange(newPos, newPos))
    }

    function getDefaultDir() {
      if (props.currentProjectId) {
        const proj = props.projects.find(p => p.projectId === props.currentProjectId)
        if (proj?.projectRoot) return proj.projectRoot
      }
      return localStorage.getItem('updatepack-lastdir') || ''
    }

    async function scanProjects() {
      const dir = form.projectDir.trim()
      if (!dir) return
      scanning.value = true
      tree.reset()
      try {
        const data = await api.scanProjects(dir)
        tree.state.projectRoot = data.projectRoot || dir
        const list = data.data || data.projects || []
        tree.state.projects = list.map(p => ({
          id: p.id,
          label: p.label || p.mavenName || p.id,
          hasChanges: p.hasChanges !== false
        }))
        tree.state.loadingFiles = {}
        for (const p of tree.state.projects) {
          tree.state.loadingFiles[p.id] = false
        }
        if (dir) localStorage.setItem('updatepack-lastdir', dir)
        await loadAllProjectFiles()
      } catch (e) {
        console.error('扫描失败', e)
      } finally {
        scanning.value = false
      }
    }

    async function loadAllProjectFiles() {
      const projectIds = tree.state.projects.map(p => p.id)
      if (projectIds.length === 0) return
      try {
        const data = await api.getProjectFiles(tree.state.projectRoot, projectIds)
        const files = Array.isArray(data) ? data : (data.data || data.files || [])
        tree.state.fileData = files.map(fd => ({
          projectId: fd.projectId || fd.id,
          groups: fd.groups || [],
          totalFiles: fd.totalFiles || (fd.groups || []).reduce((s, g) => s + g.files.length, 0)
        }))
      } catch (e) {
        console.error('加载文件列表失败', e)
      }
    }

    async function doCreatePackage() {
      if (!canSubmit.value || submitting.value) return
      submitting.value = true
      try {
        const payload = {
          packageName: form.packageName.trim(),
          description: form.description.trim(),
          projectRoot: tree.state.projectRoot || form.projectDir.trim(),
          projectId: props.currentProjectId || undefined,
          selectedFiles: tree.getSelectedFiles()
        }
        const result = await api.createPackage(payload)
        pollBuildStatus(result.rowguid)
      } catch (e) {
        console.error('创建失败', e)
        submitting.value = false
      }
    }

    function pollBuildStatus(rowguid) {
      const interval = setInterval(async () => {
        try {
          const detail = await api.getPackageDetail(rowguid)
          if (detail.status === 'completed' || detail.status === 'failed') {
            clearInterval(interval)
            submitting.value = false
            if (detail.status === 'completed') {
              emit('created')
            }
          }
        } catch (e) { /* retry */ }
      }, 2000)
    }

    return { tree, form, scanning, submitting, canSubmit, descRef, mdButtons, insertMd, scanProjects, doCreatePackage }
  }
}
</script>
