<script setup lang="ts">
interface Props {
  price?: number
  disabled?: boolean
}

withDefaults(defineProps<Props>(), {
  price: 0,
  disabled: false
})

const emit = defineEmits<{
  (e: 'click'): void
}>()
</script>

<template>
  <div class="pay-button">
    <!-- 支付按钮组件 -->
  </div>
</template>

<style scoped lang="scss">
.pay-button {
  // 样式
}
</style>
