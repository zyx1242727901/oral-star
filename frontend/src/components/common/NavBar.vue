<script setup lang="ts">
interface Props {
  title?: string
  showBack?: boolean
}

withDefaults(defineProps<Props>(), {
  title: '',
  showBack: false
})
</script>

<template>
  <div class="nav-bar">
    <!-- 导航栏组件 -->
  </div>
</template>

<style scoped lang="scss">
.nav-bar {
  // 样式
}
</style>
