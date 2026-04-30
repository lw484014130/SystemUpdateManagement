<template>
  <div class="custom-select" ref="wrapper">
    <div class="custom-select-trigger" :class="{ active: isOpen }" @click="toggle">
      <span class="custom-select-text">{{ currentLabel }}</span>
      <svg class="custom-select-arrow" :class="{ open: isOpen }" width="12" height="12" viewBox="0 0 12 12">
        <path d="M3 4.5l3 3 3-3" stroke="currentColor" stroke-width="1.5" fill="none" stroke-linecap="round"/>
      </svg>
    </div>
    <transition name="select-dropdown">
      <div class="custom-select-dropdown" v-if="isOpen">
        <div
          class="custom-select-option"
          v-for="opt in options"
          :key="opt.value"
          :class="{ selected: modelValue === opt.value }"
          @click="select(opt.value)"
        >
          {{ opt.label }}
        </div>
      </div>
    </transition>
  </div>
</template>

<script>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'

export default {
  name: 'CustomSelect',
  props: {
    options: { type: Array, default: () => [] },
    modelValue: { type: String, default: '' },
    placeholder: { type: String, default: '请选择' }
  },
  emits: ['update:modelValue', 'change'],
  setup(props, { emit }) {
    const isOpen = ref(false)
    const wrapper = ref(null)

    const currentLabel = computed(() => {
      const opt = props.options.find(o => o.value === props.modelValue)
      return opt ? opt.label : props.placeholder
    })

    function toggle() {
      isOpen.value = !isOpen.value
    }

    function select(val) {
      emit('update:modelValue', val)
      emit('change', val)
      isOpen.value = false
    }

    function onClickOutside(e) {
      if (wrapper.value && !wrapper.value.contains(e.target)) {
        isOpen.value = false
      }
    }

    onMounted(() => document.addEventListener('click', onClickOutside))
    onBeforeUnmount(() => document.removeEventListener('click', onClickOutside))

    return { isOpen, wrapper, currentLabel, toggle, select }
  }
}
</script>
