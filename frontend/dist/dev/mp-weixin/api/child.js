"use strict";
const api_request = require("./request.js");
const getChildren = () => {
  return api_request.request.get("/api/v1/child/list");
};
const getChildDetail = (childId) => {
  return api_request.request.get(`/api/v1/child/${childId}`);
};
const createChild = (data) => {
  return api_request.request.post("/api/v1/child/create", data);
};
const updateChild = (childId, data) => {
  return api_request.request.put("/api/v1/child/update", data);
};
const deleteChild = (childId) => {
  return api_request.request.delete(`/api/v1/child/${childId}`);
};
const switchChild = (childId) => {
  return api_request.request.post(`/api/v1/child/switch/${childId}`);
};
exports.createChild = createChild;
exports.deleteChild = deleteChild;
exports.getChildDetail = getChildDetail;
exports.getChildren = getChildren;
exports.switchChild = switchChild;
exports.updateChild = updateChild;
