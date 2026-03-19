"use strict";
const api_request = require("./request.js");
const getParentHomeData = (childId) => {
  const params = childId ? { childId } : {};
  return api_request.request.get("/api/v1/home/parent", params);
};
const getChildHomeData = (childId) => {
  const params = childId ? { childId } : {};
  return api_request.request.get("/api/v1/home/child", params);
};
exports.getChildHomeData = getChildHomeData;
exports.getParentHomeData = getParentHomeData;
