"use strict";
const api_request = require("./request.js");
const createPaymentOrder = (data) => {
  return api_request.request.post("/api/v1/payment/create", data);
};
const queryPaymentResult = (orderId) => {
  return api_request.request.get(`/api/v1/payment/result/${orderId}`);
};
const getVipStatus = () => {
  return api_request.request.get("/api/v1/user/vip/status");
};
exports.createPaymentOrder = createPaymentOrder;
exports.getVipStatus = getVipStatus;
exports.queryPaymentResult = queryPaymentResult;
