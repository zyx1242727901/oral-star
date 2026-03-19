"use strict";
const common_vendor = require("../../common/vendor.js");
const _sfc_main = /* @__PURE__ */ common_vendor.defineComponent({
  __name: "PasswordModal",
  props: {
    visible: { type: Boolean, default: false },
    title: { default: "请输入家长密码" }
  },
  emits: ["update:visible", "confirm", "cancel"],
  setup(__props, { emit }) {
    const props = __props;
    const password = common_vendor.ref("");
    const errorMessage = common_vendor.ref("");
    const isLoading = common_vendor.ref(false);
    common_vendor.watch(() => props.visible, (newVal) => {
      if (newVal) {
        password.value = "";
        errorMessage.value = "";
        isLoading.value = false;
      }
    });
    function handleClose() {
      emit("update:visible", false);
      emit("cancel");
    }
    function handleConfirm() {
      if (!password.value) {
        errorMessage.value = "请输入密码";
        return;
      }
      if (password.value.length < 4) {
        errorMessage.value = "密码至少4位";
        return;
      }
      errorMessage.value = "";
      emit("confirm", password.value);
    }
    function handleNumberInput(num) {
      if (password.value.length < 6) {
        password.value += num;
        errorMessage.value = "";
      }
    }
    function handleDelete() {
      if (password.value.length > 0) {
        password.value = password.value.slice(0, -1);
        errorMessage.value = "";
      }
    }
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: __props.visible
      }, __props.visible ? common_vendor.e({
        b: common_vendor.t(__props.title),
        c: common_vendor.o(handleClose),
        d: common_vendor.f(6, (i, k0, i0) => {
          return common_vendor.e({
            a: password.value.length >= i
          }, password.value.length >= i ? {} : {}, {
            b: i,
            c: password.value.length >= i ? 1 : ""
          });
        }),
        e: errorMessage.value
      }, errorMessage.value ? {
        f: common_vendor.t(errorMessage.value)
      } : {}, {
        g: common_vendor.o(($event) => handleNumberInput("1")),
        h: common_vendor.o(($event) => handleNumberInput("2")),
        i: common_vendor.o(($event) => handleNumberInput("3")),
        j: common_vendor.o(($event) => handleNumberInput("4")),
        k: common_vendor.o(($event) => handleNumberInput("5")),
        l: common_vendor.o(($event) => handleNumberInput("6")),
        m: common_vendor.o(($event) => handleNumberInput("7")),
        n: common_vendor.o(($event) => handleNumberInput("8")),
        o: common_vendor.o(($event) => handleNumberInput("9")),
        p: common_vendor.o(($event) => handleNumberInput("0")),
        q: common_vendor.o(handleDelete),
        r: password.value.length < 4 ? 1 : "",
        s: common_vendor.o(handleConfirm),
        t: common_vendor.o(() => {
        }),
        v: common_vendor.o(handleClose)
      }) : {});
    };
  }
});
const PasswordModal = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-df2ba07e"], ["__file", "/Users/zhangyuxiao/private/code/private/oral-star/frontend/src/components/password/PasswordModal.vue"]]);
exports.PasswordModal = PasswordModal;
