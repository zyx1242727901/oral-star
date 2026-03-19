"use strict";
const api_request = require("./request.js");
const generateQuestions = (data) => {
  return api_request.request.post("/api/v1/question/generate", data);
};
const submitAnswer = (data) => {
  return api_request.request.post("/api/v1/question/answer", data);
};
exports.generateQuestions = generateQuestions;
exports.submitAnswer = submitAnswer;
