"use strict";
const common_vendor = require("../../common/vendor.js");
const _sfc_main$2 = /* @__PURE__ */ common_vendor.defineComponent({
  __name: "LevelUpEffect",
  props: {
    visible: { type: Boolean, default: false },
    oldLevel: { default: 1 },
    newLevel: { default: 1 },
    levelTitle: { default: "" }
  },
  emits: ["close"],
  setup(__props, { emit }) {
    const props = __props;
    const showContent = common_vendor.ref(false);
    const showLevel = common_vendor.ref(false);
    const showTitle = common_vendor.ref(false);
    const getLevelTitle = (level) => {
      if (props.levelTitle)
        return props.levelTitle;
      const titles = {
        1: "口算新手",
        2: "口算学徒",
        3: "口算能手",
        4: "口算高手",
        5: "口算大师",
        6: "口算宗师",
        7: "口算王者",
        8: "口算传说",
        9: "口算神话",
        10: "口算至尊"
      };
      return titles[level] || `Lv.${level}`;
    };
    const startAnimation = () => {
      setTimeout(() => {
        showContent.value = true;
      }, 300);
      setTimeout(() => {
        showLevel.value = true;
      }, 800);
      setTimeout(() => {
        showTitle.value = true;
      }, 1200);
    };
    const handleClose = () => {
      emit("close");
    };
    common_vendor.watch(() => props.visible, (newVal) => {
      if (newVal) {
        showContent.value = false;
        showLevel.value = false;
        showTitle.value = false;
        startAnimation();
      }
    });
    common_vendor.onMounted(() => {
      if (props.visible) {
        startAnimation();
      }
    });
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: __props.visible
      }, __props.visible ? {
        b: common_vendor.o(handleClose),
        c: common_vendor.f(12, (i, k0, i0) => {
          return {
            a: i,
            b: i
          };
        }),
        d: common_vendor.t(__props.oldLevel),
        e: common_vendor.t(__props.newLevel),
        f: showLevel.value ? 1 : "",
        g: common_vendor.t(getLevelTitle(__props.newLevel)),
        h: showTitle.value ? 1 : "",
        i: common_vendor.o(handleClose),
        j: common_vendor.f(30, (i, k0, i0) => {
          return {
            a: i,
            b: `${i * 0.1}s`
          };
        }),
        k: showContent.value ? 1 : ""
      } : {});
    };
  }
});
const LevelUpEffect = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main$2, [["__scopeId", "data-v-49f6c950"], ["__file", "/Users/zhangyuxiao/private/code/private/oral-star/frontend/src/components/result/LevelUpEffect.vue"]]);
const _sfc_main$1 = /* @__PURE__ */ common_vendor.defineComponent({
  __name: "AchievementUnlock",
  props: {
    visible: { type: Boolean, default: false },
    achievement: { default: null }
  },
  emits: ["close"],
  setup(__props, { emit }) {
    const props = __props;
    const showContent = common_vendor.ref(false);
    const showBadge = common_vendor.ref(false);
    const showInfo = common_vendor.ref(false);
    const startAnimation = () => {
      setTimeout(() => {
        showContent.value = true;
      }, 300);
      setTimeout(() => {
        showBadge.value = true;
      }, 800);
      setTimeout(() => {
        showInfo.value = true;
      }, 1200);
    };
    const handleClose = () => {
      emit("close");
    };
    common_vendor.watch(() => props.visible, (newVal) => {
      if (newVal) {
        showContent.value = false;
        showBadge.value = false;
        showInfo.value = false;
        startAnimation();
      }
    });
    common_vendor.onMounted(() => {
      if (props.visible) {
        startAnimation();
      }
    });
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: __props.visible && __props.achievement
      }, __props.visible && __props.achievement ? {
        b: common_vendor.o(handleClose),
        c: common_vendor.t(__props.achievement.icon),
        d: showBadge.value ? 1 : "",
        e: common_vendor.t(__props.achievement.name),
        f: common_vendor.t(__props.achievement.description),
        g: showInfo.value ? 1 : "",
        h: common_vendor.o(handleClose),
        i: common_vendor.f(20, (i, k0, i0) => {
          return {
            a: i,
            b: i
          };
        }),
        j: showContent.value ? 1 : ""
      } : {});
    };
  }
});
const AchievementUnlock = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main$1, [["__scopeId", "data-v-11ad9d32"], ["__file", "/Users/zhangyuxiao/private/code/private/oral-star/frontend/src/components/result/AchievementUnlock.vue"]]);
const _sfc_main = /* @__PURE__ */ common_vendor.defineComponent({
  __name: "ResultAnimation",
  props: {
    visible: { type: Boolean, default: false },
    totalQuestions: { default: 0 },
    correctCount: { default: 0 },
    wrongCount: { default: 0 },
    accuracy: { default: 0 },
    expGained: { default: 0 },
    timeSpent: { default: 0 },
    streakDays: { default: 0 }
  },
  emits: ["animationComplete"],
  setup(__props, { emit }) {
    const props = __props;
    const showStars = common_vendor.ref(false);
    const showStats = common_vendor.ref(false);
    const showExp = common_vendor.ref(false);
    const animatedExp = common_vendor.ref(0);
    const animatedAccuracy = common_vendor.ref(0);
    const starCount = common_vendor.ref(0);
    const calculateStars = () => {
      if (props.accuracy >= 100)
        return 3;
      if (props.accuracy >= 80)
        return 3;
      if (props.accuracy >= 60)
        return 2;
      if (props.accuracy >= 40)
        return 1;
      return 0;
    };
    const formatTime = (seconds) => {
      const mins = Math.floor(seconds / 60);
      const secs = seconds % 60;
      if (mins > 0) {
        return `${mins}分${secs}秒`;
      }
      return `${secs}秒`;
    };
    const startAnimation = () => {
      starCount.value = calculateStars();
      setTimeout(() => {
        showStars.value = true;
      }, 500);
      setTimeout(() => {
        showStats.value = true;
        animateNumber(animatedAccuracy, props.accuracy, 1e3);
      }, 1e3);
      setTimeout(() => {
        showExp.value = true;
        animateNumber(animatedExp, props.expGained, 800);
      }, 1500);
      setTimeout(() => {
        emit("animationComplete");
      }, 2500);
    };
    const animateNumber = (target, endValue, duration) => {
      const startValue = 0;
      const startTime = Date.now();
      const animate = () => {
        const elapsed = Date.now() - startTime;
        const progress = Math.min(elapsed / duration, 1);
        const easeProgress = 1 - Math.pow(1 - progress, 4);
        target.value = Math.round(startValue + (endValue - startValue) * easeProgress);
        if (progress < 1) {
          requestAnimationFrame(animate);
        }
      };
      requestAnimationFrame(animate);
    };
    common_vendor.watch(() => props.visible, (newVal) => {
      if (newVal) {
        startAnimation();
      }
    });
    common_vendor.onMounted(() => {
      if (props.visible) {
        startAnimation();
      }
    });
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: __props.visible
      }, __props.visible ? common_vendor.e({
        b: common_vendor.f(3, (i, k0, i0) => {
          return {
            a: i,
            b: i <= starCount.value ? 1 : "",
            c: i === 1 ? 1 : "",
            d: i === 2 ? 1 : "",
            e: i === 3 ? 1 : ""
          };
        }),
        c: showStars.value ? 1 : "",
        d: common_vendor.t(__props.totalQuestions),
        e: common_vendor.t(__props.correctCount),
        f: common_vendor.t(__props.wrongCount),
        g: common_vendor.t(animatedAccuracy.value),
        h: common_vendor.t(formatTime(__props.timeSpent)),
        i: common_vendor.t(__props.streakDays),
        j: showStats.value ? 1 : "",
        k: common_vendor.t(animatedExp.value),
        l: showExp.value ? 1 : "",
        m: __props.accuracy === 100 && showStats.value
      }, __props.accuracy === 100 && showStats.value ? {
        n: common_vendor.f(20, (i, k0, i0) => {
          return {
            a: i,
            b: `${i * 0.1}s`
          };
        })
      } : {}) : {});
    };
  }
});
const ResultAnimation = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-1901d2f4"], ["__file", "/Users/zhangyuxiao/private/code/private/oral-star/frontend/src/components/result/ResultAnimation.vue"]]);
exports.AchievementUnlock = AchievementUnlock;
exports.LevelUpEffect = LevelUpEffect;
exports.ResultAnimation = ResultAnimation;
