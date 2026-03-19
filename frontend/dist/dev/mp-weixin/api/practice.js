"use strict";
const api_request = require("./request.js");
const getPracticeResult = (sessionId) => {
  return api_request.request.get(`/api/practice/result/${sessionId}`);
};
const completePractice = (sessionId) => {
  return api_request.request.post(`/api/practice/complete/${sessionId}`);
};
exports.completePractice = completePractice;
exports.getPracticeResult = getPracticeResult;
