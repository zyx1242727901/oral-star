"use strict";
const api_request = require("./request.js");
const login = (data) => {
  return api_request.request.post("/api/v1/user/login", data);
};
const getUserInfo = () => {
  return api_request.request.get("/api/v1/user/info");
};
const updateUserInfo = (data) => {
  return api_request.request.put("/api/v1/user/info", data);
};
const logout = () => {
  return api_request.request.post("/api/v1/user/logout");
};
const verifyPassword = (password) => {
  return api_request.request.post("/api/v1/user/password/verify", { password });
};
exports.getUserInfo = getUserInfo;
exports.login = login;
exports.logout = logout;
exports.updateUserInfo = updateUserInfo;
exports.verifyPassword = verifyPassword;
