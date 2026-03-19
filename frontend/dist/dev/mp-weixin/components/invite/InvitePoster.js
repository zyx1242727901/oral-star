"use strict";
const common_vendor = require("../../common/vendor.js");
const _sfc_main = /* @__PURE__ */ common_vendor.defineComponent({
  __name: "InvitePoster",
  props: {
    visible: { type: Boolean, default: false },
    inviteCode: { default: "" },
    nickname: { default: "口算星球用户" },
    avatarUrl: { default: "" }
  },
  emits: ["update:visible", "saved"],
  setup(__props, { emit }) {
    const props = __props;
    const canvasWidth = 300;
    const canvasHeight = 450;
    const scale = 2;
    const generating = common_vendor.ref(false);
    const posterPath = common_vendor.ref("");
    common_vendor.watch(() => props.visible, async (newVal) => {
      if (newVal && props.inviteCode) {
        await common_vendor.nextTick$1();
        generatePoster();
      }
    });
    const generatePoster = async () => {
      generating.value = true;
      try {
        const ctx = common_vendor.index.createCanvasContext("invitePoster");
        ctx.scale(scale, scale);
        const gradient = ctx.createLinearGradient(0, 0, 0, canvasHeight / scale);
        gradient.addColorStop(0, "#667eea");
        gradient.addColorStop(0.4, "#764ba2");
        gradient.addColorStop(1, "#f5f6fa");
        ctx.setFillStyle(gradient);
        ctx.fillRect(0, 0, canvasWidth / scale, canvasHeight / scale);
        ctx.setFillStyle("rgba(255, 255, 255, 0.1)");
        ctx.beginPath();
        ctx.arc(-20, -20, 80, 0, Math.PI * 2);
        ctx.fill();
        ctx.beginPath();
        ctx.arc(canvasWidth / scale + 30, 50, 60, 0, Math.PI * 2);
        ctx.fill();
        ctx.setFillStyle("#ffffff");
        ctx.setFontSize(18);
        ctx.setTextAlign("center");
        ctx.fillText("口算星球", canvasWidth / scale / 2, 40);
        ctx.setFontSize(12);
        ctx.fillText("让孩子爱上口算", canvasWidth / scale / 2, 58);
        const cardY = 75;
        const cardHeight = 120;
        ctx.setFillStyle("#ffffff");
        roundRect(ctx, 15, cardY, canvasWidth / scale - 30, cardHeight, 12);
        ctx.fill();
        ctx.setFillStyle("#e8f0fe");
        ctx.beginPath();
        ctx.arc(canvasWidth / scale / 2, cardY + 35, 25, 0, Math.PI * 2);
        ctx.fill();
        ctx.setFillStyle("#667eea");
        ctx.setFontSize(20);
        ctx.setTextAlign("center");
        ctx.fillText("👤", canvasWidth / scale / 2, cardY + 42);
        ctx.setFillStyle("#333333");
        ctx.setFontSize(14);
        ctx.fillText(props.nickname || "口算星球用户", canvasWidth / scale / 2, cardY + 75);
        ctx.setFillStyle("#666666");
        ctx.setFontSize(11);
        ctx.fillText("邀请你一起来练口算", canvasWidth / scale / 2, cardY + 95);
        const codeY = cardY + cardHeight + 15;
        ctx.setFillStyle("#ffffff");
        roundRect(ctx, 15, codeY, canvasWidth / scale - 30, 55, 12);
        ctx.fill();
        ctx.setFillStyle("#999999");
        ctx.setFontSize(10);
        ctx.fillText("专属邀请码", canvasWidth / scale / 2, codeY + 18);
        ctx.setFillStyle("#667eea");
        ctx.setFontSize(20);
        ctx.fillText(props.inviteCode, canvasWidth / scale / 2, codeY + 42);
        const rewardY = codeY + 65;
        ctx.setFillStyle("#ffffff");
        roundRect(ctx, 15, rewardY, canvasWidth / scale - 30, 45, 12);
        ctx.fill();
        ctx.setFillStyle("#52c41a");
        ctx.setFontSize(11);
        ctx.fillText("🎁 双方各得3天VIP", canvasWidth / scale / 2, rewardY + 28);
        ctx.setFillStyle("#999999");
        ctx.setFontSize(9);
        ctx.fillText("长按识别小程序码", canvasWidth / scale / 2, canvasHeight / scale - 25);
        ctx.fillText('或搜索"口算星球"小程序', canvasWidth / scale / 2, canvasHeight / scale - 12);
        ctx.draw(false, () => {
          generating.value = false;
        });
      } catch (err) {
        console.error("生成海报失败:", err);
        generating.value = false;
        common_vendor.index.showToast({
          title: "生成失败，请重试",
          icon: "none"
        });
      }
    };
    const roundRect = (ctx, x, y, w, h, r) => {
      ctx.beginPath();
      ctx.moveTo(x + r, y);
      ctx.lineTo(x + w - r, y);
      ctx.arcTo(x + w, y, x + w, y + r, r);
      ctx.lineTo(x + w, y + h - r);
      ctx.arcTo(x + w, y + h, x + w - r, y + h, r);
      ctx.lineTo(x + r, y + h);
      ctx.arcTo(x, y + h, x, y + h - r, r);
      ctx.lineTo(x, y + r);
      ctx.arcTo(x, y, x + r, y, r);
      ctx.closePath();
    };
    const handleSave = async () => {
      var _a, _b;
      if (generating.value)
        return;
      try {
        const authRes = await common_vendor.index.getSetting({});
        const hasAuth = (_a = authRes.authSetting) == null ? void 0 : _a["scope.writePhotosAlbum"];
        if (hasAuth === false) {
          common_vendor.index.showModal({
            title: "提示",
            content: "需要您授权保存图片到相册",
            confirmText: "去设置",
            success: (res) => {
              if (res.confirm) {
                common_vendor.index.openSetting({});
              }
            }
          });
          return;
        }
        if (hasAuth === void 0) {
          await common_vendor.index.authorize({ scope: "scope.writePhotosAlbum" });
        }
        const canvasRes = await new Promise((resolve, reject) => {
          common_vendor.index.canvasToTempFilePath({
            canvasId: "invitePoster",
            width: canvasWidth * scale,
            height: canvasHeight * scale,
            destWidth: canvasWidth * scale,
            destHeight: canvasHeight * scale,
            success: resolve,
            fail: reject
          });
        });
        posterPath.value = canvasRes.tempFilePath;
        await common_vendor.index.saveImageToPhotosAlbum({
          filePath: posterPath.value
        });
        common_vendor.index.showToast({
          title: "已保存到相册",
          icon: "success"
        });
        emit("saved");
      } catch (err) {
        console.error("保存失败:", err);
        if ((_b = err.errMsg) == null ? void 0 : _b.includes("auth deny")) {
          common_vendor.index.showToast({
            title: "请授权保存图片",
            icon: "none"
          });
        } else {
          common_vendor.index.showToast({
            title: "保存失败",
            icon: "none"
          });
        }
      }
    };
    const handleShare = async () => {
      if (generating.value)
        return;
      common_vendor.index.showToast({
        title: "请长按海报分享",
        icon: "none"
      });
    };
    const handleClose = () => {
      emit("update:visible", false);
    };
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: __props.visible
      }, __props.visible ? common_vendor.e({
        b: canvasWidth + "px",
        c: canvasHeight + "px",
        d: generating.value
      }, generating.value ? {} : {}, {
        e: common_vendor.o(handleSave),
        f: generating.value,
        g: common_vendor.o(handleShare),
        h: generating.value,
        i: common_vendor.o(handleClose),
        j: common_vendor.o(() => {
        }),
        k: common_vendor.o(handleClose)
      }) : {});
    };
  }
});
const Component = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-c61de2b2"], ["__file", "/Users/zhangyuxiao/private/code/private/oral-star/frontend/src/components/invite/InvitePoster.vue"]]);
wx.createComponent(Component);
