"use strict";
Object.defineProperty(exports, Symbol.toStringTag, { value: "Module" });
const common_vendor = require("./common/vendor.js");
const stores_app = require("./stores/app.js");
if (!Math) {
  "./pages/index/index.js";
  "./pages/child/index.js";
  "./pages/answer/index.js";
  "./pages/achievement/index.js";
  "./pages/result/index.js";
  "./pages/pdf/index.js";
  "./pages/settings/index.js";
  "./pages/paper/index.js";
  "./pages/vip/index.js";
  "./pages/children/index.js";
  "./pages/print/index.js";
  "./pages/invite/index.js";
  "./pages/privacy/index.js";
  "./pages/agreement/index.js";
  "./pages/child/index.js";
}
const _sfc_main = common_vendor.defineComponent({
  setup() {
    const appStore = stores_app.useAppStore();
    common_vendor.onLaunch(() => {
      console.log("App Launch");
      appStore.initApp();
      initUserInfo();
    });
    common_vendor.onShow(() => {
      console.log("App Show");
      appStore.setAppShow(true);
    });
    common_vendor.onHide(() => {
      console.log("App Hide");
      appStore.setAppShow(false);
    });
    function initUserInfo() {
      try {
        const userInfo = common_vendor.index.getStorageSync("userInfo");
        if (userInfo) {
          appStore.setUserInfo(userInfo);
        }
      } catch (e) {
        console.error("初始化用户信息失败", e);
      }
    }
    return {};
  }
});
const App = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__file", "/Users/zhangyuxiao/private/code/private/oral-star/frontend/src/App.vue"]]);
function createApp() {
  const app = common_vendor.createSSRApp(App);
  const pinia = common_vendor.createPinia();
  app.use(pinia);
  return {
    app,
    pinia
  };
}
createApp().app.mount("#app");
exports.createApp = createApp;
