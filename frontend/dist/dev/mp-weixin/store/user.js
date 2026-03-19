"use strict";
const common_vendor = require("../common/vendor.js");
const api_user = require("../api/user.js");
const useUserStore = common_vendor.defineStore("user", () => {
  const userInfo = common_vendor.ref(null);
  const token = common_vendor.ref("");
  const isLoggedIn = common_vendor.computed(() => !!token.value);
  async function login(data) {
    const response = await api_user.login(data);
    token.value = response.token;
    userInfo.value = response.user;
    common_vendor.index.setStorageSync("token", response.token);
    common_vendor.index.setStorageSync("userInfo", response.user);
  }
  async function fetchUserInfo() {
    const info = await api_user.getUserInfo();
    userInfo.value = info;
    common_vendor.index.setStorageSync("userInfo", info);
  }
  async function updateUserInfo(data) {
    const info = await api_user.updateUserInfo(data);
    userInfo.value = info;
    common_vendor.index.setStorageSync("userInfo", info);
  }
  async function logout() {
    await api_user.logout();
    token.value = "";
    userInfo.value = null;
    common_vendor.index.removeStorageSync("token");
    common_vendor.index.removeStorageSync("userInfo");
  }
  function restoreFromStorage() {
    const savedToken = common_vendor.index.getStorageSync("token");
    const savedUserInfo = common_vendor.index.getStorageSync("userInfo");
    if (savedToken) {
      token.value = savedToken;
    }
    if (savedUserInfo) {
      userInfo.value = savedUserInfo;
    }
  }
  return {
    userInfo,
    token,
    isLoggedIn,
    login,
    fetchUserInfo,
    updateUserInfo,
    logout,
    restoreFromStorage
  };
});
exports.useUserStore = useUserStore;
