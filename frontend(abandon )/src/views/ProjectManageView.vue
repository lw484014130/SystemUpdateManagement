<template>
  <div class="page-header">
    <div class="page-header-left">
      <button class="btn btn-header-outline" @click="$emit('switchView', 'list')" style="margin-right:16px">← 返回列表</button>
    </div>
    <div class="project-selector">
      <button class="btn btn-primary" @click="addProject">+ 新增项目</button>
    </div>
  </div>

  <div class="main-container">
    <div class="pm-grid">
      <ProjectCard v-for="p in projects" :key="p.projectId"
        :project="p" :editing="editingId === p.projectId"
        :form="editingId === p.projectId ? editForm : null"
        @edit="startEdit(p)" @cancel="editingId = ''"
        @save="saveEdit" @delete="deleteProject(p.projectId)"
        @set-default="setDefault(p.projectId)"
      />
      <div class="pm-card pm-card-new" v-if="showAddForm">
        <div class="pm-card-header"><span class="pm-card-title">新增项目</span></div>
        <div class="pm-card-body">
          <div class="pm-field-row"><span class="pm-field-label">名称</span>
            <input type="text" class="pm-input" v-model="addForm.projectName" placeholder="例如：虹口新大厅"></div>
          <div class="pm-field-row"><span class="pm-field-label">根目录</span>
            <input type="text" class="pm-input" v-model="addForm.projectRoot" placeholder="Maven 工程所在目录"></div>
          <div class="pm-field-row"><span class="pm-field-label">输出目录</span>
            <input type="text" class="pm-input" v-model="addForm.outputDir" placeholder="更新包存放路径"></div>
          <div class="pm-field-row"><span class="pm-field-label">仓库类型</span>
            <div class="pm-radio-group">
              <label class="pm-radio" :class="{ active: addForm.repoType === 'git' }">
                <input type="radio" value="git" v-model="addForm.repoType"> Git</label>
              <label class="pm-radio" :class="{ active: addForm.repoType === 'svn' }">
                <input type="radio" value="svn" v-model="addForm.repoType"> SVN</label>
            </div>
          </div>
          <div class="pm-card-actions">
            <button class="btn btn-sm btn-primary" @click="saveAdd">确认新增</button>
            <button class="btn btn-sm btn-outline" @click="showAddForm = false">取消</button>
          </div>
        </div>
      </div>
    </div>
    <div class="pm-empty" v-if="projects.length === 0 && !showAddForm">
      <div class="empty-icon">📂</div><p>暂无项目，点击右上角新增</p>
    </div>
  </div>
</template>

<script>
import { ref, reactive } from 'vue'
import Swal from 'sweetalert2'
import api from '../api/index.js'
import ProjectCard from '../components/ProjectCard.vue'

export default {
  name: 'ProjectManageView',
  components: { ProjectCard },
  props: { projects: Array },
  emits: ['switchView', 'refresh'],
  setup(props, { emit }) {
    const showAddForm = ref(false)
    const editingId = ref('')
    const editForm = reactive({ projectName: '', projectRoot: '', outputDir: '', repoType: 'git' })
    const addForm = reactive({ projectName: '', projectRoot: '', outputDir: '', repoType: 'git' })

    function addProject() {
      showAddForm.value = true
      Object.assign(addForm, { projectName: '', projectRoot: '', outputDir: '', repoType: 'git' })
    }

    function startEdit(p) {
      editingId.value = p.projectId
      Object.assign(editForm, { projectName: p.projectName, projectRoot: p.projectRoot || '', outputDir: p.outputDir || '', repoType: p.repoType || 'git' })
    }

    async function saveEdit() {
      try {
        await api.saveProject({ projectId: editingId.value, ...editForm })
        editingId.value = ''
        emit('refresh')
      } catch (e) { console.error(e) }
    }

    async function saveAdd() {
      try {
        await api.saveProject({ ...addForm })
        showAddForm.value = false
        emit('refresh')
      } catch (e) { console.error(e) }
    }

    async function deleteProject(id) {
      const { isConfirmed } = await Swal.fire({
        title: '确认删除', text: '删除项目不会删除已打包的更新包',
        icon: 'warning', showCancelButton: true, confirmButtonText: '删除', cancelButtonText: '取消',
        confirmButtonColor: '#d93025'
      })
      if (!isConfirmed) return
      try {
        await api.deleteProject(id)
        emit('refresh')
      } catch (e) { console.error(e) }
    }

    async function setDefault(id) {
      try { await api.setDefaultProject(id); emit('refresh') } catch (e) { console.error(e) }
    }

    return { showAddForm, editingId, editForm, addForm, addProject, startEdit, saveEdit, saveAdd, deleteProject, setDefault }
  }
}
</script>
