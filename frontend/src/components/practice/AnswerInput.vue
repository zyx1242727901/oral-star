<script setup lang="ts">
interface Props {
  modelValue: string
  disabled?: boolean
}

defineProps<Props>()

const emit = defineEmits<{
  (e: 'update:modelValue', value: string): void
  (e: 'submit'): void
}>()
</script>

<template>
  <div class="answer-input">
    <!-- 答案输入组件 -->
  </div>
</template>

<style scoped lang="scss">
.answer-input {
  // 样式
}
</style>
