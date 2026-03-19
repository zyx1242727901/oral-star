"use strict";
const common_vendor = require("../../common/vendor.js");
const components_settings_index = require("../../components/settings/index.js");
const api_child = require("../../api/child.js");
require("../../api/request.js");
if (!Math) {
  (common_vendor.unref(components_settings_index.QuestionTypeSelector) + common_vendor.unref(components_settings_index.DifficultySelector) + common_vendor.unref(components_settings_index.DailyTargetSlider))();
}
const _sfc_main = /* @__PURE__ */ common_vendor.defineComponent({
  __name: "index",
  setup(__props) {
    const isVip = common_vendor.ref(false);
    const currentChildId = common_vendor.ref(1);
    const currentGrade = common_vendor.ref(1);
    const settings = common_vendor.reactive({
      // 题型设置
      operations: ["add", "sub"],
      // 难度模式
      difficultyMode: "auto",
      // 手动难度等级
      difficultyLevel: "grade1",
      // 每日目标
      dailyTarget: 30,
      // 答题倒计时
      enableTimer: true,
      // 音效
      enableSound: true,
      // 震动反馈
      enableVibration: true
    });
    const originalSettings = common_vendor.ref(null);
    const saving = common_vendor.ref(false);
    const loadSettings = () => {
      try {
        const userInfo = common_vendor.index.getStorageSync("userInfo");
        const childId = common_vendor.index.getStorageSync("currentChildId");
        const childInfo = common_vendor.index.getStorageSync("currentChildInfo");
        const savedSettings = common_vendor.index.getStorageSync("practiceSettings");
        if (userInfo) {
          isVip.value = userInfo.isVip || false;
        }
        if (childId) {
          currentChildId.value = childId;
        }
        if (childInfo) {
          currentGrade.value = childInfo.grade || 1;
        }
        if (savedSettings) {
          Object.assign(settings, savedSettings);
        }
        originalSettings.value = JSON.parse(JSON.stringify(settings));
      } catch (err) {
        console.error("加载设置失败:", err);
      }
    };
    const saveSettings = async () => {
      if (settings.operations.length === 0) {
        common_vendor.index.showToast({
          title: "请至少选择一种题型",
          icon: "none"
        });
        return;
      }
      saving.value = true;
      try {
        common_vendor.index.setStorageSync("practiceSettings", settings);
        await api_child.updateChild(currentChildId.value, {
          // 这里可以添加需要同步的字段
        });
        originalSettings.value = JSON.parse(JSON.stringify(settings));
        common_vendor.index.showToast({
          title: "保存成功",
          icon: "success"
        });
      } catch (err) {
        console.error("保存设置失败:", err);
        if (originalSettings.value) {
          Object.assign(settings, originalSettings.value);
        }
        common_vendor.index.showToast({
          title: "保存失败",
          icon: "none"
        });
      } finally {
        saving.value = false;
      }
    };
    const toggleSwitch = (key) => {
      settings[key] = !settings[key];
      saveSettings();
    };
    const handleUpgrade = () => {
      common_vendor.index.navigateTo({
        url: "/pages/vip/index"
      });
    };
    const handleBack = () => {
      common_vendor.index.navigateBack();
    };
    common_vendor.watch(
      () => [
        settings.operations,
        settings.difficultyMode,
        settings.difficultyLevel,
        settings.dailyTarget
      ],
      () => {
        const timer = setTimeout(() => {
          saveSettings();
        }, 500);
        return () => clearTimeout(timer);
      },
      { deep: true }
    );
    common_vendor.onMounted(() => {
      loadSettings();
    });
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: common_vendor.o(handleBack),
        b: saving.value
      }, saving.value ? {} : {}, {
        c: common_vendor.o(handleUpgrade),
        d: common_vendor.o(($event) => settings.operations = $event),
        e: common_vendor.p({
          grade: currentGrade.value,
          ["is-vip"]: isVip.value,
          modelValue: settings.operations
        }),
        f: common_vendor.o(($event) => settings.difficultyMode = $event),
        g: common_vendor.o(($event) => settings.difficultyLevel = $event),
        h: common_vendor.p({
          mode: settings.difficultyMode,
          level: settings.difficultyLevel,
          grade: currentGrade.value
        }),
        i: common_vendor.o(($event) => settings.dailyTarget = $event),
        j: common_vendor.p({
          min: 10,
          max: 100,
          step: 5,
          modelValue: settings.dailyTarget
        }),
        k: settings.enableTimer,
        l: common_vendor.o(($event) => toggleSwitch("enableTimer")),
        m: common_vendor.o(($event) => toggleSwitch("enableTimer")),
        n: settings.enableSound,
        o: common_vendor.o(($event) => toggleSwitch("enableSound")),
        p: common_vendor.o(($event) => toggleSwitch("enableSound")),
        q: settings.enableVibration,
        r: common_vendor.o(($event) => toggleSwitch("enableVibration")),
        s: common_vendor.o(($event) => toggleSwitch("enableVibration")),
        t: !isVip.value
      }, !isVip.value ? {} : {}, {
        v: common_vendor.o(handleUpgrade)
      });
    };
  }
});
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-b4180827"], ["__file", "/Users/zhangyuxiao/private/code/private/oral-star/frontend/src/pages/settings/index.vue"]]);
wx.createPage(MiniProgramPage);
