"use strict";
const common_vendor = require("../../common/vendor.js");
const _sfc_main$2 = /* @__PURE__ */ common_vendor.defineComponent({
  __name: "QuestionTypeSelector",
  props: {
    modelValue: null,
    grade: { default: 1 },
    isVip: { type: Boolean, default: false }
  },
  emits: ["update:modelValue", "upgrade"],
  setup(__props, { emit }) {
    const props = __props;
    const operationConfigs = [
      { type: "add", label: "加法", icon: "➕", description: "基础加法运算" },
      { type: "sub", label: "减法", icon: "➖", description: "基础减法运算" },
      { type: "mul", label: "乘法", icon: "✖️", description: "乘法运算" },
      { type: "div", label: "除法", icon: "➗", description: "除法运算" },
      { type: "mixed", label: "混合运算", icon: "🔀", description: "四则混合运算", minGrade: 4 },
      { type: "decimal", label: "小数", icon: "🔢", description: "小数运算", minGrade: 4, isPremium: true },
      { type: "fraction", label: "分数", icon: "½", description: "分数运算", minGrade: 5, isPremium: true }
    ];
    const availableOperations = common_vendor.computed(() => {
      return operationConfigs.filter((op) => {
        if (op.minGrade && props.grade < op.minGrade) {
          return false;
        }
        return true;
      });
    });
    const isSelected = (type) => {
      return props.modelValue.includes(type);
    };
    const isLocked = (op) => {
      return op.isPremium && !props.isVip;
    };
    const toggleOperation = (op) => {
      if (isLocked(op)) {
        emit("upgrade");
        return;
      }
      const newValue = [...props.modelValue];
      const index = newValue.indexOf(op.type);
      if (index === -1) {
        newValue.push(op.type);
      } else if (newValue.length > 1) {
        newValue.splice(index, 1);
      } else {
        common_vendor.index.showToast({
          title: "至少选择一种题型",
          icon: "none"
        });
        return;
      }
      emit("update:modelValue", newValue);
    };
    return (_ctx, _cache) => {
      return {
        a: common_vendor.f(common_vendor.unref(availableOperations), (op, k0, i0) => {
          return common_vendor.e({
            a: common_vendor.t(op.icon),
            b: isLocked(op)
          }, isLocked(op) ? {} : {}, {
            c: common_vendor.t(op.label),
            d: op.isPremium && !isLocked(op)
          }, op.isPremium && !isLocked(op) ? {} : {}, {
            e: op.type,
            f: isSelected(op.type) ? 1 : "",
            g: isLocked(op) ? 1 : "",
            h: common_vendor.o(($event) => toggleOperation(op), op.type)
          });
        })
      };
    };
  }
});
const QuestionTypeSelector = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main$2, [["__scopeId", "data-v-e18f1773"], ["__file", "/Users/zhangyuxiao/private/code/private/oral-star/frontend/src/components/settings/QuestionTypeSelector.vue"]]);
const _sfc_main$1 = /* @__PURE__ */ common_vendor.defineComponent({
  __name: "DifficultySelector",
  props: {
    mode: { default: "auto" },
    level: { default: "grade1" },
    grade: { default: 1 }
  },
  emits: ["update:mode", "update:level"],
  setup(__props, { emit }) {
    const props = __props;
    const difficultyConfigs = [
      { level: "grade1", label: "一年级", description: "10以内加减法", grade: 1 },
      { level: "grade2", label: "二年级", description: "100以内加减法", grade: 2 },
      { level: "grade3", label: "三年级", description: "万以内加减法、乘法表", grade: 3 },
      { level: "grade4", label: "四年级", description: "多位数乘除法", grade: 4 },
      { level: "grade5", label: "五年级", description: "小数、分数运算", grade: 5 },
      { level: "grade6", label: "六年级", description: "综合运算", grade: 6 }
    ];
    const currentGradeDifficulty = common_vendor.computed(() => {
      return difficultyConfigs.find((d) => d.grade === props.grade) || difficultyConfigs[0];
    });
    const setMode = (mode) => {
      emit("update:mode", mode);
    };
    const selectLevel = (level) => {
      emit("update:level", level);
    };
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: __props.mode === "auto"
      }, __props.mode === "auto" ? {} : {}, {
        b: common_vendor.t(common_vendor.unref(currentGradeDifficulty).label),
        c: common_vendor.t(common_vendor.unref(currentGradeDifficulty).description),
        d: __props.mode === "auto" ? 1 : "",
        e: common_vendor.o(($event) => setMode("auto")),
        f: __props.mode === "manual"
      }, __props.mode === "manual" ? {} : {}, {
        g: __props.mode === "manual" ? 1 : "",
        h: common_vendor.o(($event) => setMode("manual")),
        i: __props.mode === "manual"
      }, __props.mode === "manual" ? {
        j: common_vendor.f(difficultyConfigs, (config, k0, i0) => {
          return common_vendor.e({
            a: common_vendor.t(config.label),
            b: common_vendor.t(config.description),
            c: __props.level === config.level
          }, __props.level === config.level ? {} : {}, {
            d: config.level,
            e: __props.level === config.level ? 1 : "",
            f: common_vendor.o(($event) => selectLevel(config.level), config.level)
          });
        })
      } : {});
    };
  }
});
const DifficultySelector = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main$1, [["__scopeId", "data-v-99856146"], ["__file", "/Users/zhangyuxiao/private/code/private/oral-star/frontend/src/components/settings/DifficultySelector.vue"]]);
const _sfc_main = /* @__PURE__ */ common_vendor.defineComponent({
  __name: "DailyTargetSlider",
  props: {
    modelValue: { default: 30 },
    min: { default: 10 },
    max: { default: 100 },
    step: { default: 5 }
  },
  emits: ["update:modelValue"],
  setup(__props, { emit }) {
    const props = __props;
    const estimatedTime = common_vendor.computed(() => {
      const minutes = Math.round(props.modelValue * 0.5);
      if (minutes < 60) {
        return `约 ${minutes} 分钟`;
      }
      const hours = Math.floor(minutes / 60);
      const remainMinutes = minutes % 60;
      return `约 ${hours} 小时 ${remainMinutes} 分钟`;
    });
    const quickOptions = [
      { value: 20, label: "20题" },
      { value: 30, label: "30题" },
      { value: 50, label: "50题" },
      { value: 100, label: "100题" }
    ];
    const handleSliderChange = (e) => {
      const value = Math.round(e.detail.value / props.step) * props.step;
      emit("update:modelValue", value);
    };
    const selectQuickOption = (value) => {
      emit("update:modelValue", value);
    };
    const increase = () => {
      const newValue = Math.min(props.max, props.modelValue + props.step);
      emit("update:modelValue", newValue);
    };
    const decrease = () => {
      const newValue = Math.max(props.min, props.modelValue - props.step);
      emit("update:modelValue", newValue);
    };
    return (_ctx, _cache) => {
      return {
        a: common_vendor.t(__props.modelValue),
        b: common_vendor.o(decrease),
        c: __props.modelValue,
        d: __props.min,
        e: __props.max,
        f: __props.step,
        g: common_vendor.o(handleSliderChange),
        h: common_vendor.t(__props.min),
        i: common_vendor.t(__props.max),
        j: common_vendor.o(increase),
        k: common_vendor.f(quickOptions, (option, k0, i0) => {
          return {
            a: common_vendor.t(option.label),
            b: option.value,
            c: __props.modelValue === option.value ? 1 : "",
            d: common_vendor.o(($event) => selectQuickOption(option.value), option.value)
          };
        }),
        l: common_vendor.t(common_vendor.unref(estimatedTime))
      };
    };
  }
});
const DailyTargetSlider = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-efe528d1"], ["__file", "/Users/zhangyuxiao/private/code/private/oral-star/frontend/src/components/settings/DailyTargetSlider.vue"]]);
exports.DailyTargetSlider = DailyTargetSlider;
exports.DifficultySelector = DifficultySelector;
exports.QuestionTypeSelector = QuestionTypeSelector;
