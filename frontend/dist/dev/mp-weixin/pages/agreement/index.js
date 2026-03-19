"use strict";
const common_vendor = require("../../common/vendor.js");
const _sfc_main = /* @__PURE__ */ common_vendor.defineComponent({
  __name: "index",
  setup(__props) {
    common_vendor.onMounted(() => {
      console.log("用户协议页已加载");
    });
    return (_ctx, _cache) => {
      return {};
    };
  }
});
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-a362bb52"], ["__file", "/Users/zhangyuxiao/private/code/private/oral-star/frontend/src/pages/agreement/index.vue"]]);
wx.createPage(MiniProgramPage);
