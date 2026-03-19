"use strict";
const common_vendor = require("../../common/vendor.js");
const api_home = require("../../api/home.js");
const api_user = require("../../api/user.js");
const components_child_index = require("../../components/child/index.js");
const components_password_index = require("../../components/password/index.js");
require("../../api/request.js");
if (!Math) {
  (common_vendor.unref(components_child_index.StarPlanet) + common_vendor.unref(components_child_index.TodayTask) + common_vendor.unref(components_child_index.StatsCard) + common_vendor.unref(components_password_index.PasswordModal))();
}
const _sfc_main = /* @__PURE__ */ common_vendor.defineComponent({
  __name: "index",
  setup(__props) {
    const isLoading = common_vendor.ref(true);
    const hasError = common_vendor.ref(false);
    const childInfo = common_vendor.ref(null);
    const todayProgress = common_vendor.reactive({
      completed: 0,
      target: 10,
      isTargetReached: false
    });
    const achievementsPreview = common_vendor.ref([]);
    const stats = common_vendor.reactive({
      streakDays: 0,
      totalCorrect: 0,
      level: 1,
      exp: 0,
      expToNextLevel: 100
    });
    const passwordModalVisible = common_vendor.ref(false);
    async function loadHomeData() {
      try {
        isLoading.value = true;
        hasError.value = false;
        const data = await api_home.getChildHomeData();
        childInfo.value = data.childInfo;
        todayProgress.completed = data.todayProgress.completed;
        todayProgress.target = data.todayProgress.target;
        todayProgress.isTargetReached = data.todayProgress.isTargetReached;
        achievementsPreview.value = data.achievementsPreview;
        stats.streakDays = data.stats.streakDays;
        stats.totalCorrect = data.stats.totalCorrect;
        stats.level = data.stats.level;
        stats.exp = data.stats.exp;
        stats.expToNextLevel = data.stats.expToNextLevel;
      } catch (error) {
        console.error("加载首页数据失败:", error);
        hasError.value = true;
      } finally {
        isLoading.value = false;
      }
    }
    function handleStartPractice() {
      common_vendor.index.navigateTo({
        url: "/pages/answer/index"
      });
    }
    function goToAchievement() {
      common_vendor.index.navigateTo({
        url: "/pages/achievement/index"
      });
    }
    function showPasswordModal() {
      passwordModalVisible.value = true;
    }
    const isVerifying = common_vendor.ref(false);
    async function handlePasswordConfirm(password) {
      if (isVerifying.value)
        return;
      try {
        isVerifying.value = true;
        const result = await api_user.verifyPassword(password);
        if (result.success && result.verified) {
          passwordModalVisible.value = false;
          common_vendor.index.switchTab({
            url: "/pages/index/index"
          });
        } else {
          common_vendor.index.showToast({
            title: "密码错误",
            icon: "none"
          });
        }
      } catch (error) {
        console.error("密码验证失败:", error);
        common_vendor.index.showToast({
          title: "验证失败，请重试",
          icon: "none"
        });
      } finally {
        isVerifying.value = false;
      }
    }
    function handlePasswordCancel() {
      passwordModalVisible.value = false;
    }
    common_vendor.onMounted(() => {
      loadHomeData();
    });
    return (_ctx, _cache) => {
      var _a, _b;
      return common_vendor.e({
        a: isLoading.value
      }, isLoading.value ? {} : hasError.value ? {
        c: common_vendor.o(loadHomeData)
      } : {
        d: common_vendor.p({
          name: ((_a = childInfo.value) == null ? void 0 : _a.name) || "小朋友",
          avatarId: ((_b = childInfo.value) == null ? void 0 : _b.avatarId) || 1,
          level: stats.level,
          medals: achievementsPreview.value
        }),
        e: common_vendor.o(handleStartPractice),
        f: common_vendor.p({
          completed: todayProgress.completed,
          target: todayProgress.target,
          isTargetReached: todayProgress.isTargetReached
        }),
        g: common_vendor.p({
          streakDays: stats.streakDays,
          totalCorrect: stats.totalCorrect,
          level: stats.level,
          exp: stats.exp,
          expToNextLevel: stats.expToNextLevel
        })
      }, {
        b: hasError.value,
        h: common_vendor.o(goToAchievement),
        i: common_vendor.o(showPasswordModal),
        j: common_vendor.o(handlePasswordConfirm),
        k: common_vendor.o(handlePasswordCancel),
        l: common_vendor.o(($event) => passwordModalVisible.value = $event),
        m: common_vendor.p({
          title: "请输入家长密码",
          visible: passwordModalVisible.value
        })
      });
    };
  }
});
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-6dc2a8f7"], ["__file", "/Users/zhangyuxiao/private/code/private/oral-star/frontend/src/pages/child/index.vue"]]);
wx.createPage(MiniProgramPage);
