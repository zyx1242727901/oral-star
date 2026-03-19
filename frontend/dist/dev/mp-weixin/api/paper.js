"use strict";
const api_request = require("./request.js");
const submitPaper = (data) => {
  return api_request.request.post("/api/v1/paper/submit", data);
};
const getTodayPaperStatus = (childId) => {
  return api_request.request.get(`/api/v1/paper/today-status?childId=${childId}`);
};
exports.getTodayPaperStatus = getTodayPaperStatus;
exports.submitPaper = submitPaper;
