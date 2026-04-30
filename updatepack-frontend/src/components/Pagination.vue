<template>
  <div class="pagination" v-if="total > 0">
    <div class="pagination-info">共 {{ total }} 条</div>
    <div class="pagination-controls">
      <button class="page-btn" :disabled="pageIndex === 0" @click="$emit('change', pageIndex - 1)">«</button>
      <template v-for="p in pageNumbers" :key="p">
        <span v-if="p === '...'" class="page-ellipsis">...</span>
        <button v-else class="page-btn" :class="{ active: p - 1 === pageIndex }" @click="$emit('change', p - 1)">{{ p }}</button>
      </template>
      <button class="page-btn" :disabled="pageIndex >= totalPages - 1" @click="$emit('change', pageIndex + 1)">»</button>
      <span class="page-jump">
        跳至 <input type="number" class="page-jump-input" v-model.number="jumpPage" min="1" :max="totalPages" @keyup.enter="doJump" /> 页
      </span>
    </div>
  </div>
</template>

<script>
import { ref, computed } from 'vue'

export default {
  name: 'Pagination',
  props: {
    pageIndex: Number,
    total: Number,
    pageSize: { type: Number, default: 10 }
  },
  emits: ['change'],
  setup(props, { emit }) {
    const jumpPage = ref(1)

    const totalPages = computed(() => Math.ceil(props.total / props.pageSize))

    const pageNumbers = computed(() => {
      const pages = totalPages.value
      const current = props.pageIndex + 1
      if (pages <= 7) return Array.from({ length: pages }, (_, i) => i + 1)
      const result = [1]
      if (current > 4) result.push('...')
      const start = Math.max(2, current - 2)
      const end = Math.min(pages - 1, current + 2)
      for (let i = start; i <= end; i++) result.push(i)
      if (current < pages - 3) result.push('...')
      result.push(pages)
      return result
    })

    function doJump() {
      if (jumpPage.value >= 1 && jumpPage.value <= totalPages.value) {
        emit('change', jumpPage.value - 1)
      }
    }

    return { jumpPage, totalPages, pageNumbers, doJump }
  }
}
</script>
