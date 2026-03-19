"use strict";
const common_vendor = require("../../common/vendor.js");
const _sfc_main$1 = /* @__PURE__ */ common_vendor.defineComponent({
  __name: "AchievementGrid",
  props: {
    achievements: null,
    progressList: null,
    loading: { type: Boolean, default: false }
  },
  emits: ["select"],
  setup(__props, { emit }) {
    const props = __props;
    const achievementItems = common_vendor.computed(() => {
      return props.achievements.map((achievement) => {
        const progress = props.progressList.find((p) => p.achievementId === achievement.id);
        return {
          achievement,
          progress: progress || null,
          isUnlocked: (progress == null ? void 0 : progress.isCompleted) || false,
          progressPercent: progress ? Math.min(100, Math.round(progress.current / progress.target * 100)) : 0
        };
      });
    });
    const stats = common_vendor.computed(() => {
      const total = props.achievements.length;
      const unlocked = achievementItems.value.filter((item) => item.isUnlocked).length;
      return { total, unlocked };
    });
    const getAchievementIcon = (achievement, isUnlocked) => {
      if (achievement.icon) {
        return achievement.icon;
      }
      const iconMap = {
        "practice_count": "📚",
        "correct_count": "✅",
        "streak_days": "🔥",
        "accuracy": "🎯",
        "speed": "⚡",
        "master_difficulty": "🏆",
        "complete_all": "👑"
      };
      return iconMap[achievement.type] || "🏅";
    };
    const formatCompletedTime = (time) => {
      if (!time)
        return "";
      const date = new Date(time);
      return `${date.getMonth() + 1}月${date.getDate()}日`;
    };
    const handleSelect = (item) => {
      emit("select", item.achievement, item.progress);
    };
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: common_vendor.t(common_vendor.unref(stats).unlocked),
        b: common_vendor.t(common_vendor.unref(stats).total),
        c: __props.loading
      }, __props.loading ? {
        d: common_vendor.f(12, (i, k0, i0) => {
          return {
            a: i
          };
        })
      } : {
        e: common_vendor.f(common_vendor.unref(achievementItems), (item, k0, i0) => {
          var _a, _b;
          return common_vendor.e({
            a: common_vendor.t(getAchievementIcon(item.achievement, item.isUnlocked)),
            b: !item.isUnlocked
          }, !item.isUnlocked ? {} : {}, {
            c: !item.isUnlocked && item.progressPercent > 0
          }, !item.isUnlocked && item.progressPercent > 0 ? {
            d: item.progressPercent + "%"
          } : {}, {
            e: common_vendor.t(item.achievement.title),
            f: item.isUnlocked
          }, item.isUnlocked ? {
            g: common_vendor.t(formatCompletedTime((_a = item.progress) == null ? void 0 : _a.completedTime))
          } : {
            h: common_vendor.t(((_b = item.progress) == null ? void 0 : _b.current) || 0),
            i: common_vendor.t(item.achievement.target)
          }, {
            j: item.achievement.id,
            k: item.isUnlocked ? 1 : "",
            l: !item.isUnlocked ? 1 : "",
            m: common_vendor.o(($event) => handleSelect(item), item.achievement.id)
          });
        }),
        f: common_vendor.f(Math.max(0, 12 - common_vendor.unref(achievementItems).length), (i, k0, i0) => {
          return {
            a: "empty-" + i
          };
        })
      });
    };
  }
});
const AchievementGrid = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main$1, [["__scopeId", "data-v-8bb9b488"], ["__file", "/Users/zhangyuxiao/private/code/private/oral-star/frontend/src/components/achievement/AchievementGrid.vue"]]);
const _sfc_main = /* @__PURE__ */ common_vendor.defineComponent({
  __name: "AchievementDetail",
  props: {
    visible: { type: Boolean },
    achievement: null,
    progress: null
  },
  emits: ["close", "claim"],
  setup(__props, { emit }) {
    const props = __props;
    const isUnlocked = common_vendor.computed(() => {
      var _a;
      return ((_a = props.progress) == null ? void 0 : _a.isCompleted) || false;
    });
    const canClaim = common_vendor.computed(() => {
      var _a;
      return isUnlocked.value && !((_a = props.progress) == null ? void 0 : _a.isClaimed);
    });
    const progressPercent = common_vendor.computed(() => {
      if (!props.progress || !props.achievement)
        return 0;
      return Math.min(100, Math.round(props.progress.current / props.achievement.target * 100));
    });
    const achievementIcon = common_vendor.computed(() => {
      if (!props.achievement)
        return "🏅";
      if (props.achievement.icon)
        return props.achievement.icon;
      const iconMap = {
        "practice_count": "📚",
        "correct_count": "✅",
        "streak_days": "🔥",
        "accuracy": "🎯",
        "speed": "⚡",
        "master_difficulty": "🏆",
        "complete_all": "👑"
      };
      return iconMap[props.achievement.type] || "🏅";
    });
    const formattedCompletedTime = common_vendor.computed(() => {
      var _a;
      if (!((_a = props.progress) == null ? void 0 : _a.completedTime))
        return "";
      const date = new Date(props.progress.completedTime);
      return `${date.getFullYear()}年${date.getMonth() + 1}月${date.getDate()}日`;
    });
    const unlockCondition = common_vendor.computed(() => {
      if (!props.achievement)
        return "";
      const typeDescMap = {
        "practice_count": "完成练习",
        "correct_count": "答对题目",
        "streak_days": "连续打卡",
        "accuracy": "正确率达到",
        "speed": "答题速度达到",
        "master_difficulty": "掌握难度",
        "complete_all": "完成所有成就"
      };
      const desc = typeDescMap[props.achievement.type] || "完成目标";
      return `${desc} ${props.achievement.target}`;
    });
    const handleClose = () => {
      emit("close");
    };
    const handleClaim = () => {
      if (props.achievement && canClaim.value) {
        emit("claim", props.achievement.id);
      }
    };
    const stopPropagation = (e) => {
      e.stopPropagation();
    };
    return (_ctx, _cache) => {
      var _a, _b, _c;
      return common_vendor.e({
        a: __props.visible && __props.achievement
      }, __props.visible && __props.achievement ? common_vendor.e({
        b: common_vendor.o(handleClose),
        c: common_vendor.unref(isUnlocked)
      }, common_vendor.unref(isUnlocked) ? {} : {}, {
        d: common_vendor.t(common_vendor.unref(achievementIcon)),
        e: !common_vendor.unref(isUnlocked)
      }, !common_vendor.unref(isUnlocked) ? {} : {}, {
        f: common_vendor.unref(isUnlocked) ? 1 : "",
        g: common_vendor.t(__props.achievement.title),
        h: common_vendor.t(__props.achievement.description),
        i: common_vendor.unref(isUnlocked)
      }, common_vendor.unref(isUnlocked) ? {
        j: common_vendor.t(common_vendor.unref(formattedCompletedTime))
      } : {
        k: common_vendor.t(common_vendor.unref(unlockCondition)),
        l: common_vendor.unref(progressPercent) + "%",
        m: common_vendor.t(((_a = __props.progress) == null ? void 0 : _a.current) || 0),
        n: common_vendor.t(__props.achievement.target)
      }, {
        o: __props.achievement.reward
      }, __props.achievement.reward ? {
        p: common_vendor.t(__props.achievement.reward)
      } : {}, {
        q: common_vendor.unref(canClaim)
      }, common_vendor.unref(canClaim) ? {
        r: common_vendor.o(handleClaim)
      } : common_vendor.unref(isUnlocked) && ((_b = __props.progress) == null ? void 0 : _b.isClaimed) ? {} : {
        t: common_vendor.o(handleClose)
      }, {
        s: common_vendor.unref(isUnlocked) && ((_c = __props.progress) == null ? void 0 : _c.isClaimed),
        v: common_vendor.o(stopPropagation),
        w: common_vendor.o(handleClose)
      }) : {});
    };
  }
});
const AchievementDetail = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-f226e1f6"], ["__file", "/Users/zhangyuxiao/private/code/private/oral-star/frontend/src/components/achievement/AchievementDetail.vue"]]);
exports.AchievementDetail = AchievementDetail;
exports.AchievementGrid = AchievementGrid;
