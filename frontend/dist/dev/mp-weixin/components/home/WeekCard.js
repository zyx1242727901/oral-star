"use strict";
const common_vendor = require("../../common/vendor.js");
const __default__ = {
  name: "WeekCard"
};
const _sfc_main = /* @__PURE__ */ common_vendor.defineComponent({
  ...__default__,
  props: {
    stats: null
  },
  emits: ["viewReport"],
  setup(__props, { emit }) {
    const formatAccuracy = (accuracy) => {
      if (accuracy === 0)
        return "0%";
      return `${Math.round(accuracy)}%`;
    };
    const handleViewReport = () => {
      emit("viewReport");
    };
    return (_ctx, _cache) => {
      var _a, _b, _c;
      return {
        a: common_vendor.o(handleViewReport),
        b: common_vendor.t(((_a = __props.stats) == null ? void 0 : _a.totalQuestions) || 0),
        c: common_vendor.t(formatAccuracy(((_b = __props.stats) == null ? void 0 : _b.avgAccuracy) || 0)),
        d: common_vendor.t(((_c = __props.stats) == null ? void 0 : _c.practiceDays) || 0)
      };
    };
  }
});
const Component = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-d4005a7e"], ["__file", "/Users/zhangyuxiao/private/code/private/oral-star/frontend/src/components/home/WeekCard.vue"]]);
wx.createComponent(Component);
