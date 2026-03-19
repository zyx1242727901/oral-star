"use strict";
const common_vendor = require("../common/vendor.js");
const useAppStore = common_vendor.defineStore("app", () => {
  const isAppShow = common_vendor.ref(true);
  const userInfo = common_vendor.ref(null);
  const isInitialized = common_vendor.ref(false);
  function initApp() {
    if (isInitialized.value)
      return;
    isInitialized.value = true;
    console.log("App initialized");
  }
  function setAppShow(show) {
    isAppShow.value = show;
  }
  function setUserInfo(info) {
    userInfo.value = info;
    if (info) {
      try {
        common_vendor.index.setStorageSync("userInfo", info);
      } catch (e) {
        console.error("保存用户信息失败", e);
      }
    }
  }
  function clearUserInfo() {
    userInfo.value = null;
    try {
      common_vendor.index.removeStorageSync("userInfo");
    } catch (e) {
      console.error("清除用户信息失败", e);
    }
  }
  return {
    isAppShow,
    userInfo,
    isInitialized,
    initApp,
    setAppShow,
    setUserInfo,
    clearUserInfo
  };
});
exports.useAppStore = useAppStore;
