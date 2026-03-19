"use strict";
const common_vendor = require("../../common/vendor.js");
const components_result_index = require("../../components/result/index.js");
const api_practice = require("../../api/practice.js");
require("../../api/request.js");
if (!Math) {
  (common_vendor.unref(components_result_index.ResultAnimation) + common_vendor.unref(components_result_index.LevelUpEffect) + common_vendor.unref(components_result_index.AchievementUnlock))();
}
const _sfc_defineComponent = /* @__PURE__ */ common_vendor.defineComponent({
  __name: "index",
  setup(__props) {
    const loading = common_vendor.ref(true);
    const error = common_vendor.ref("");
    const sessionId = common_vendor.ref("");
    const practiceResult = common_vendor.ref(null);
    const showAnimation = common_vendor.ref(false);
    const animationComplete = common_vendor.ref(false);
    const showLevelUp = common_vendor.ref(false);
    const showAchievement = common_vendor.ref(false);
    const levelUpInfo = common_vendor.ref({
      oldLevel: 0,
      newLevel: 0,
      levelTitle: ""
    });
    const unlockedAchievement = common_vendor.ref(null);
    const totalQuestions = common_vendor.computed(() => {
      var _a;
      return ((_a = practiceResult.value) == null ? void 0 : _a.totalCount) || 0;
    });
    const correctCount = common_vendor.computed(() => {
      var _a;
      return ((_a = practiceResult.value) == null ? void 0 : _a.correctCount) || 0;
    });
    const wrongCount = common_vendor.computed(() => {
      var _a;
      return ((_a = practiceResult.value) == null ? void 0 : _a.wrongCount) || 0;
    });
    const accuracy = common_vendor.computed(() => {
      var _a;
      return ((_a = practiceResult.value) == null ? void 0 : _a.accuracy) || 0;
    });
    const duration = common_vendor.computed(() => {
      var _a;
      return ((_a = practiceResult.value) == null ? void 0 : _a.duration) || 0;
    });
    const hasWrongQuestions = common_vendor.computed(() => wrongCount.value > 0);
    const isPerfect = common_vendor.computed(() => accuracy.value === 100 && totalQuestions.value > 0);
    const expGained = common_vendor.computed(() => {
      const baseExp = correctCount.value * 10;
      const bonusExp = isPerfect.value ? 50 : 0;
      return baseExp + bonusExp;
    });
    const streakDays = common_vendor.ref(1);
    const fetchPracticeResult = async () => {
      try {
        loading.value = true;
        error.value = "";
        const pages = getCurrentPages();
        const currentPage = pages[pages.length - 1];
        const options = (currentPage == null ? void 0 : currentPage.options) || {};
        sessionId.value = options.sessionId || "";
        if (!sessionId.value) {
          error.value = "缺少练习会话ID";
          return;
        }
        const result = await api_practice.getPracticeResult(sessionId.value);
        practiceResult.value = result;
        setTimeout(() => {
          showAnimation.value = true;
        }, 300);
        checkLevelUp();
        checkAchievements();
      } catch (err) {
        console.error("获取练习结果失败:", err);
        error.value = err.message || "获取练习结果失败";
      } finally {
        loading.value = false;
      }
    };
    const checkLevelUp = () => {
      levelUpInfo.value = {
        oldLevel: 0,
        newLevel: 0,
        levelTitle: ""
      };
    };
    const checkAchievements = () => {
      if (isPerfect.value) {
        unlockedAchievement.value = {
          code: "perfect_score",
          name: "完美通关",
          icon: "🏆",
          description: "在一次练习中答对所有题目"
        };
      } else {
        unlockedAchievement.value = null;
      }
    };
    const handleAnimationComplete = () => {
      animationComplete.value = true;
      if (levelUpInfo.value.newLevel > levelUpInfo.value.oldLevel) {
        setTimeout(() => {
          showLevelUp.value = true;
        }, 500);
      }
    };
    const handleLevelUpClose = () => {
      showLevelUp.value = false;
      if (unlockedAchievement.value) {
        setTimeout(() => {
          showAchievement.value = true;
        }, 300);
      }
    };
    const handleAchievementClose = () => {
      showAchievement.value = false;
    };
    const handlePlayAgain = () => {
      common_vendor.index.navigateTo({
        url: "/pages/practice-settings/index"
      });
    };
    const handleViewWrong = () => {
      common_vendor.index.navigateTo({
        url: `/pages/wrong-questions/index?sessionId=${sessionId.value}`
      });
    };
    const handleShare = () => {
      common_vendor.index.showShareMenu({
        withShareTicket: true,
        menus: ["shareAppMessage", "shareTimeline"]
      });
    };
    const handleGoHome = () => {
      common_vendor.index.switchTab({
        url: "/pages/home/index"
      });
    };
    common_vendor.onMounted(() => {
      fetchPracticeResult();
    });
    onShareAppMessage(() => {
      return {
        title: `我在口算练习中答对了${correctCount.value}/${totalQuestions.value}题，正确率${accuracy.value}%！`,
        path: "/pages/home/index"
      };
    });
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: loading.value
      }, loading.value ? {} : error.value ? {
        c: common_vendor.t(error.value),
        d: common_vendor.o(fetchPracticeResult)
      } : common_vendor.e({
        e: common_vendor.o(handleAnimationComplete),
        f: common_vendor.p({
          visible: showAnimation.value,
          ["total-questions"]: common_vendor.unref(totalQuestions),
          ["correct-count"]: common_vendor.unref(correctCount),
          ["wrong-count"]: common_vendor.unref(wrongCount),
          accuracy: common_vendor.unref(accuracy),
          ["exp-gained"]: common_vendor.unref(expGained),
          ["time-spent"]: common_vendor.unref(duration),
          ["streak-days"]: streakDays.value
        }),
        g: common_vendor.o(handlePlayAgain),
        h: common_vendor.unref(hasWrongQuestions)
      }, common_vendor.unref(hasWrongQuestions) ? {
        i: common_vendor.o(handleViewWrong)
      } : {}, {
        j: common_vendor.o(handleShare),
        k: common_vendor.o(handleGoHome),
        l: animationComplete.value ? 1 : ""
      }), {
        b: error.value,
        m: common_vendor.o(handleLevelUpClose),
        n: common_vendor.p({
          visible: showLevelUp.value,
          ["old-level"]: levelUpInfo.value.oldLevel,
          ["new-level"]: levelUpInfo.value.newLevel,
          ["level-title"]: levelUpInfo.value.levelTitle
        }),
        o: common_vendor.o(handleAchievementClose),
        p: common_vendor.p({
          visible: showAchievement.value,
          achievement: unlockedAchievement.value
        })
      });
    };
  }
});
_sfc_defineComponent.__runtimeHooks = 2;
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_defineComponent, [["__scopeId", "data-v-8fa7591f"], ["__file", "/Users/zhangyuxiao/private/code/private/oral-star/frontend/src/pages/result/index.vue"]]);
wx.createPage(MiniProgramPage);
