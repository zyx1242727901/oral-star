"use strict";
const common_vendor = require("../../common/vendor.js");
const _sfc_main$3 = /* @__PURE__ */ common_vendor.defineComponent({
  __name: "QuestionCard",
  props: {
    question: null,
    index: null,
    total: null,
    userAnswer: { default: "" },
    showResult: { type: Boolean, default: false }
  },
  setup(__props) {
    const props = __props;
    const getOperatorDisplay = (operator) => {
      switch (operator) {
        case "+":
          return "+";
        case "-":
          return "−";
        case "*":
          return "×";
        case "/":
          return "÷";
        default:
          return operator;
      }
    };
    const getResultClass = () => {
      if (!props.showResult)
        return "";
      return props.question.isCorrect ? "correct" : "wrong";
    };
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: common_vendor.t(__props.index + 1),
        b: common_vendor.t(__props.total),
        c: common_vendor.t(__props.question.num1),
        d: common_vendor.t(getOperatorDisplay(__props.question.operator)),
        e: common_vendor.t(__props.question.num2),
        f: common_vendor.t(__props.userAnswer || "?"),
        g: __props.userAnswer ? 1 : "",
        h: __props.showResult ? 1 : "",
        i: __props.showResult
      }, __props.showResult ? common_vendor.e({
        j: __props.question.isCorrect
      }, __props.question.isCorrect ? {} : {
        k: common_vendor.t(__props.question.answer)
      }) : {}, {
        l: common_vendor.n(getResultClass())
      });
    };
  }
});
const QuestionCard = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main$3, [["__scopeId", "data-v-dbafd322"], ["__file", "/Users/zhangyuxiao/private/code/private/oral-star/frontend/src/components/practice/QuestionCard.vue"]]);
const _sfc_main$2 = /* @__PURE__ */ common_vendor.defineComponent({
  __name: "ProgressBar",
  props: {
    current: null,
    total: null,
    correctCount: { default: 0 },
    wrongCount: { default: 0 }
  },
  setup(__props) {
    const props = __props;
    const progressPercent = common_vendor.computed(() => {
      if (props.total === 0)
        return 0;
      return Math.round(props.current / props.total * 100);
    });
    const accuracyPercent = common_vendor.computed(() => {
      const answered = props.correctCount + props.wrongCount;
      if (answered === 0)
        return 0;
      return Math.round(props.correctCount / answered * 100);
    });
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: common_vendor.t(__props.current),
        b: common_vendor.t(__props.total),
        c: common_vendor.t(common_vendor.unref(progressPercent)),
        d: `${common_vendor.unref(progressPercent)}%`,
        e: common_vendor.f(__props.total, (i, k0, i0) => {
          return {
            a: i,
            b: i <= __props.current ? 1 : "",
            c: i === __props.current + 1 ? 1 : ""
          };
        }),
        f: __props.correctCount > 0 || __props.wrongCount > 0
      }, __props.correctCount > 0 || __props.wrongCount > 0 ? {
        g: common_vendor.t(__props.correctCount),
        h: common_vendor.t(__props.wrongCount),
        i: common_vendor.t(common_vendor.unref(accuracyPercent))
      } : {});
    };
  }
});
const ProgressBar = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main$2, [["__scopeId", "data-v-52a0702a"], ["__file", "/Users/zhangyuxiao/private/code/private/oral-star/frontend/src/components/practice/ProgressBar.vue"]]);
const _sfc_main$1 = /* @__PURE__ */ common_vendor.defineComponent({
  __name: "NumberKeyboard",
  props: {
    modelValue: null,
    disabled: { type: Boolean, default: false },
    maxLength: { default: 10 }
  },
  emits: ["update:modelValue", "submit"],
  setup(__props, { emit }) {
    const props = __props;
    const keys = [
      ["1", "2", "3"],
      ["4", "5", "6"],
      ["7", "8", "9"],
      ["clear", "0", "delete"]
    ];
    const handleKeyPress = (key) => {
      if (props.disabled)
        return;
      if (key === "clear") {
        emit("update:modelValue", "");
      } else if (key === "delete") {
        emit("update:modelValue", props.modelValue.slice(0, -1));
      } else {
        if (props.modelValue.length < props.maxLength) {
          emit("update:modelValue", props.modelValue + key);
        }
      }
    };
    const handleSubmit = () => {
      if (props.disabled || !props.modelValue)
        return;
      emit("submit");
    };
    const getKeyLabel = (key) => {
      switch (key) {
        case "clear":
          return "清空";
        case "delete":
          return "⌫";
        default:
          return key;
      }
    };
    const getKeyClass = (key) => {
      if (key === "clear")
        return "key-clear";
      if (key === "delete")
        return "key-delete";
      return "key-number";
    };
    return (_ctx, _cache) => {
      return {
        a: common_vendor.t(__props.modelValue || "请输入答案"),
        b: common_vendor.f(keys, (row, rowIndex, i0) => {
          return {
            a: common_vendor.f(row, (key, k1, i1) => {
              return {
                a: common_vendor.t(getKeyLabel(key)),
                b: key,
                c: common_vendor.n(getKeyClass(key)),
                d: common_vendor.o(($event) => handleKeyPress(key), key)
              };
            }),
            b: rowIndex
          };
        }),
        c: __props.disabled,
        d: __props.disabled || !__props.modelValue,
        e: common_vendor.o(handleSubmit),
        f: __props.disabled ? 1 : ""
      };
    };
  }
});
const NumberKeyboard = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main$1, [["__scopeId", "data-v-a7e3d34f"], ["__file", "/Users/zhangyuxiao/private/code/private/oral-star/frontend/src/components/practice/NumberKeyboard.vue"]]);
const _sfc_main = /* @__PURE__ */ common_vendor.defineComponent({
  __name: "AnswerFeedback",
  props: {
    visible: { type: Boolean },
    isCorrect: { type: Boolean },
    userAnswer: null,
    correctAnswer: null,
    autoClose: { type: Boolean, default: true },
    autoCloseDelay: { default: 1500 }
  },
  emits: ["close", "next"],
  setup(__props, { emit }) {
    const props = __props;
    const showAnimation = common_vendor.ref(false);
    common_vendor.watch(() => props.visible, (newVal) => {
      if (newVal) {
        showAnimation.value = true;
        if (props.autoClose) {
          setTimeout(() => {
            handleNext();
          }, props.autoCloseDelay);
        }
      } else {
        showAnimation.value = false;
      }
    });
    const handleClose = () => {
      emit("close");
    };
    const handleNext = () => {
      emit("next");
    };
    const getFeedbackIcon = () => {
      return props.isCorrect ? "✓" : "✗";
    };
    const getFeedbackText = () => {
      return props.isCorrect ? "回答正确！" : "回答错误";
    };
    const getEncouragementText = () => {
      if (props.isCorrect) {
        const encouragements = [
          "太棒了！继续加油！",
          "你真聪明！",
          "非常好！",
          "完美！",
          "厉害！"
        ];
        return encouragements[Math.floor(Math.random() * encouragements.length)];
      } else {
        return `正确答案是 ${props.correctAnswer}`;
      }
    };
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: __props.visible
      }, __props.visible ? common_vendor.e({
        b: common_vendor.o(handleClose),
        c: common_vendor.t(getFeedbackIcon()),
        d: common_vendor.t(getFeedbackText()),
        e: common_vendor.t(getEncouragementText()),
        f: !__props.isCorrect
      }, !__props.isCorrect ? {
        g: common_vendor.t(__props.userAnswer)
      } : {}, {
        h: common_vendor.t(__props.isCorrect ? "下一题" : "继续"),
        i: common_vendor.o(handleNext),
        j: __props.isCorrect ? 1 : "",
        k: !__props.isCorrect ? 1 : "",
        l: showAnimation.value ? 1 : ""
      }) : {});
    };
  }
});
const AnswerFeedback = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-35cbf8bd"], ["__file", "/Users/zhangyuxiao/private/code/private/oral-star/frontend/src/components/practice/AnswerFeedback.vue"]]);
exports.AnswerFeedback = AnswerFeedback;
exports.NumberKeyboard = NumberKeyboard;
exports.ProgressBar = ProgressBar;
exports.QuestionCard = QuestionCard;
