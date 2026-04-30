<template>
  <div></div>
</template>

<script>
import { onMounted } from 'vue'
import Swal from 'sweetalert2'
import api from '../api/index.js'

export default {
  name: 'SettingsDialog',
  emits: ['close'],
  setup(props, { emit }) {
    onMounted(async () => {
      try {
        const config = await api.getConfig()
        const { value } = await Swal.fire({
          title: '全局设置',
          html: `<div class="settings-form"><div class="form-group"><label>Maven 路径</label>
            <input type="text" id="cfg-maven" value="${config.maven_path || config.mavenPath || ''}" placeholder="例如：mvn 或 /usr/local/apache-maven-3.9.9/bin/mvn">
            <div class="dir-hint">Maven 可执行文件路径（全局配置，所有项目共享）</div></div></div>`,
          showCancelButton: true, confirmButtonText: '保存', cancelButtonText: '取消',
          confirmButtonColor: '#1a73e8', width: 560,
          preConfirm: () => {
            const mavenPath = document.getElementById('cfg-maven').value.trim()
            if (!mavenPath) return false
            return { maven_path: mavenPath }
          }
        })
        if (value) {
          await api.saveConfig(value)
        }
      } catch (e) { /* cancelled or error */ }
      emit('close')
    })
  }
}
</script>
