"use strict";
const common_vendor = require("../../common/vendor.js");
const components_practice_index = require("../../components/practice/index.js");
const api_question = require("../../api/question.js");
const api_practice = require("../../api/practice.js");
require("../../api/request.js");
if (!Math) {
  (common_vendor.unref(components_practice_index.ProgressBar) + common_vendor.unref(components_practice_index.QuestionCard) + common_vendor.unref(components_practice_index.NumberKeyboard) + common_vendor.unref(components_practice_index.AnswerFeedback))();
}
const _sfc_main = /* @__PURE__ */ common_vendor.defineComponent({
  __name: "index",
  setup(__props) {
    const sessionId = common_vendor.ref("");
    const questions = common_vendor.ref([]);
    const currentIndex = common_vendor.ref(0);
    const userAnswer = common_vendor.ref("");
    const correctCount = common_vendor.ref(0);
    const wrongCount = common_vendor.ref(0);
    const showResult = common_vendor.ref(false);
    const showFeedback = common_vendor.ref(false);
    const showComplete = common_vendor.ref(false);
    const isSubmitting = common_vendor.ref(false);
    const lastAnswerCorrect = common_vendor.ref(false);
    const lastUserAnswer = common_vendor.ref("");
    const lastCorrectAnswer = common_vendor.ref(0);
    const elapsedTime = common_vendor.ref(0);
    let timerInterval = null;
    const currentQuestion = common_vendor.computed(() => {
      return questions.value[currentIndex.value] || null;
    });
    const accuracyPercent = common_vendor.computed(() => {
      const total = correctCount.value + wrongCount.value;
      if (total === 0)
        return 0;
      return Math.round(correctCount.value / total * 100);
    });
    const formatTime = (seconds) => {
      const mins = Math.floor(seconds / 60);
      const secs = seconds % 60;
      return `${mins.toString().padStart(2, "0")}:${secs.toString().padStart(2, "0")}`;
    };
    const startTimer = () => {
      timerInterval = setInterval(() => {
        elapsedTime.value++;
      }, 1e3);
    };
    const stopTimer = () => {
      if (timerInterval) {
        clearInterval(timerInterval);
        timerInterval = null;
      }
    };
    const handleBack = () => {
      if (currentIndex.value > 0 || userAnswer.value) {
        common_vendor.index.showModal({
          title: "提示",
          content: "确定要退出练习吗？当前进度将不会保存。",
          success: (res) => {
            if (res.confirm) {
              common_vendor.index.navigateBack();
            }
          }
        });
      } else {
        common_vendor.index.navigateBack();
      }
    };
    const handleSubmit = async () => {
      if (!userAnswer.value || isSubmitting.value)
        return;
      isSubmitting.value = true;
      try {
        const response = await api_question.submitAnswer({
          sessionId: sessionId.value,
          questionId: currentQuestion.value.id,
          answer: userAnswer.value
        });
        if (response.isCorrect) {
          correctCount.value++;
        } else {
          wrongCount.value++;
        }
        if (currentQuestion.value) {
          currentQuestion.value.userAnswer = userAnswer.value;
          currentQuestion.value.isCorrect = response.isCorrect;
        }
        lastAnswerCorrect.value = response.isCorrect;
        lastUserAnswer.value = userAnswer.value;
        lastCorrectAnswer.value = response.correctAnswer;
        showResult.value = true;
        showFeedback.value = true;
      } catch (error) {
        console.error("提交答案失败:", error);
        common_vendor.index.showToast({
          title: "提交失败，请重试",
          icon: "none"
        });
      } finally {
        isSubmitting.value = false;
      }
    };
    const handleFeedbackClose = () => {
      showFeedback.value = false;
    };
    const handleNextQuestion = () => {
      showFeedback.value = false;
      showResult.value = false;
      userAnswer.value = "";
      if (currentIndex.value < questions.value.length - 1) {
        currentIndex.value++;
      } else {
        handlePracticeComplete();
      }
    };
    const handlePracticeComplete = async () => {
      stopTimer();
      try {
        await api_practice.completePractice(sessionId.value);
      } catch (error) {
        console.error("完成练习失败:", error);
      }
      showComplete.value = true;
    };
    const handleCompleteClose = () => {
    };
    const handleGoHome = () => {
      common_vendor.index.switchTab({
        url: "/pages/child/index"
      });
    };
    const handleViewResult = () => {
      common_vendor.index.navigateTo({
        url: `/pages/result/index?sessionId=${sessionId.value}`
      });
    };
    const initPractice = () => {
      const pages = getCurrentPages();
      const currentPage = pages[pages.length - 1];
      const options = (currentPage == null ? void 0 : currentPage.options) || {};
      sessionId.value = options.sessionId || "";
      const questionsData = common_vendor.index.getStorageSync("practice_questions");
      if (questionsData) {
        questions.value = JSON.parse(questionsData);
        common_vendor.index.removeStorageSync("practice_questions");
      }
      if (questions.value.length === 0) {
        common_vendor.index.showToast({
          title: "题目加载失败",
          icon: "none"
        });
        setTimeout(() => {
          common_vendor.index.navigateBack();
        }, 1500);
        return;
      }
      startTimer();
    };
    common_vendor.onMounted(() => {
      initPractice();
    });
    common_vendor.onUnmounted(() => {
      stopTimer();
    });
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: common_vendor.o(handleBack),
        b: common_vendor.t(formatTime(elapsedTime.value)),
        c: common_vendor.p({
          current: currentIndex.value,
          total: questions.value.length,
          ["correct-count"]: correctCount.value,
          ["wrong-count"]: wrongCount.value
        }),
        d: common_vendor.unref(currentQuestion)
      }, common_vendor.unref(currentQuestion) ? {
        e: common_vendor.p({
          question: common_vendor.unref(currentQuestion),
          index: currentIndex.value,
          total: questions.value.length,
          ["user-answer"]: userAnswer.value,
          ["show-result"]: showResult.value
        })
      } : {}, {
        f: common_vendor.o(handleSubmit),
        g: common_vendor.o(($event) => userAnswer.value = $event),
        h: common_vendor.p({
          disabled: showResult.value || isSubmitting.value,
          modelValue: userAnswer.value
        }),
        i: common_vendor.o(handleFeedbackClose),
        j: common_vendor.o(handleNextQuestion),
        k: common_vendor.p({
          visible: showFeedback.value,
          ["is-correct"]: lastAnswerCorrect.value,
          ["user-answer"]: lastUserAnswer.value,
          ["correct-answer"]: lastCorrectAnswer.value
        }),
        l: showComplete.value
      }, showComplete.value ? {
        m: common_vendor.o(handleCompleteClose),
        n: common_vendor.t(questions.value.length),
        o: common_vendor.t(correctCount.value),
        p: common_vendor.t(wrongCount.value),
        q: common_vendor.t(common_vendor.unref(accuracyPercent)),
        r: common_vendor.t(formatTime(elapsedTime.value)),
        s: common_vendor.o(handleGoHome),
        t: common_vendor.o(handleViewResult)
      } : {});
    };
  }
});
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-013f5599"], ["__file", "/Users/zhangyuxiao/private/code/private/oral-star/frontend/src/pages/answer/index.vue"]]);
wx.createPage(MiniProgramPage);
