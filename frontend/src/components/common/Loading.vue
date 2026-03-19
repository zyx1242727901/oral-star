<script setup lang="ts">
interface Props {
  text?: string
}

withDefaults(defineProps<Props>(), {
  text: '加载中...'
})
</script>

<template>
  <div class="loading">
    <!-- 加载组件 -->
  </div>
</template>

<style scoped lang="scss">
.loading {
  // 样式
}
</style>
