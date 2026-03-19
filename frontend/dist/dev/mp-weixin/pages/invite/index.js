"use strict";
const common_vendor = require("../../common/vendor.js");
const api_invite = require("../../api/invite.js");
const types_invite = require("../../types/invite.js");
require("../../api/request.js");
if (!Math) {
  InvitePoster();
}
const InvitePoster = () => "../../components/invite/InvitePoster.js";
const _sfc_defineComponent = /* @__PURE__ */ common_vendor.defineComponent({
  __name: "index",
  setup(__props) {
    const inviteStats = common_vendor.reactive({
      inviteCode: "",
      invitedCount: 0,
      rewardDays: 0,
      totalRewards: 0
    });
    const records = common_vendor.ref([]);
    const inviteRules = types_invite.INVITE_RULES;
    const inviteFaq = types_invite.INVITE_FAQ;
    const expandedFaq = common_vendor.ref(null);
    const showPoster = common_vendor.ref(false);
    const loadInviteStats = async () => {
      try {
        const stats = await api_invite.getInviteStats();
        inviteStats.inviteCode = stats.inviteCode;
        inviteStats.invitedCount = stats.invitedCount;
        inviteStats.rewardDays = stats.rewardDays;
        inviteStats.totalRewards = stats.totalRewards;
      } catch (err) {
        console.error("加载邀请统计失败:", err);
      }
    };
    const loadInviteRecords = async () => {
      try {
        const res = await api_invite.getInviteRecords({ page: 1, pageSize: 10 });
        records.value = res.list;
      } catch (err) {
        console.error("加载邀请记录失败:", err);
      }
    };
    const handleCopyCode = () => {
      if (!inviteStats.inviteCode) {
        common_vendor.index.showToast({
          title: "邀请码加载中",
          icon: "none"
        });
        return;
      }
      common_vendor.index.setClipboardData({
        data: inviteStats.inviteCode,
        success: () => {
          common_vendor.index.showToast({
            title: "复制成功",
            icon: "success"
          });
        },
        fail: () => {
          common_vendor.index.showToast({
            title: "复制失败",
            icon: "none"
          });
        }
      });
    };
    const handleShare = () => {
      common_vendor.index.showToast({
        title: "请点击右上角分享",
        icon: "none"
      });
    };
    const formatTime = (timeStr) => {
      if (!timeStr)
        return "";
      const date = new Date(timeStr);
      const month = date.getMonth() + 1;
      const day = date.getDate();
      return `${month}月${day}日`;
    };
    const toggleFaq = (index) => {
      if (expandedFaq.value === index) {
        expandedFaq.value = null;
      } else {
        expandedFaq.value = index;
      }
    };
    const handleBack = () => {
      common_vendor.index.navigateBack();
    };
    common_vendor.onMounted(() => {
      loadInviteStats();
      loadInviteRecords();
    });
    common_vendor.onShareAppMessage(() => {
      return {
        title: "口算星球 - 让孩子爱上口算",
        path: `/pages/index/index?inviteCode=${inviteStats.inviteCode}`,
        imageUrl: "/static/share-poster.png"
      };
    });
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: common_vendor.o(handleBack),
        b: common_vendor.t(inviteStats.inviteCode || "加载中..."),
        c: common_vendor.o(handleCopyCode),
        d: common_vendor.o(handleShare),
        e: common_vendor.o(($event) => showPoster.value = true),
        f: common_vendor.t(inviteStats.invitedCount),
        g: common_vendor.t(inviteStats.rewardDays),
        h: common_vendor.f(common_vendor.unref(inviteRules), (rule, index, i0) => {
          return {
            a: common_vendor.t(rule.icon),
            b: common_vendor.t(rule.title),
            c: common_vendor.t(rule.content),
            d: index
          };
        }),
        i: records.value.length === 0
      }, records.value.length === 0 ? {} : {
        j: common_vendor.f(records.value, (record, k0, i0) => {
          return {
            a: common_vendor.t(record.inviteeAvatar || "👤"),
            b: common_vendor.t(record.inviteeNickname),
            c: common_vendor.t(formatTime(record.inviteTime)),
            d: common_vendor.t(record.rewardDays),
            e: record.id
          };
        })
      }, {
        k: common_vendor.f(common_vendor.unref(inviteFaq), (faq, index, i0) => {
          return common_vendor.e({
            a: common_vendor.t(faq.question),
            b: expandedFaq.value === index ? 1 : "",
            c: expandedFaq.value === index
          }, expandedFaq.value === index ? {
            d: common_vendor.t(faq.answer)
          } : {}, {
            e: index,
            f: common_vendor.o(($event) => toggleFaq(index), index)
          });
        }),
        l: common_vendor.o(($event) => showPoster.value = $event),
        m: common_vendor.p({
          ["invite-code"]: inviteStats.inviteCode,
          visible: showPoster.value
        })
      });
    };
  }
});
_sfc_defineComponent.__runtimeHooks = 2;
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_defineComponent, [["__scopeId", "data-v-0665bf1d"], ["__file", "/Users/zhangyuxiao/private/code/private/oral-star/frontend/src/pages/invite/index.vue"]]);
wx.createPage(MiniProgramPage);
