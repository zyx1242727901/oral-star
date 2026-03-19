"use strict";
const api_request = require("./request.js");
const generatePdf = (data) => {
  return api_request.request.post("/api/pdf/generate", data);
};
const downloadPdf = (fileId) => {
  return api_request.request.get(`/api/pdf/download/${fileId}`);
};
const previewPdf = (fileId) => {
  return api_request.request.get(`/api/pdf/preview/${fileId}`);
};
exports.downloadPdf = downloadPdf;
exports.generatePdf = generatePdf;
exports.previewPdf = previewPdf;
