"use strict";
const common_vendor = require("../../common/vendor.js");
const store_user = require("../../store/user.js");
const store_child = require("../../store/child.js");
const api_child = require("../../api/child.js");
const api_question = require("../../api/question.js");
const api_home = require("../../api/home.js");
require("../../api/user.js");
require("../../api/request.js");
if (!Math) {
  (ChildSwitcher + TodayCard + WeekCard)();
}
const TodayCard = () => "../../components/home/TodayCard.js";
const WeekCard = () => "../../components/home/WeekCard.js";
const ChildSwitcher = () => "../../components/child/ChildSwitcher.js";
const _sfc_main = /* @__PURE__ */ common_vendor.defineComponent({
  __name: "index",
  setup(__props) {
    const pageMode = common_vendor.ref("onboarding");
    const homeData = common_vendor.ref(null);
    const defaultTodayStats = {
      completed: 0,
      target: 10,
      accuracy: 0,
      streakDays: 0
    };
    const defaultWeekStats = {
      totalQuestions: 0,
      avgAccuracy: 0,
      practiceDays: 0
    };
    const currentStep = common_vendor.ref("welcome");
    const childName = common_vendor.ref("");
    const nameError = common_vendor.ref("");
    const selectedGrade = common_vendor.ref(null);
    const testQuestions = common_vendor.ref([]);
    const currentTestIndex = common_vendor.ref(0);
    const currentAnswer = common_vendor.ref("");
    const answerFeedback = common_vendor.ref(null);
    const testResults = common_vendor.ref([]);
    const recommendedDifficulty = common_vendor.ref("");
    const isLoading = common_vendor.ref(false);
    const isCreating = common_vendor.ref(false);
    const userStore = store_user.useUserStore();
    const childStore = store_child.useChildStore();
    const gradeOptions = [
      { value: 1, label: "一年级", icon: "1️⃣" },
      { value: 2, label: "二年级", icon: "2️⃣" },
      { value: 3, label: "三年级", icon: "3️⃣" },
      { value: 4, label: "四年级", icon: "4️⃣" },
      { value: 5, label: "五年级", icon: "5️⃣" }
    ];
    const isNameValid = common_vendor.computed(() => {
      return childName.value.length > 0 && childName.value.length <= 8 && !nameError.value;
    });
    const correctCount = common_vendor.computed(() => {
      return testResults.value.filter((r) => r).length;
    });
    common_vendor.onMounted(async () => {
      await checkUserStatus();
    });
    async function checkUserStatus() {
      try {
        isLoading.value = true;
        userStore.restoreFromStorage();
        if (userStore.isLoggedIn) {
          try {
            await childStore.fetchChildren();
            if (childStore.children.length > 0) {
              pageMode.value = "home";
              await loadHomeData();
              return;
            }
          } catch (error) {
            console.log("获取孩子列表失败，继续引导流程");
          }
        }
        pageMode.value = "onboarding";
      } catch (error) {
        console.error("检查用户状态失败:", error);
        pageMode.value = "onboarding";
      } finally {
        isLoading.value = false;
      }
    }
    async function loadHomeData() {
      var _a;
      try {
        isLoading.value = true;
        const currentChildId = (_a = childStore.currentChild) == null ? void 0 : _a.id;
        homeData.value = await api_home.getParentHomeData(currentChildId);
      } catch (error) {
        console.error("加载首页数据失败:", error);
        homeData.value = {
          hasChild: childStore.children.length > 0,
          childInfo: childStore.currentChild ? {
            id: childStore.currentChild.id,
            name: childStore.currentChild.name,
            grade: childStore.currentChild.grade || 1,
            avatarId: 1,
            level: 1,
            exp: 0,
            expToNextLevel: 100,
            themeColor: "#4A90E2"
          } : null,
          todayStats: defaultTodayStats,
          weekStats: defaultWeekStats,
          wrongCount: 0
        };
      } finally {
        isLoading.value = false;
      }
    }
    function enterChildMode() {
      common_vendor.index.navigateTo({ url: "/pages/child/index" });
    }
    function startPractice() {
      common_vendor.index.navigateTo({ url: "/pages/answer/index" });
    }
    function goToWrongQuestions() {
      common_vendor.index.showToast({ title: "错题本功能开发中", icon: "none" });
    }
    function goToPdfGenerate() {
      common_vendor.index.navigateTo({ url: "/pages/pdf/index" });
    }
    function goToPaperInput() {
      common_vendor.index.navigateTo({ url: "/pages/paper/index" });
    }
    function goToWeekReport() {
      common_vendor.index.showToast({ title: "周报功能开发中", icon: "none" });
    }
    function goToChildrenManage() {
      common_vendor.index.navigateTo({ url: "/pages/children/index" });
    }
    function goToSettings() {
      common_vendor.index.switchTab({ url: "/pages/settings/index" });
    }
    function goToAddChild() {
      pageMode.value = "onboarding";
      currentStep.value = "name";
    }
    function validateName() {
      const name = childName.value;
      const validPattern = /^[\u4e00-\u9fa5a-zA-Z0-9]*$/;
      if (!name) {
        nameError.value = "";
        return;
      }
      if (!validPattern.test(name)) {
        nameError.value = "姓名只能包含中英文和数字";
        return;
      }
      if (name.length > 8) {
        nameError.value = "姓名最多8个字符";
        return;
      }
      nameError.value = "";
    }
    function goToWelcome() {
      currentStep.value = "welcome";
    }
    function goToNameStep() {
      currentStep.value = "name";
    }
    function goToGradeStep() {
      if (!isNameValid.value)
        return;
      currentStep.value = "grade";
    }
    function selectGrade(grade) {
      selectedGrade.value = grade;
    }
    async function goToTestStep() {
      if (!selectedGrade.value)
        return;
      try {
        isLoading.value = true;
        const response = await api_question.generateQuestions({
          difficulty: `grade${selectedGrade.value}`,
          questionsPerSheet: 3,
          practiceMode: "online"
        });
        if (response && response.questions) {
          testQuestions.value = response.questions.map((q, index) => ({
            id: index + 1,
            content: `${q.num1} ${q.operator} ${q.num2} = ?`,
            answer: String(q.answer)
          }));
        }
        if (testQuestions.value.length === 0) {
          testQuestions.value = generateMockQuestions(selectedGrade.value);
        }
        currentStep.value = "test";
      } catch (error) {
        console.error("获取测试题目失败:", error);
        testQuestions.value = generateMockQuestions(selectedGrade.value);
        currentStep.value = "test";
      } finally {
        isLoading.value = false;
      }
    }
    function generateMockQuestions(grade) {
      const questions = [];
      const maxNum = grade <= 2 ? 20 : grade <= 3 ? 100 : 1e3;
      for (let i = 0; i < 3; i++) {
        const a = Math.floor(Math.random() * maxNum) + 1;
        const b = Math.floor(Math.random() * Math.min(a, maxNum / 2)) + 1;
        const isAdd = Math.random() > 0.5;
        questions.push({
          id: i + 1,
          content: isAdd ? `${a} + ${b} = ?` : `${a} - ${b} = ?`,
          answer: isAdd ? String(a + b) : String(a - b)
        });
      }
      return questions;
    }
    function submitTestAnswer() {
      if (!currentAnswer.value)
        return;
      const question = testQuestions.value[currentTestIndex.value];
      const isCorrect = currentAnswer.value === question.answer;
      answerFeedback.value = {
        correct: isCorrect,
        correctAnswer: question.answer
      };
      testResults.value.push(isCorrect);
      setTimeout(() => {
        answerFeedback.value = null;
        currentAnswer.value = "";
        if (currentTestIndex.value < 2) {
          currentTestIndex.value++;
        } else {
          calculateRecommendedDifficulty();
          currentStep.value = "complete";
        }
      }, 1500);
    }
    function skipTest() {
      recommendedDifficulty.value = `grade${selectedGrade.value}`;
      currentStep.value = "complete";
    }
    function calculateRecommendedDifficulty() {
      const correct = correctCount.value;
      const grade = selectedGrade.value || 1;
      if (correct === 3) {
        recommendedDifficulty.value = `grade${Math.min(grade + 1, 5)}`;
      } else if (correct >= 2) {
        recommendedDifficulty.value = `grade${grade}`;
      } else {
        recommendedDifficulty.value = `grade${Math.max(grade - 1, 1)}`;
      }
    }
    function getDifficultyLabel(difficulty) {
      const gradeNum = parseInt(difficulty.replace("grade", ""));
      return `${gradeNum}年级难度`;
    }
    async function createChildAndEnter() {
      try {
        isCreating.value = true;
        const child = await api_child.createChild({
          name: childName.value,
          grade: selectedGrade.value || 1
        });
        if (child) {
          childStore.setCurrentChildLocal(child);
          common_vendor.index.showToast({
            title: "创建成功",
            icon: "success"
          });
          setTimeout(async () => {
            await loadHomeData();
            pageMode.value = "home";
          }, 1500);
          setTimeout(() => {
            common_vendor.index.switchTab({ url: "/pages/index/index" });
          }, 1500);
        }
      } catch (error) {
        console.error("创建孩子档案失败:", error);
        common_vendor.index.showToast({
          title: error.message || "创建失败，请重试",
          icon: "none"
        });
      } finally {
        isCreating.value = false;
      }
    }
    return (_ctx, _cache) => {
      var _a, _b, _c, _d, _e, _f, _g, _h;
      return common_vendor.e({
        a: pageMode.value === "home"
      }, pageMode.value === "home" ? common_vendor.e({
        b: common_vendor.o(goToChildrenManage),
        c: common_vendor.o(goToSettings),
        d: common_vendor.p({
          ["child-info"]: ((_a = homeData.value) == null ? void 0 : _a.childInfo) || null
        }),
        e: !((_b = homeData.value) == null ? void 0 : _b.hasChild)
      }, !((_c = homeData.value) == null ? void 0 : _c.hasChild) ? {
        f: common_vendor.o(goToAddChild)
      } : common_vendor.e({
        g: common_vendor.o(enterChildMode),
        h: common_vendor.p({
          stats: ((_d = homeData.value) == null ? void 0 : _d.todayStats) || defaultTodayStats
        }),
        i: common_vendor.o(goToWeekReport),
        j: common_vendor.p({
          stats: ((_e = homeData.value) == null ? void 0 : _e.weekStats) || defaultWeekStats
        }),
        k: common_vendor.o(startPractice),
        l: (_f = homeData.value) == null ? void 0 : _f.wrongCount
      }, ((_g = homeData.value) == null ? void 0 : _g.wrongCount) ? {
        m: common_vendor.t(homeData.value.wrongCount > 99 ? "99+" : homeData.value.wrongCount)
      } : {}, {
        n: common_vendor.o(goToWrongQuestions),
        o: common_vendor.o(goToPdfGenerate),
        p: common_vendor.o(goToPaperInput)
      })) : common_vendor.e({
        q: currentStep.value === "welcome"
      }, currentStep.value === "welcome" ? {
        r: common_vendor.o(goToNameStep)
      } : currentStep.value === "name" ? common_vendor.e({
        t: nameError.value ? 1 : "",
        v: common_vendor.o([($event) => childName.value = $event.detail.value, validateName]),
        w: childName.value,
        x: nameError.value
      }, nameError.value ? {
        y: common_vendor.t(nameError.value)
      } : {}, {
        z: common_vendor.o(goToWelcome),
        A: !common_vendor.unref(isNameValid),
        B: common_vendor.o(goToGradeStep)
      }) : currentStep.value === "grade" ? {
        D: common_vendor.f(gradeOptions, (grade, k0, i0) => {
          return {
            a: common_vendor.t(grade.icon),
            b: common_vendor.t(grade.label),
            c: grade.value,
            d: selectedGrade.value === grade.value ? 1 : "",
            e: common_vendor.o(($event) => selectGrade(grade.value), grade.value)
          };
        }),
        E: common_vendor.o(goToNameStep),
        F: !selectedGrade.value,
        G: common_vendor.o(goToTestStep)
      } : currentStep.value === "test" ? common_vendor.e({
        I: `${(currentTestIndex.value + 1) / 3 * 100}%`,
        J: common_vendor.t(currentTestIndex.value + 1),
        K: testQuestions.value.length > 0
      }, testQuestions.value.length > 0 ? common_vendor.e({
        L: common_vendor.t((_h = testQuestions.value[currentTestIndex.value]) == null ? void 0 : _h.content),
        M: common_vendor.o(submitTestAnswer),
        N: currentAnswer.value,
        O: common_vendor.o(($event) => currentAnswer.value = $event.detail.value),
        P: answerFeedback.value
      }, answerFeedback.value ? {
        Q: common_vendor.t(answerFeedback.value.correct ? "✓" : "✗"),
        R: common_vendor.t(answerFeedback.value.correct ? "回答正确！" : `正确答案是 ${answerFeedback.value.correctAnswer}`),
        S: common_vendor.n(answerFeedback.value.correct ? "correct" : "wrong")
      } : {}) : {}, {
        T: common_vendor.o(skipTest),
        U: common_vendor.t(currentTestIndex.value < 2 ? "下一题" : "完成测试"),
        V: !currentAnswer.value,
        W: common_vendor.o(submitTestAnswer)
      }) : currentStep.value === "complete" ? common_vendor.e({
        Y: common_vendor.t(childName.value),
        Z: recommendedDifficulty.value
      }, recommendedDifficulty.value ? {
        aa: common_vendor.t(getDifficultyLabel(recommendedDifficulty.value))
      } : {}, {
        ab: testResults.value.length > 0
      }, testResults.value.length > 0 ? {
        ac: common_vendor.t(common_vendor.unref(correctCount))
      } : {}, {
        ad: isCreating.value,
        ae: common_vendor.o(createChildAndEnter)
      }) : {}, {
        s: currentStep.value === "name",
        C: currentStep.value === "grade",
        H: currentStep.value === "test",
        X: currentStep.value === "complete",
        af: isLoading.value
      }, isLoading.value ? {} : {}));
    };
  }
});
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-83a5a03c"], ["__file", "/Users/zhangyuxiao/private/code/private/oral-star/frontend/src/pages/index/index.vue"]]);
wx.createPage(MiniProgramPage);
