"use strict";
const common_vendor = require("../common/vendor.js");
const api_child = require("../api/child.js");
const useChildStore = common_vendor.defineStore("child", () => {
  const children = common_vendor.ref([]);
  const currentChild = common_vendor.ref(null);
  async function fetchChildren() {
    const list = await api_child.getChildren();
    children.value = list;
  }
  async function fetchCurrentChild() {
    const childId = common_vendor.index.getStorageSync("currentChildId");
    if (childId) {
      const child = await api_child.getChildDetail(childId);
      currentChild.value = child;
    }
  }
  async function createChild(data) {
    const child = await api_child.createChild(data);
    children.value.push(child);
    return child;
  }
  async function updateChild(childId, data) {
    var _a;
    const child = await api_child.updateChild(childId, data);
    const index = children.value.findIndex((c) => c.id === childId);
    if (index !== -1) {
      children.value[index] = child;
    }
    if (((_a = currentChild.value) == null ? void 0 : _a.id) === childId) {
      currentChild.value = child;
    }
  }
  async function deleteChild(childId) {
    var _a;
    await api_child.deleteChild(childId);
    children.value = children.value.filter((c) => c.id !== childId);
    if (((_a = currentChild.value) == null ? void 0 : _a.id) === childId) {
      currentChild.value = null;
      common_vendor.index.removeStorageSync("currentChildId");
    }
  }
  async function switchCurrentChild(childId) {
    await api_child.switchChild(childId);
    const child = children.value.find((c) => c.id === childId);
    if (child) {
      currentChild.value = child;
      common_vendor.index.setStorageSync("currentChildId", childId);
    }
  }
  function setCurrentChildLocal(child) {
    currentChild.value = child;
    common_vendor.index.setStorageSync("currentChildId", child.id);
  }
  return {
    children,
    currentChild,
    fetchChildren,
    fetchCurrentChild,
    createChild,
    updateChild,
    deleteChild,
    switchCurrentChild,
    setCurrentChildLocal
  };
});
exports.useChildStore = useChildStore;
