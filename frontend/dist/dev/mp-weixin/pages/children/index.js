"use strict";
const common_vendor = require("../../common/vendor.js");
const api_child = require("../../api/child.js");
const types_child = require("../../types/child.js");
require("../../api/request.js");
const _sfc_main = /* @__PURE__ */ common_vendor.defineComponent({
  __name: "index",
  setup(__props) {
    const maxChildren = 3;
    const loading = common_vendor.ref(false);
    const error = common_vendor.ref("");
    const children = common_vendor.ref([]);
    const gradeOptions = types_child.GRADE_OPTIONS;
    const avatarOptions = types_child.AVATAR_OPTIONS;
    const goalOptions = [10, 20, 30, 50, 100];
    const editModal = common_vendor.reactive({
      show: false,
      isNew: false,
      childId: 0
    });
    const editForm = common_vendor.reactive({
      name: "",
      avatar: "👦",
      grade: 1,
      dailyGoal: 20
    });
    const deleteConfirm = common_vendor.reactive({
      show: false,
      childId: 0
    });
    const getGradeLabel = (grade) => {
      if (!grade)
        return "未设置";
      const option = gradeOptions.find((g) => g.value === grade);
      return option ? option.label : "未设置";
    };
    const loadChildren = async () => {
      loading.value = true;
      error.value = "";
      try {
        const list = await api_child.getChildren();
        children.value = list;
      } catch (err) {
        console.error("加载孩子列表失败:", err);
        error.value = err.message || "加载失败，请重试";
      } finally {
        loading.value = false;
      }
    };
    const handleSwitch = async (child) => {
      if (child.isFrozen) {
        handleUpgrade();
        return;
      }
      try {
        await api_child.switchChild(child.id);
        children.value.forEach((c) => {
          c.isActive = c.id === child.id;
        });
        common_vendor.index.setStorageSync("currentChildId", child.id);
        common_vendor.index.showToast({
          title: `已切换到${child.name}`,
          icon: "success"
        });
      } catch (err) {
        console.error("切换孩子失败:", err);
        common_vendor.index.showToast({
          title: err.message || "切换失败，请重试",
          icon: "none"
        });
      }
    };
    const handleUpgrade = () => {
      common_vendor.index.navigateTo({
        url: "/pages/vip/index"
      });
    };
    const handleEdit = (child) => {
      editModal.show = true;
      editModal.isNew = false;
      editModal.childId = child.id;
      editForm.name = child.name;
      editForm.avatar = child.avatar || "👦";
      editForm.grade = child.grade || 1;
      editForm.dailyGoal = child.dailyGoal || 20;
    };
    const handleAdd = () => {
      editModal.show = true;
      editModal.isNew = true;
      editModal.childId = 0;
      editForm.name = "";
      editForm.avatar = "👦";
      editForm.grade = 1;
      editForm.dailyGoal = 20;
    };
    const closeEditModal = () => {
      editModal.show = false;
    };
    const handleSave = async () => {
      if (!editForm.name.trim()) {
        common_vendor.index.showToast({
          title: "请输入孩子姓名",
          icon: "none"
        });
        return;
      }
      try {
        if (editModal.isNew) {
          const data = {
            name: editForm.name.trim(),
            avatar: editForm.avatar,
            grade: editForm.grade,
            dailyGoal: editForm.dailyGoal
          };
          await api_child.createChild(data);
          common_vendor.index.showToast({
            title: "添加成功",
            icon: "success"
          });
        } else {
          const data = {
            name: editForm.name.trim(),
            avatar: editForm.avatar,
            grade: editForm.grade,
            dailyGoal: editForm.dailyGoal
          };
          await api_child.updateChild(editModal.childId, data);
          common_vendor.index.showToast({
            title: "保存成功",
            icon: "success"
          });
        }
        closeEditModal();
        loadChildren();
      } catch (err) {
        console.error("保存失败:", err);
        common_vendor.index.showToast({
          title: err.message || "保存失败，请重试",
          icon: "none"
        });
      }
    };
    const handleDelete = () => {
      deleteConfirm.show = true;
      deleteConfirm.childId = editModal.childId;
    };
    const confirmDelete = async () => {
      try {
        await api_child.deleteChild(deleteConfirm.childId);
        common_vendor.index.showToast({
          title: "删除成功",
          icon: "success"
        });
        deleteConfirm.show = false;
        closeEditModal();
        loadChildren();
      } catch (err) {
        console.error("删除失败:", err);
        common_vendor.index.showToast({
          title: err.message || "删除失败，请重试",
          icon: "none"
        });
      }
    };
    const handleBack = () => {
      common_vendor.index.navigateBack();
    };
    common_vendor.onMounted(() => {
      loadChildren();
    });
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: common_vendor.o(handleBack),
        b: loading.value
      }, loading.value ? {} : error.value ? {
        d: common_vendor.t(error.value),
        e: common_vendor.o(loadChildren)
      } : common_vendor.e({
        f: common_vendor.f(children.value, (child, k0, i0) => {
          return common_vendor.e({
            a: child.isActive
          }, child.isActive ? {} : {}, {
            b: child.isFrozen
          }, child.isFrozen ? {} : {}, {
            c: common_vendor.t(child.avatar || "👦"),
            d: common_vendor.t(child.name),
            e: common_vendor.t(getGradeLabel(child.grade)),
            f: common_vendor.t(child.level || 1),
            g: !child.isActive && !child.isFrozen
          }, !child.isActive && !child.isFrozen ? {
            h: common_vendor.o(($event) => handleSwitch(child), child.id)
          } : {}, {
            i: child.isFrozen
          }, child.isFrozen ? {
            j: common_vendor.o(handleUpgrade, child.id)
          } : {}, {
            k: common_vendor.o(($event) => handleEdit(child), child.id),
            l: child.id,
            m: child.isActive ? 1 : "",
            n: child.isFrozen ? 1 : ""
          });
        }),
        g: children.value.length < maxChildren
      }, children.value.length < maxChildren ? {
        h: common_vendor.t(maxChildren),
        i: common_vendor.o(handleAdd)
      } : {}), {
        c: error.value,
        j: editModal.show
      }, editModal.show ? common_vendor.e({
        k: common_vendor.t(editModal.isNew ? "添加孩子" : "编辑孩子"),
        l: common_vendor.o(closeEditModal),
        m: common_vendor.f(common_vendor.unref(avatarOptions), (avatar, k0, i0) => {
          return {
            a: common_vendor.t(avatar),
            b: avatar,
            c: editForm.avatar === avatar ? 1 : "",
            d: common_vendor.o(($event) => editForm.avatar = avatar, avatar)
          };
        }),
        n: editForm.name,
        o: common_vendor.o(($event) => editForm.name = $event.detail.value),
        p: common_vendor.f(common_vendor.unref(gradeOptions), (grade, k0, i0) => {
          return {
            a: common_vendor.t(grade.label),
            b: grade.value,
            c: editForm.grade === grade.value ? 1 : "",
            d: common_vendor.o(($event) => editForm.grade = grade.value, grade.value)
          };
        }),
        q: common_vendor.f(goalOptions, (goal, k0, i0) => {
          return {
            a: common_vendor.t(goal),
            b: goal,
            c: editForm.dailyGoal === goal ? 1 : "",
            d: common_vendor.o(($event) => editForm.dailyGoal = goal, goal)
          };
        }),
        r: !editModal.isNew && children.value.length > 1
      }, !editModal.isNew && children.value.length > 1 ? {
        s: common_vendor.o(handleDelete)
      } : {}, {
        t: common_vendor.o(closeEditModal),
        v: common_vendor.o(handleSave),
        w: common_vendor.o(() => {
        }),
        x: common_vendor.o(closeEditModal)
      }) : {}, {
        y: deleteConfirm.show
      }, deleteConfirm.show ? {
        z: common_vendor.o(($event) => deleteConfirm.show = false),
        A: common_vendor.o(confirmDelete)
      } : {});
    };
  }
});
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-668ee5d0"], ["__file", "/Users/zhangyuxiao/private/code/private/oral-star/frontend/src/pages/children/index.vue"]]);
wx.createPage(MiniProgramPage);
