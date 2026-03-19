<template>
  <div class="page-container">
    <h1>云打印页</h1>
    <p>云打印页</p>
  </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue'

onMounted(() => {
  console.log('云打印页已加载')
})
</script>

<style lang="scss" scoped>
.page-container {
  padding: 20px;
}
</style>
