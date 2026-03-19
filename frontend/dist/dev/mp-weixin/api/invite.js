"use strict";
const api_request = require("./request.js");
const getInviteStats = () => {
  return api_request.request.get("/api/v1/invite/stats");
};
const getInviteRecords = (params) => {
  return api_request.request.get("/api/v1/invite/records", params);
};
exports.getInviteRecords = getInviteRecords;
exports.getInviteStats = getInviteStats;
