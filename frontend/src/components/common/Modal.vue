<script setup lang="ts">
interface Props {
  visible?: boolean
  title?: string
}

withDefaults(defineProps<Props>(), {
  visible: false,
  title: ''
})

const emit = defineEmits<{
  (e: 'update:visible', value: boolean): void
  (e: 'confirm'): void
  (e: 'cancel'): void
}>()
</script>

<template>
  <div class="modal" v-if="visible">
    <!-- 弹窗组件 -->
  </div>
</template>

<style scoped lang="scss">
.modal {
  // 样式
}
</style>
