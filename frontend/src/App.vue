<script lang="ts">
import { defineComponent } from 'vue'
import { onLaunch, onShow, onHide } from '@dcloudio/uni-app'
import { useAppStore } from '@/stores/app'

export default defineComponent({
  setup() {
    const appStore = useAppStore()

    onLaunch(() => {
      console.log('App Launch')
      appStore.initApp()
      initUserInfo()
    })

    onShow(() => {
      console.log('App Show')
      appStore.setAppShow(true)
    })

    onHide(() => {
      console.log('App Hide')
      appStore.setAppShow(false)
    })

    function initUserInfo() {
      try {
        const userInfo = uni.getStorageSync('userInfo')
        if (userInfo) {
          appStore.setUserInfo(userInfo)
        }
      } catch (e) {
        console.error('初始化用户信息失败', e)
      }
    }

    return {}
  }
})
</script>

<style lang="scss">
/* 全局样式 */
@import '@/uni.scss';

page {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'Roboto', 'Oxygen',
    'Ubuntu', 'Cantarell', 'Fira Sans', 'Droid Sans', 'Helvetica Neue',
    sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  background-color: $bg-color;
  color: $text-color-primary;
}

/* 重置样式 */
* {
  box-sizing: border-box;
  margin: 0;
  padding: 0;
}

/* 通用样式类 */
.container {
  width: 100%;
  min-height: 100vh;
  padding: $spacing-base;
}

.flex {
  display: flex;
}

.flex-center {
  display: flex;
  align-items: center;
  justify-content: center;
}

.flex-between {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.flex-column {
  display: flex;
  flex-direction: column;
}

.text-center {
  text-align: center;
}

.text-left {
  text-align: left;
}

.text-right {
  text-align: right;
}

/* 按钮样式 */
.btn-primary {
  background-color: $primary-color;
  color: #fff;
  border: none;
  border-radius: $border-radius-base;
  padding: $spacing-base $spacing-lg;
  font-size: $font-size-base;
  cursor: pointer;
  
  &:active {
    opacity: 0.8;
  }
}

.btn-secondary {
  background-color: $secondary-color;
  color: #fff;
  border: none;
  border-radius: $border-radius-base;
  padding: $spacing-base $spacing-lg;
  font-size: $font-size-base;
  cursor: pointer;
  
  &:active {
    opacity: 0.8;
  }
}

/* 卡片样式 */
.card {
  background-color: #fff;
  border-radius: $border-radius-base;
  padding: $spacing-base;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

/* 输入框样式 */
.input {
  border: 1px solid $border-color-base;
  border-radius: $border-radius-base;
  padding: $spacing-base;
  font-size: $font-size-base;
  width: 100%;
}

/* 加载样式 */
.loading {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: $spacing-lg;
  color: $text-color-secondary;
}

/* 空状态样式 */
.empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: $spacing-xl;
  color: $text-color-secondary;
  
  .empty-icon {
    font-size: 48px;
    margin-bottom: $spacing-base;
  }
  
  .empty-text {
    font-size: $font-size-base;
  }
}

/* 分割线样式 */
.divider {
  height: 1px;
  background-color: $border-color-base;
  margin: $spacing-base 0;
}
</style>
