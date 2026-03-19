"use strict";
const common_vendor = require("../../common/vendor.js");
const api_paper = require("../../api/paper.js");
require("../../api/request.js");
const _sfc_main = /* @__PURE__ */ common_vendor.defineComponent({
  __name: "index",
  setup(__props) {
    const currentChildId = common_vendor.ref(1);
    const loading = common_vendor.ref(false);
    const hasSubmittedToday = common_vendor.ref(false);
    const submittedRecord = common_vendor.ref(null);
    const form = common_vendor.reactive({
      totalCount: "",
      correctCount: "",
      operations: ["add", "sub"]
    });
    const errors = common_vendor.reactive({
      totalCount: "",
      correctCount: "",
      operations: ""
    });
    const submitResult = common_vendor.ref(null);
    const confirmModal = common_vendor.ref(null);
    const operationOptions = [
      { value: "add", label: "加法", icon: "➕" },
      { value: "sub", label: "减法", icon: "➖" },
      { value: "mul", label: "乘法", icon: "✖️" },
      { value: "div", label: "除法", icon: "➗" }
    ];
    const accuracy = common_vendor.computed(() => {
      const total = parseInt(form.totalCount) || 0;
      const correct = parseInt(form.correctCount) || 0;
      if (total === 0)
        return 0;
      return Math.round(correct / total * 100);
    });
    const loadTodayStatus = async () => {
      try {
        const childId = common_vendor.index.getStorageSync("currentChildId");
        if (childId) {
          currentChildId.value = childId;
        }
        const status = await api_paper.getTodayPaperStatus(currentChildId.value);
        hasSubmittedToday.value = status.hasSubmitted;
        if (status.record) {
          submittedRecord.value = status.record;
        }
      } catch (err) {
        console.error("加载今日状态失败:", err);
      }
    };
    const toggleOperation = (value) => {
      const index = form.operations.indexOf(value);
      if (index === -1) {
        form.operations.push(value);
      } else if (form.operations.length > 1) {
        form.operations.splice(index, 1);
      } else {
        common_vendor.index.showToast({
          title: "至少选择一种题型",
          icon: "none"
        });
      }
      errors.operations = "";
    };
    const validateForm = () => {
      let valid = true;
      const total = parseInt(form.totalCount);
      if (!form.totalCount || isNaN(total) || total <= 0) {
        errors.totalCount = "请输入有效的总题数";
        valid = false;
      } else if (total > 500) {
        errors.totalCount = "总题数不能超过500";
        valid = false;
      } else {
        errors.totalCount = "";
      }
      const correct = parseInt(form.correctCount);
      if (!form.correctCount || isNaN(correct) || correct < 0) {
        errors.correctCount = "请输入有效的正确题数";
        valid = false;
      } else if (correct > total) {
        errors.correctCount = "正确题数不能大于总题数";
        valid = false;
      } else {
        errors.correctCount = "";
      }
      if (form.operations.length === 0) {
        errors.operations = "请至少选择一种题型";
        valid = false;
      } else {
        errors.operations = "";
      }
      return valid;
    };
    const handleSubmit = async () => {
      if (!validateForm()) {
        return;
      }
      const total = parseInt(form.totalCount);
      const correct = parseInt(form.correctCount);
      if (total > 150) {
        confirmModal.value = {
          show: true,
          title: "确认提交",
          content: `您录入的总题数为 ${total} 题，确定要提交吗？`,
          onConfirm: () => {
            confirmModal.value = null;
            checkAccuracyAndSubmit(total, correct);
          }
        };
        return;
      }
      checkAccuracyAndSubmit(total, correct);
    };
    const checkAccuracyAndSubmit = (total, correct) => {
      if (correct === total && total > 0) {
        confirmModal.value = {
          show: true,
          title: "确认提交",
          content: "您的正确率为 100%，太棒了！确定要提交吗？",
          onConfirm: () => {
            confirmModal.value = null;
            doSubmit();
          }
        };
        return;
      }
      doSubmit();
    };
    const doSubmit = async () => {
      loading.value = true;
      try {
        const data = {
          childId: currentChildId.value,
          totalCount: parseInt(form.totalCount),
          correctCount: parseInt(form.correctCount),
          operations: form.operations
        };
        const response = await api_paper.submitPaper(data);
        if (response.success) {
          submitResult.value = {
            show: true,
            success: true,
            expGained: response.expGained || 0,
            accuracy: response.accuracy || accuracy.value
          };
          hasSubmittedToday.value = true;
        } else {
          common_vendor.index.showToast({
            title: response.message || "录入失败，请重试",
            icon: "none"
          });
        }
      } catch (err) {
        console.error("提交失败:", err);
        common_vendor.index.showToast({
          title: err.message || "录入失败，请重试",
          icon: "none"
        });
      } finally {
        loading.value = false;
      }
    };
    const handleResultClose = () => {
      submitResult.value = null;
      common_vendor.index.switchTab({
        url: "/pages/index/index"
      });
    };
    const handleConfirmCancel = () => {
      confirmModal.value = null;
    };
    const handleBack = () => {
      common_vendor.index.navigateBack();
    };
    common_vendor.onMounted(() => {
      loadTodayStatus();
    });
    return (_ctx, _cache) => {
      var _a, _b, _c, _d;
      return common_vendor.e({
        a: common_vendor.o(handleBack),
        b: hasSubmittedToday.value
      }, hasSubmittedToday.value ? common_vendor.e({
        c: submittedRecord.value
      }, submittedRecord.value ? {
        d: common_vendor.t(submittedRecord.value.totalCount),
        e: common_vendor.t(submittedRecord.value.correctCount),
        f: common_vendor.t(Math.round(submittedRecord.value.correctCount / submittedRecord.value.totalCount * 100))
      } : {}) : common_vendor.e({
        g: common_vendor.o([($event) => form.totalCount = $event.detail.value, ($event) => errors.totalCount = ""]),
        h: form.totalCount,
        i: errors.totalCount ? 1 : "",
        j: errors.totalCount
      }, errors.totalCount ? {
        k: common_vendor.t(errors.totalCount)
      } : {}, {
        l: common_vendor.o([($event) => form.correctCount = $event.detail.value, ($event) => errors.correctCount = ""]),
        m: form.correctCount,
        n: errors.correctCount ? 1 : "",
        o: errors.correctCount
      }, errors.correctCount ? {
        p: common_vendor.t(errors.correctCount)
      } : {}, {
        q: form.totalCount && form.correctCount
      }, form.totalCount && form.correctCount ? {
        r: common_vendor.t(common_vendor.unref(accuracy)),
        s: common_vendor.unref(accuracy) === 100 ? 1 : ""
      } : {}, {
        t: common_vendor.f(operationOptions, (op, k0, i0) => {
          return {
            a: common_vendor.t(op.icon),
            b: common_vendor.t(op.label),
            c: op.value,
            d: form.operations.includes(op.value) ? 1 : "",
            e: common_vendor.o(($event) => toggleOperation(op.value), op.value)
          };
        }),
        v: errors.operations
      }, errors.operations ? {
        w: common_vendor.t(errors.operations)
      } : {}, {
        x: loading.value
      }, loading.value ? {} : {}, {
        y: loading.value ? 1 : "",
        z: loading.value,
        A: common_vendor.o(handleSubmit)
      }), {
        B: (_a = confirmModal.value) == null ? void 0 : _a.show
      }, ((_b = confirmModal.value) == null ? void 0 : _b.show) ? {
        C: common_vendor.t(confirmModal.value.title),
        D: common_vendor.t(confirmModal.value.content),
        E: common_vendor.o(handleConfirmCancel),
        F: common_vendor.o(
          //@ts-ignore
          (...args) => confirmModal.value.onConfirm && confirmModal.value.onConfirm(...args)
        ),
        G: common_vendor.o(() => {
        }),
        H: common_vendor.o(handleConfirmCancel)
      } : {}, {
        I: (_c = submitResult.value) == null ? void 0 : _c.show
      }, ((_d = submitResult.value) == null ? void 0 : _d.show) ? {
        J: common_vendor.t(submitResult.value.expGained),
        K: common_vendor.t(submitResult.value.accuracy),
        L: common_vendor.o(handleResultClose)
      } : {});
    };
  }
});
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-3422a259"], ["__file", "/Users/zhangyuxiao/private/code/private/oral-star/frontend/src/pages/paper/index.vue"]]);
wx.createPage(MiniProgramPage);
