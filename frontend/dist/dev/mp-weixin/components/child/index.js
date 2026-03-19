"use strict";
const common_vendor = require("../../common/vendor.js");
const __default__ = {
  name: "ChildSwitcher"
};
const _sfc_main$3 = /* @__PURE__ */ common_vendor.defineComponent({
  ...__default__,
  props: {
    childInfo: null,
    onManageChildren: { type: Function }
  },
  emits: ["manageChildren", "openSettings"],
  setup(__props, { emit }) {
    const props = __props;
    const avatarList = [
      "🐱",
      "🐶",
      "🐰",
      "🦊",
      "🐻",
      "🐼",
      "🐨",
      "🐯",
      "🦁",
      "🐮",
      "🐷",
      "🐸"
    ];
    const getAvatar = (avatarId) => {
      return avatarList[(avatarId - 1) % avatarList.length] || "🐱";
    };
    const getGradeText = (grade) => {
      const gradeMap = {
        1: "一年级",
        2: "二年级",
        3: "三年级",
        4: "四年级",
        5: "五年级",
        6: "六年级"
      };
      return gradeMap[grade] || `${grade}年级`;
    };
    const expProgress = common_vendor.computed(() => {
      if (!props.childInfo || props.childInfo.expToNextLevel === 0)
        return 0;
      return Math.round(props.childInfo.exp / props.childInfo.expToNextLevel * 100);
    });
    const handleAvatarClick = () => {
      emit("manageChildren");
    };
    const handleOpenSettings = () => {
      emit("openSettings");
    };
    return (_ctx, _cache) => {
      var _a, _b, _c, _d;
      return {
        a: common_vendor.t(getAvatar(((_a = __props.childInfo) == null ? void 0 : _a.avatarId) || 1)),
        b: common_vendor.t(((_b = __props.childInfo) == null ? void 0 : _b.name) || "未设置"),
        c: common_vendor.t(getGradeText(((_c = __props.childInfo) == null ? void 0 : _c.grade) || 1)),
        d: common_vendor.t(((_d = __props.childInfo) == null ? void 0 : _d.level) || 1),
        e: `${common_vendor.unref(expProgress)}%`,
        f: common_vendor.o(handleAvatarClick),
        g: common_vendor.o(handleOpenSettings)
      };
    };
  }
});
const Component = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main$3, [["__scopeId", "data-v-0a2abef7"], ["__file", "/Users/zhangyuxiao/private/code/private/oral-star/frontend/src/components/child/ChildSwitcher.vue"]]);
const _sfc_main$2 = /* @__PURE__ */ common_vendor.defineComponent({
  __name: "StarPlanet",
  props: {
    name: { default: "" },
    avatarId: { default: 1 },
    level: { default: 1 },
    medals: { default: () => [] }
  },
  setup(__props) {
    const props = __props;
    const avatarUrl = common_vendor.computed(() => {
      return `/static/avatars/avatar_${props.avatarId}.png`;
    });
    const levelTier = common_vendor.computed(() => {
      if (props.level >= 50)
        return 5;
      if (props.level >= 30)
        return 4;
      if (props.level >= 20)
        return 3;
      if (props.level >= 10)
        return 2;
      return 1;
    });
    const displayMedals = common_vendor.computed(() => {
      return props.medals.slice(0, 6);
    });
    function getStarStyle(index) {
      const random = (seed) => {
        const x = Math.sin(seed) * 1e4;
        return x - Math.floor(x);
      };
      return {
        left: `${random(index * 1.1) * 100}%`,
        top: `${random(index * 2.3) * 100}%`,
        animationDelay: `${random(index * 3.7) * 3}s`,
        transform: `scale(${0.5 + random(index * 4.9) * 0.5})`
      };
    }
    function getMedalPosition(index) {
      const total = displayMedals.value.length;
      const angle = index / total * 360 - 90;
      const radius = 140;
      const radian = angle * Math.PI / 180;
      return {
        left: `calc(50% + ${Math.cos(radian) * radius}rpx - 40rpx)`,
        top: `calc(50% + ${Math.sin(radian) * radius}rpx - 40rpx)`
      };
    }
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: common_vendor.f(50, (i, k0, i0) => {
          return {
            a: i,
            b: common_vendor.s(getStarStyle(i))
          };
        }),
        b: common_vendor.n(`level-${common_vendor.unref(levelTier)}`),
        c: common_vendor.n(`level-${common_vendor.unref(levelTier)}`),
        d: common_vendor.unref(avatarUrl),
        e: common_vendor.t(__props.level),
        f: __props.medals.length > 0
      }, __props.medals.length > 0 ? {
        g: common_vendor.f(common_vendor.unref(displayMedals), (medal, index, i0) => {
          return {
            a: medal.icon,
            b: medal.code,
            c: common_vendor.s(getMedalPosition(index))
          };
        })
      } : {}, {
        h: common_vendor.t(__props.name)
      });
    };
  }
});
const StarPlanet = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main$2, [["__scopeId", "data-v-517eb92a"], ["__file", "/Users/zhangyuxiao/private/code/private/oral-star/frontend/src/components/child/StarPlanet.vue"]]);
const _sfc_main$1 = /* @__PURE__ */ common_vendor.defineComponent({
  __name: "TodayTask",
  props: {
    completed: { default: 0 },
    target: { default: 10 },
    isTargetReached: { type: Boolean, default: false }
  },
  emits: ["start"],
  setup(__props, { emit }) {
    const props = __props;
    const progressPercent = common_vendor.computed(() => {
      if (props.target <= 0)
        return 0;
      return Math.min(props.completed / props.target * 100, 100);
    });
    function handleStartPractice() {
      emit("start");
    }
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: __props.isTargetReached
      }, __props.isTargetReached ? {} : {}, {
        b: common_vendor.t(__props.completed),
        c: common_vendor.t(__props.target),
        d: common_vendor.unref(progressPercent) + "%",
        e: __props.isTargetReached ? 1 : "",
        f: common_vendor.t(__props.isTargetReached ? "🎉" : "🚀"),
        g: common_vendor.t(__props.isTargetReached ? "继续挑战" : "开始今日练习"),
        h: __props.isTargetReached ? 1 : "",
        i: common_vendor.o(handleStartPractice)
      });
    };
  }
});
const TodayTask = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main$1, [["__scopeId", "data-v-756e132f"], ["__file", "/Users/zhangyuxiao/private/code/private/oral-star/frontend/src/components/child/TodayTask.vue"]]);
const _sfc_main = /* @__PURE__ */ common_vendor.defineComponent({
  __name: "StatsCard",
  props: {
    streakDays: { default: 0 },
    totalCorrect: { default: 0 },
    level: { default: 1 },
    exp: { default: 0 },
    expToNextLevel: { default: 100 }
  },
  setup(__props) {
    const props = __props;
    const expPercent = common_vendor.computed(() => {
      if (props.expToNextLevel <= 0)
        return 0;
      return Math.min(props.exp / props.expToNextLevel * 100, 100);
    });
    return (_ctx, _cache) => {
      return {
        a: common_vendor.t(__props.streakDays),
        b: common_vendor.t(__props.totalCorrect),
        c: common_vendor.t(__props.level),
        d: common_vendor.unref(expPercent) + "%",
        e: common_vendor.t(__props.exp),
        f: common_vendor.t(__props.expToNextLevel)
      };
    };
  }
});
const StatsCard = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-090dbd5a"], ["__file", "/Users/zhangyuxiao/private/code/private/oral-star/frontend/src/components/child/StatsCard.vue"]]);
exports.Component = Component;
exports.StarPlanet = StarPlanet;
exports.StatsCard = StatsCard;
exports.TodayTask = TodayTask;
