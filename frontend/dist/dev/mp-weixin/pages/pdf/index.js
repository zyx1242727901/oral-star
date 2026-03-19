"use strict";
const common_vendor = require("../../common/vendor.js");
const components_pdf_index = require("../../components/pdf/index.js");
const api_pdf = require("../../api/pdf.js");
require("../../api/request.js");
if (!Math) {
  (common_vendor.unref(components_pdf_index.PdfSettings) + common_vendor.unref(components_pdf_index.PdfPreview))();
}
const _sfc_main = /* @__PURE__ */ common_vendor.defineComponent({
  __name: "index",
  setup(__props) {
    common_vendor.ref(false);
    common_vendor.ref("");
    const isVip = common_vendor.ref(false);
    const remainingCount = common_vendor.ref(3);
    const currentDifficulty = common_vendor.ref("grade1");
    const currentChildId = common_vendor.ref(1);
    const pdfSettings = common_vendor.ref({
      questionCount: 20,
      operations: ["add"],
      difficultyMode: "follow",
      difficulty: "grade1",
      includeAnswer: true,
      paperOrientation: "portrait"
    });
    const generateStatus = common_vendor.ref("idle");
    const generateProgress = common_vendor.ref(0);
    const generatedFileUrl = common_vendor.ref("");
    const generatedFileId = common_vendor.ref("");
    const errorMessage = common_vendor.ref("");
    const loadUserInfo = () => {
      try {
        const userInfo = common_vendor.index.getStorageSync("userInfo");
        const childId = common_vendor.index.getStorageSync("currentChildId");
        const childInfo = common_vendor.index.getStorageSync("currentChildInfo");
        if (userInfo) {
          isVip.value = userInfo.isVip || false;
        }
        if (childId) {
          currentChildId.value = childId;
        }
        if (childInfo) {
          currentDifficulty.value = childInfo.difficulty || "grade1";
        }
        const today = (/* @__PURE__ */ new Date()).toDateString();
        const pdfCountKey = `pdfCount_${today}`;
        const todayCount = common_vendor.index.getStorageSync(pdfCountKey) || 0;
        remainingCount.value = Math.max(0, 3 - todayCount);
      } catch (err) {
        console.error("加载用户信息失败:", err);
      }
    };
    const handleSettingsChange = (settings) => {
      pdfSettings.value = settings;
    };
    const handleGenerate = async () => {
      if (!isVip.value && remainingCount.value <= 0) {
        common_vendor.index.showToast({
          title: "今日次数已用完",
          icon: "none"
        });
        return;
      }
      try {
        generateStatus.value = "generating";
        generateProgress.value = 0;
        errorMessage.value = "";
        const progressInterval = setInterval(() => {
          if (generateProgress.value < 90) {
            generateProgress.value += Math.random() * 15;
          }
        }, 500);
        const response = await api_pdf.generatePdf({
          childId: currentChildId.value,
          questionCount: pdfSettings.value.questionCount,
          operations: pdfSettings.value.operations,
          difficulty: pdfSettings.value.difficultyMode === "manual" ? pdfSettings.value.difficulty : currentDifficulty.value,
          includeAnswer: pdfSettings.value.includeAnswer,
          paperOrientation: pdfSettings.value.paperOrientation
        });
        clearInterval(progressInterval);
        if (response.success && response.fileId) {
          generateProgress.value = 100;
          generatedFileId.value = response.fileId;
          generatedFileUrl.value = response.fileUrl || "";
          generateStatus.value = "success";
          if (!isVip.value) {
            const today = (/* @__PURE__ */ new Date()).toDateString();
            const pdfCountKey = `pdfCount_${today}`;
            const todayCount = common_vendor.index.getStorageSync(pdfCountKey) || 0;
            common_vendor.index.setStorageSync(pdfCountKey, todayCount + 1);
            remainingCount.value = Math.max(0, 2 - todayCount);
          }
        } else {
          throw new Error(response.message || "生成失败");
        }
      } catch (err) {
        console.error("生成 PDF 失败:", err);
        generateStatus.value = "error";
        errorMessage.value = err.message || "生成失败，请重试";
      }
    };
    const handlePreview = async () => {
      if (!generatedFileId.value)
        return;
      try {
        common_vendor.index.showLoading({ title: "加载中..." });
        const response = await api_pdf.previewPdf(generatedFileId.value);
        common_vendor.index.hideLoading();
        if (response.previewUrl) {
          common_vendor.index.navigateTo({
            url: `/pages/print/index?url=${encodeURIComponent(response.previewUrl)}`
          });
        } else {
          common_vendor.index.showToast({
            title: "预览加载失败",
            icon: "none"
          });
        }
      } catch (err) {
        common_vendor.index.hideLoading();
        common_vendor.index.showToast({
          title: err.message || "预览失败",
          icon: "none"
        });
      }
    };
    const handleDownload = async () => {
      if (!generatedFileId.value)
        return;
      try {
        common_vendor.index.showLoading({ title: "下载中..." });
        const response = await api_pdf.downloadPdf(generatedFileId.value);
        if (response.downloadUrl) {
          const downloadResult = await common_vendor.index.downloadFile({
            url: response.downloadUrl
          });
          if (downloadResult.statusCode === 200) {
            common_vendor.index.openDocument({
              filePath: downloadResult.tempFilePath,
              fileType: "pdf",
              success: () => {
                common_vendor.index.hideLoading();
                common_vendor.index.showToast({
                  title: "下载成功",
                  icon: "success"
                });
              },
              fail: () => {
                common_vendor.index.hideLoading();
                common_vendor.index.showToast({
                  title: "打开文件失败",
                  icon: "none"
                });
              }
            });
          } else {
            throw new Error("下载失败");
          }
        } else {
          throw new Error("获取下载链接失败");
        }
      } catch (err) {
        common_vendor.index.hideLoading();
        common_vendor.index.showToast({
          title: err.message || "下载失败",
          icon: "none"
        });
      }
    };
    const handleRetry = () => {
      generateStatus.value = "idle";
      generateProgress.value = 0;
      errorMessage.value = "";
      handleGenerate();
    };
    const handleClosePreview = () => {
      generateStatus.value = "idle";
      generateProgress.value = 0;
    };
    const handleUpgrade = () => {
      common_vendor.index.navigateTo({
        url: "/pages/vip/index"
      });
    };
    const handleBack = () => {
      common_vendor.index.navigateBack();
    };
    common_vendor.onMounted(() => {
      loadUserInfo();
    });
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: common_vendor.o(handleBack),
        b: common_vendor.o(handleSettingsChange),
        c: common_vendor.o(handleGenerate),
        d: common_vendor.o(handleUpgrade),
        e: common_vendor.p({
          ["is-vip"]: isVip.value,
          ["remaining-count"]: remainingCount.value,
          ["current-difficulty"]: currentDifficulty.value
        }),
        f: !isVip.value
      }, !isVip.value ? {} : {}, {
        g: common_vendor.o(handlePreview),
        h: common_vendor.o(handleDownload),
        i: common_vendor.o(handleRetry),
        j: common_vendor.o(handleClosePreview),
        k: common_vendor.p({
          status: generateStatus.value,
          progress: generateProgress.value,
          ["file-url"]: generatedFileUrl.value,
          ["file-id"]: generatedFileId.value,
          ["error-message"]: errorMessage.value
        })
      });
    };
  }
});
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-b3750466"], ["__file", "/Users/zhangyuxiao/private/code/private/oral-star/frontend/src/pages/pdf/index.vue"]]);
wx.createPage(MiniProgramPage);
