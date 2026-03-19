<script setup lang="ts">
interface Props {
  visible?: boolean
  childName?: string
  qrCode?: string
}

withDefaults(defineProps<Props>(), {
  visible: false,
  childName: '',
  qrCode: ''
})

const emit = defineEmits<{
  (e: 'update:visible', value: boolean): void
}>()
</script>

<template>
  <div class="share-poster" v-if="visible">
    <!-- 分享海报组件 -->
  </div>
</template>

<style scoped lang="scss">
.share-poster {
  // 样式
}
</style>
