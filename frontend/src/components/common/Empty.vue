<script setup lang="ts">
interface Props {
  text?: string
  icon?: string
}

withDefaults(defineProps<Props>(), {
  text: '暂无数据',
  icon: ''
})
</script>

<template>
  <div class="empty">
    <!-- 空状态组件 -->
  </div>
</template>

<style scoped lang="scss">
.empty {
  // 样式
}
</style>
