"use strict";
const common_vendor = require("../../common/vendor.js");
const _sfc_main$1 = /* @__PURE__ */ common_vendor.defineComponent({
  __name: "PdfSettings",
  props: {
    isVip: { type: Boolean, default: false },
    remainingCount: { default: 3 },
    currentDifficulty: { default: "grade1" }
  },
  emits: ["change", "generate"],
  setup(__props, { emit }) {
    const props = __props;
    const questionCountOptions = [
      { value: 20, label: "20题" },
      { value: 50, label: "50题" },
      { value: 100, label: "100题" }
    ];
    const operationOptions = [
      { value: "add", label: "加法", icon: "➕" },
      { value: "sub", label: "减法", icon: "➖" },
      { value: "mul", label: "乘法", icon: "✖️" },
      { value: "div", label: "除法", icon: "➗" }
    ];
    const difficultyOptions = [
      { value: "grade1", label: "一年级" },
      { value: "grade2", label: "二年级" },
      { value: "grade3", label: "三年级" },
      { value: "grade4", label: "四年级" },
      { value: "grade5", label: "五年级" },
      { value: "grade6", label: "六年级" }
    ];
    const questionCount = common_vendor.ref(20);
    const selectedOperations = common_vendor.ref(["add"]);
    const difficultyMode = common_vendor.ref("follow");
    const manualDifficulty = common_vendor.ref(props.currentDifficulty);
    const includeAnswer = common_vendor.ref(true);
    const paperOrientation = common_vendor.ref("portrait");
    const currentSettings = common_vendor.computed(() => ({
      questionCount: questionCount.value,
      operations: selectedOperations.value,
      difficultyMode: difficultyMode.value,
      difficulty: difficultyMode.value === "manual" ? manualDifficulty.value : props.currentDifficulty,
      includeAnswer: includeAnswer.value,
      paperOrientation: paperOrientation.value
    }));
    common_vendor.watch(currentSettings, (newSettings) => {
      emit("change", newSettings);
    }, { deep: true, immediate: true });
    const toggleOperation = (op) => {
      const index = selectedOperations.value.indexOf(op);
      if (index === -1) {
        selectedOperations.value.push(op);
      } else if (selectedOperations.value.length > 1) {
        selectedOperations.value.splice(index, 1);
      }
    };
    const isOperationSelected = (op) => {
      return selectedOperations.value.includes(op);
    };
    const handleGenerate = () => {
      emit("generate");
    };
    const canGenerate = common_vendor.computed(() => {
      return props.isVip || props.remainingCount > 0;
    });
    return (_ctx, _cache) => {
      var _a;
      return common_vendor.e({
        a: common_vendor.f(questionCountOptions, (option, k0, i0) => {
          return {
            a: common_vendor.t(option.label),
            b: option.value,
            c: questionCount.value === option.value ? 1 : "",
            d: common_vendor.o(($event) => questionCount.value = option.value, option.value)
          };
        }),
        b: common_vendor.f(operationOptions, (option, k0, i0) => {
          return {
            a: common_vendor.t(option.icon),
            b: common_vendor.t(option.label),
            c: option.value,
            d: isOperationSelected(option.value) ? 1 : "",
            e: common_vendor.o(($event) => toggleOperation(option.value), option.value)
          };
        }),
        c: difficultyMode.value === "follow"
      }, difficultyMode.value === "follow" ? {} : {}, {
        d: common_vendor.t(((_a = difficultyOptions.find((d) => d.value === __props.currentDifficulty)) == null ? void 0 : _a.label) || "一年级"),
        e: difficultyMode.value === "follow" ? 1 : "",
        f: common_vendor.o(($event) => difficultyMode.value = "follow"),
        g: difficultyMode.value === "manual"
      }, difficultyMode.value === "manual" ? {} : {}, {
        h: difficultyMode.value === "manual" ? 1 : "",
        i: common_vendor.o(($event) => difficultyMode.value = "manual"),
        j: difficultyMode.value === "manual"
      }, difficultyMode.value === "manual" ? {
        k: common_vendor.f(difficultyOptions, (option, k0, i0) => {
          return {
            a: common_vendor.t(option.label),
            b: option.value,
            c: manualDifficulty.value === option.value ? 1 : "",
            d: common_vendor.o(($event) => manualDifficulty.value = option.value, option.value)
          };
        })
      } : {}, {
        l: includeAnswer.value ? 1 : "",
        m: common_vendor.o(($event) => includeAnswer.value = true),
        n: !includeAnswer.value ? 1 : "",
        o: common_vendor.o(($event) => includeAnswer.value = false),
        p: paperOrientation.value === "portrait" ? 1 : "",
        q: common_vendor.o(($event) => paperOrientation.value = "portrait"),
        r: paperOrientation.value === "landscape" ? 1 : "",
        s: common_vendor.o(($event) => paperOrientation.value = "landscape"),
        t: !__props.isVip
      }, !__props.isVip ? {
        v: common_vendor.t(__props.remainingCount),
        w: common_vendor.o(($event) => _ctx.$emit("upgrade"))
      } : {}, {
        x: common_vendor.t(common_vendor.unref(canGenerate) ? "生成PDF" : "今日次数已用完"),
        y: !common_vendor.unref(canGenerate) ? 1 : "",
        z: !common_vendor.unref(canGenerate),
        A: common_vendor.o(handleGenerate)
      });
    };
  }
});
const PdfSettings = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main$1, [["__scopeId", "data-v-f2d22962"], ["__file", "/Users/zhangyuxiao/private/code/private/oral-star/frontend/src/components/pdf/PdfSettings.vue"]]);
const _sfc_main = /* @__PURE__ */ common_vendor.defineComponent({
  __name: "PdfPreview",
  props: {
    status: { default: "idle" },
    progress: { default: 0 },
    fileUrl: null,
    fileId: null,
    errorMessage: null
  },
  emits: ["preview", "download", "retry", "close"],
  setup(__props, { emit }) {
    const props = __props;
    const statusText = common_vendor.computed(() => {
      switch (props.status) {
        case "generating":
          return props.progress < 30 ? "正在生成题目..." : props.progress < 70 ? "正在排版..." : "即将完成...";
        case "success":
          return "PDF 生成成功！";
        case "error":
          return props.errorMessage || "生成失败，请重试";
        default:
          return "";
      }
    });
    const statusIcon = common_vendor.computed(() => {
      switch (props.status) {
        case "generating":
          return "⏳";
        case "success":
          return "✅";
        case "error":
          return "❌";
        default:
          return "";
      }
    });
    const handlePreview = () => {
      emit("preview");
    };
    const handleDownload = () => {
      emit("download");
    };
    const handleRetry = () => {
      emit("retry");
    };
    const handleClose = () => {
      emit("close");
    };
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: __props.status !== "idle"
      }, __props.status !== "idle" ? common_vendor.e({
        b: common_vendor.o(handleClose),
        c: __props.status === "generating"
      }, __props.status === "generating" ? {
        d: common_vendor.t(__props.progress),
        e: __props.progress + "%",
        f: common_vendor.t(common_vendor.unref(statusText))
      } : __props.status === "success" ? {
        h: common_vendor.t(common_vendor.unref(statusIcon)),
        i: common_vendor.t(common_vendor.unref(statusText)),
        j: common_vendor.o(handlePreview),
        k: common_vendor.o(handleDownload)
      } : __props.status === "error" ? {
        m: common_vendor.t(common_vendor.unref(statusIcon)),
        n: common_vendor.t(common_vendor.unref(statusText)),
        o: common_vendor.o(handleRetry)
      } : {}, {
        g: __props.status === "success",
        l: __props.status === "error",
        p: common_vendor.o(() => {
        }),
        q: common_vendor.o(handleClose)
      }) : {});
    };
  }
});
const PdfPreview = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-672ae210"], ["__file", "/Users/zhangyuxiao/private/code/private/oral-star/frontend/src/components/pdf/PdfPreview.vue"]]);
exports.PdfPreview = PdfPreview;
exports.PdfSettings = PdfSettings;
