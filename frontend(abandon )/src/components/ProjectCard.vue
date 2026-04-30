<template>
  <div class="pm-card" :class="{ 'pm-card-default': project.isDefault === 1, 'pm-card-editing': editing }">
    <div class="pm-card-header">
      <span class="pm-card-title">{{ project.projectName }}</span>
      <span class="pm-card-badge pm-badge-default" v-if="project.isDefault === 1">默认</span>
    </div>

    <!-- 展示模式 -->
    <div class="pm-card-body" v-if="!editing">
      <div class="pm-field-row"><span class="pm-field-label">根目录</span><span class="pm-field-value" :title="project.projectRoot">{{ project.projectRoot || '-' }}</span></div>
      <div class="pm-field-row"><span class="pm-field-label">输出目录</span><span class="pm-field-value" :title="project.outputDir">{{ project.outputDir || '-' }}</span></div>
      <div class="pm-field-row"><span class="pm-field-label">仓库类型</span><span class="pm-field-value">{{ project.repoType === 'svn' ? 'SVN' : 'Git' }}</span></div>
      <div class="pm-card-actions">
        <button class="btn btn-sm btn-outline" @click="$emit('edit')">编辑</button>
        <button class="btn btn-sm btn-outline" v-if="project.isDefault !== 1" @click="$emit('setDefault')">设为默认</button>
        <button class="btn btn-sm btn-danger" v-if="project.isDefault !== 1" @click="$emit('delete')">删除</button>
      </div>
    </div>

    <!-- 编辑模式 -->
    <div class="pm-card-body" v-if="editing && form">
      <div class="pm-field-row"><span class="pm-field-label">名称</span><input type="text" class="pm-input" v-model="form.projectName"></div>
      <div class="pm-field-row"><span class="pm-field-label">根目录</span><input type="text" class="pm-input" v-model="form.projectRoot" placeholder="Maven 工程所在目录"></div>
      <div class="pm-field-row"><span class="pm-field-label">输出目录</span><input type="text" class="pm-input" v-model="form.outputDir" placeholder="更新包存放路径"></div>
      <div class="pm-field-row">
        <span class="pm-field-label">仓库类型</span>
        <div class="pm-radio-group">
          <label class="pm-radio" :class="{ active: form.repoType === 'git' }"><input type="radio" value="git" v-model="form.repoType"> Git</label>
          <label class="pm-radio" :class="{ active: form.repoType === 'svn' }"><input type="radio" value="svn" v-model="form.repoType"> SVN</label>
        </div>
      </div>
      <div class="pm-card-actions">
        <button class="btn btn-sm btn-primary" @click="$emit('save')">保存</button>
        <button class="btn btn-sm btn-outline" @click="$emit('cancel')">取消</button>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'ProjectCard',
  props: {
    project: Object,
    editing: Boolean,
    form: Object
  },
  emits: ['edit', 'cancel', 'save', 'delete', 'setDefault']
}
</script>
