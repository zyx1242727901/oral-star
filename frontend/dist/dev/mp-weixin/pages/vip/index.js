"use strict";
const common_vendor = require("../../common/vendor.js");
const api_payment = require("../../api/payment.js");
require("../../api/request.js");
const _sfc_main = /* @__PURE__ */ common_vendor.defineComponent({
  __name: "index",
  setup(__props) {
    const vipStatus = common_vendor.reactive({
      isVip: false,
      type: void 0,
      expireTime: void 0
    });
    const paying = common_vendor.ref(false);
    const payResult = common_vendor.reactive({
      show: false,
      success: false,
      message: ""
    });
    const benefits = [
      {
        icon: "👨‍👩‍👧‍👦",
        title: "多孩档案不限制",
        description: "支持添加多个孩子档案"
      },
      {
        icon: "📄",
        title: "PDF无限生成",
        description: "不限次数生成练习题PDF"
      },
      {
        icon: "📊",
        title: "薄弱点分析",
        description: "智能分析孩子的薄弱知识点"
      },
      {
        icon: "📈",
        title: "详细周报",
        description: "每周生成详细的学习报告"
      },
      {
        icon: "🎓",
        title: "高年级题型",
        description: "解锁更多高年级数学题型"
      },
      {
        icon: "🎫",
        title: "补签卡每月发放",
        description: "每月赠送补签卡，不怕漏打卡"
      }
    ];
    const reviews = [
      {
        avatar: "👩",
        name: "小明妈妈",
        content: "孩子用了一个月，口算能力明显提升，每天练习10分钟，效果很好！"
      },
      {
        avatar: "👨",
        name: "小红爸爸",
        content: "薄弱点分析功能很实用，能精准定位孩子的问题，针对性练习效果更好。"
      },
      {
        avatar: "👩",
        name: "小华妈妈",
        content: "周报功能让我随时了解孩子的学习进度，非常贴心的设计！"
      }
    ];
    const loadVipStatus = async () => {
      try {
        const status = await api_payment.getVipStatus();
        vipStatus.isVip = status.isVip;
        vipStatus.type = status.type;
        vipStatus.expireTime = status.expireTime;
      } catch (err) {
        console.error("获取VIP状态失败:", err);
      }
    };
    const handleBuy = async () => {
      if (paying.value)
        return;
      paying.value = true;
      try {
        const orderRes = await api_payment.createPaymentOrder({
          productId: 1
          // 永久会员商品ID
        });
        if (!orderRes.success || !orderRes.paymentParams) {
          throw new Error(orderRes.message || "创建订单失败");
        }
        const payParams = orderRes.paymentParams;
        common_vendor.index.requestPayment({
          provider: "wxpay",
          timeStamp: payParams.timeStamp,
          nonceStr: payParams.nonceStr,
          package: payParams.package,
          signType: payParams.signType,
          paySign: payParams.paySign,
          success: async () => {
            await handlePaySuccess(orderRes.orderId);
          },
          fail: (err) => {
            var _a;
            if ((_a = err.errMsg) == null ? void 0 : _a.includes("cancel")) {
              common_vendor.index.showToast({
                title: "已取消支付",
                icon: "none"
              });
            } else {
              payResult.show = true;
              payResult.success = false;
              payResult.message = "支付失败，请重试";
            }
          },
          complete: () => {
            paying.value = false;
          }
        });
      } catch (err) {
        console.error("购买失败:", err);
        paying.value = false;
        common_vendor.index.showToast({
          title: err.message || "购买失败，请重试",
          icon: "none"
        });
      }
    };
    const handlePaySuccess = async (orderId) => {
      try {
        const result = await api_payment.queryPaymentResult(orderId);
        if (result.success && result.status === "success") {
          payResult.show = true;
          payResult.success = true;
          payResult.message = "恭喜您成为永久会员，现在可以享受所有会员权益了！";
          await loadVipStatus();
        } else {
          payResult.show = true;
          payResult.success = false;
          payResult.message = result.message || "支付失败，请重试";
        }
      } catch (err) {
        console.error("查询支付结果失败:", err);
        payResult.show = true;
        payResult.success = false;
        payResult.message = "支付结果查询失败，请稍后查看会员状态";
      }
    };
    const handleResultClose = () => {
      payResult.show = false;
      if (payResult.success) {
        common_vendor.index.switchTab({
          url: "/pages/index/index"
        });
      }
    };
    const handleBack = () => {
      common_vendor.index.navigateBack();
    };
    common_vendor.onMounted(() => {
      loadVipStatus();
    });
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: common_vendor.o(handleBack),
        b: vipStatus.isVip
      }, vipStatus.isVip ? {} : {}, {
        c: common_vendor.f(benefits, (benefit, k0, i0) => {
          return {
            a: common_vendor.t(benefit.icon),
            b: common_vendor.t(benefit.title),
            c: common_vendor.t(benefit.description),
            d: benefit.title
          };
        }),
        d: !vipStatus.isVip
      }, !vipStatus.isVip ? {} : {}, {
        e: common_vendor.f(reviews, (review, index, i0) => {
          return {
            a: common_vendor.t(review.avatar),
            b: common_vendor.t(review.name),
            c: common_vendor.f(5, (i, k1, i1) => {
              return {
                a: i
              };
            }),
            d: common_vendor.t(review.content),
            e: index
          };
        }),
        f: !vipStatus.isVip
      }, !vipStatus.isVip ? common_vendor.e({
        g: paying.value
      }, paying.value ? {} : {}, {
        h: paying.value ? 1 : "",
        i: paying.value,
        j: common_vendor.o(handleBuy)
      }) : {}, {
        k: payResult.show
      }, payResult.show ? {
        l: common_vendor.t(payResult.success ? "🎉" : "😔"),
        m: common_vendor.t(payResult.success ? "开通成功！" : "支付失败"),
        n: common_vendor.t(payResult.message),
        o: common_vendor.t(payResult.success ? "开始使用" : "重新支付"),
        p: common_vendor.o(handleResultClose)
      } : {});
    };
  }
});
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-42d065e8"], ["__file", "/Users/zhangyuxiao/private/code/private/oral-star/frontend/src/pages/vip/index.vue"]]);
wx.createPage(MiniProgramPage);
