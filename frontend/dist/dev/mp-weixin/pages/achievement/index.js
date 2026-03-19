"use strict";
const common_vendor = require("../../common/vendor.js");
const components_achievement_index = require("../../components/achievement/index.js");
const api_achievement = require("../../api/achievement.js");
require("../../api/request.js");
if (!Math) {
  (common_vendor.unref(components_achievement_index.AchievementGrid) + common_vendor.unref(components_achievement_index.AchievementDetail))();
}
const _sfc_main = /* @__PURE__ */ common_vendor.defineComponent({
  __name: "index",
  setup(__props) {
    const loading = common_vendor.ref(true);
    const error = common_vendor.ref("");
    const achievements = common_vendor.ref([]);
    const progressList = common_vendor.ref([]);
    const showDetail = common_vendor.ref(false);
    const selectedAchievement = common_vendor.ref(null);
    const selectedProgress = common_vendor.ref(null);
    const currentChildId = common_vendor.computed(() => {
      const childId = common_vendor.index.getStorageSync("currentChildId");
      return childId || 1;
    });
    const stats = common_vendor.computed(() => {
      const total = achievements.value.length;
      const unlocked = progressList.value.filter((p) => p.isCompleted).length;
      const latestUnlock = progressList.value.filter((p) => p.isCompleted && p.completedTime).sort((a, b) => new Date(b.completedTime).getTime() - new Date(a.completedTime).getTime())[0];
      const nextAchievement = achievements.value.map((a) => {
        const progress = progressList.value.find((p) => p.achievementId === a.id);
        if (progress == null ? void 0 : progress.isCompleted)
          return null;
        return {
          achievement: a,
          progress,
          percent: progress ? progress.current / progress.target * 100 : 0
        };
      }).filter((item) => item !== null).sort((a, b) => b.percent - a.percent)[0];
      return {
        total,
        unlocked,
        latestUnlock: latestUnlock ? achievements.value.find((a) => a.id === latestUnlock.achievementId) : null,
        nextAchievement: (nextAchievement == null ? void 0 : nextAchievement.achievement) || null,
        nextProgress: (nextAchievement == null ? void 0 : nextAchievement.progress) || null
      };
    });
    const fetchAchievements = async () => {
      try {
        loading.value = true;
        error.value = "";
        const [achievementList, progressData] = await Promise.all([
          api_achievement.getAchievements(currentChildId.value),
          api_achievement.getAchievementProgress(currentChildId.value)
        ]);
        achievements.value = achievementList;
        progressList.value = progressData;
      } catch (err) {
        console.error("获取成就数据失败:", err);
        error.value = err.message || "获取成就数据失败";
      } finally {
        loading.value = false;
      }
    };
    const handleSelectAchievement = (achievement, progress) => {
      selectedAchievement.value = achievement;
      selectedProgress.value = progress;
      showDetail.value = true;
    };
    const handleCloseDetail = () => {
      showDetail.value = false;
      selectedAchievement.value = null;
      selectedProgress.value = null;
    };
    const handleClaimReward = async (achievementId) => {
      var _a;
      try {
        await api_achievement.claimAchievementReward(achievementId);
        const progressIndex = progressList.value.findIndex((p) => p.achievementId === achievementId);
        if (progressIndex !== -1) {
          progressList.value[progressIndex].isClaimed = true;
        }
        if (((_a = selectedProgress.value) == null ? void 0 : _a.achievementId) === achievementId) {
          selectedProgress.value = { ...selectedProgress.value, isClaimed: true };
        }
        common_vendor.index.showToast({
          title: "领取成功",
          icon: "success"
        });
      } catch (err) {
        console.error("领取奖励失败:", err);
        common_vendor.index.showToast({
          title: err.message || "领取失败",
          icon: "none"
        });
      }
    };
    const handleBack = () => {
      common_vendor.index.navigateBack();
    };
    const handleRefresh = () => {
      fetchAchievements();
    };
    common_vendor.onMounted(() => {
      fetchAchievements();
    });
    return (_ctx, _cache) => {
      var _a;
      return common_vendor.e({
        a: common_vendor.o(handleBack),
        b: common_vendor.o(handleRefresh),
        c: error.value
      }, error.value ? {
        d: common_vendor.t(error.value),
        e: common_vendor.o(fetchAchievements)
      } : common_vendor.e({
        f: common_vendor.t(common_vendor.unref(stats).unlocked),
        g: common_vendor.t(common_vendor.unref(stats).total),
        h: common_vendor.unref(stats).latestUnlock
      }, common_vendor.unref(stats).latestUnlock ? {
        i: common_vendor.t(common_vendor.unref(stats).latestUnlock.icon || "🏅"),
        j: common_vendor.t(common_vendor.unref(stats).latestUnlock.title)
      } : {}, {
        k: common_vendor.unref(stats).nextAchievement && !loading.value
      }, common_vendor.unref(stats).nextAchievement && !loading.value ? {
        l: common_vendor.t(common_vendor.unref(stats).nextAchievement.icon || "🎯"),
        m: common_vendor.t(common_vendor.unref(stats).nextAchievement.title),
        n: common_vendor.unref(stats).nextProgress ? Math.min(100, common_vendor.unref(stats).nextProgress.current / common_vendor.unref(stats).nextAchievement.target * 100) + "%" : "0%",
        o: common_vendor.t(((_a = common_vendor.unref(stats).nextProgress) == null ? void 0 : _a.current) || 0),
        p: common_vendor.t(common_vendor.unref(stats).nextAchievement.target)
      } : {}, {
        q: common_vendor.o(handleSelectAchievement),
        r: common_vendor.p({
          achievements: achievements.value,
          ["progress-list"]: progressList.value,
          loading: loading.value
        })
      }), {
        s: common_vendor.o(handleCloseDetail),
        t: common_vendor.o(handleClaimReward),
        v: common_vendor.p({
          visible: showDetail.value,
          achievement: selectedAchievement.value,
          progress: selectedProgress.value
        })
      });
    };
  }
});
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-6ea57778"], ["__file", "/Users/zhangyuxiao/private/code/private/oral-star/frontend/src/pages/achievement/index.vue"]]);
wx.createPage(MiniProgramPage);
