<template>
  <div class="modal-overlay" @click.self="$emit('close')">
    <div class="modal-panel modal-settings">
      <div class="modal-header">
        <h2>全局设置</h2>
        <button class="modal-close" @click="$emit('close')">&times;</button>
      </div>
      <div class="modal-body">
        <div class="form-group">
          <label>Maven 路径</label>
          <input type="text" v-model="mavenPath" placeholder="例如：mvn 或 /usr/local/apache-maven-3.9.9/bin/mvn" />
          <div class="dir-hint">Maven 可执行文件路径（全局配置，所有项目共享）</div>
        </div>
      </div>
      <div class="modal-footer">
        <button class="btn" @click="$emit('close')">取消</button>
        <button class="btn btn-primary" @click="save">保存</button>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import api from '../api/index.js'

export default {
  name: 'SettingsDialog',
  emits: ['close'],
  setup(props, { emit }) {
    const mavenPath = ref('')

    onMounted(async () => {
      try {
        const config = await api.getConfig()
        mavenPath.value = config.maven_path || config.mavenPath || ''
      } catch (e) { /* ignore */ }
    })

    async function save() {
      const val = mavenPath.value.trim()
      if (!val) return
      try {
        await api.saveConfig({ maven_path: val })
        emit('close')
      } catch (e) { console.error(e) }
    }

    return { mavenPath, save }
  }
}
</script>
