<script setup lang="ts">
interface Child {
  id: string
  name: string
  avatar?: string
  level?: number
}

interface Props {
  child: Child
}

defineProps<Props>()
</script>

<template>
  <div class="child-card">
    <!-- 孩子卡片组件 -->
  </div>
</template>

<style scoped lang="scss">
.child-card {
  // 样式
}
</style>
