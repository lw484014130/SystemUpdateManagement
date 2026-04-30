<template>
  <div class="modal-overlay" @click.self="$emit('cancel')">
    <div class="modal-panel modal-confirm">
      <div class="confirm-dialog">
        <div class="confirm-icon">{{ type === 'warning' ? '⚠️' : '❓' }}</div>
        <div class="confirm-title">{{ title }}</div>
        <div class="confirm-message">{{ message }}</div>
        <div class="confirm-actions">
          <button class="btn" @click="$emit('cancel')">取消</button>
          <button class="btn" :class="type === 'warning' ? 'btn-danger' : 'btn-primary'" @click="$emit('confirm')">{{ confirmText }}</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'ConfirmDialog',
  props: {
    title: String,
    message: String,
    type: { type: String, default: 'warning' },
    confirmText: { type: String, default: '确认' }
  },
  emits: ['confirm', 'cancel']
}
</script>
