"use strict";
const common_vendor = require("../../common/vendor.js");
const __default__ = {
  name: "TodayCard"
};
const _sfc_main = /* @__PURE__ */ common_vendor.defineComponent({
  ...__default__,
  props: {
    stats: null,
    onEnterChildMode: { type: Function }
  },
  emits: ["enterChildMode"],
  setup(__props, { emit }) {
    const props = __props;
    const progressPercent = common_vendor.computed(() => {
      if (!props.stats || props.stats.target === 0)
        return 0;
      return Math.min(100, Math.round(props.stats.completed / props.stats.target * 100));
    });
    const formatAccuracy = (accuracy) => {
      if (accuracy === 0)
        return "0%";
      return `${Math.round(accuracy)}%`;
    };
    const handleEnterChildMode = () => {
      emit("enterChildMode");
    };
    return (_ctx, _cache) => {
      var _a, _b, _c, _d;
      return {
        a: common_vendor.t(((_a = __props.stats) == null ? void 0 : _a.completed) || 0),
        b: common_vendor.t(((_b = __props.stats) == null ? void 0 : _b.target) || 0),
        c: `${common_vendor.unref(progressPercent)}%`,
        d: common_vendor.t(formatAccuracy(((_c = __props.stats) == null ? void 0 : _c.accuracy) || 0)),
        e: common_vendor.t(((_d = __props.stats) == null ? void 0 : _d.streakDays) || 0),
        f: common_vendor.o(handleEnterChildMode)
      };
    };
  }
});
const Component = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-60a3de18"], ["__file", "/Users/zhangyuxiao/private/code/private/oral-star/frontend/src/components/home/TodayCard.vue"]]);
wx.createComponent(Component);
