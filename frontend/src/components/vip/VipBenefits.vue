<script setup lang="ts">
interface Benefit {
  id: string
  title: string
  description: string
  icon: string
}

interface Props {
  benefits: Benefit[]
}

defineProps<Props>()
</script>

<template>
  <div class="vip-benefits">
    <!-- 会员权益组件 -->
  </div>
</template>

<style scoped lang="scss">
.vip-benefits {
  // 样式
}
</style>
