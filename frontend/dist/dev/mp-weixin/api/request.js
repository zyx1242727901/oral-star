"use strict";
var __defProp = Object.defineProperty;
var __defNormalProp = (obj, key, value) => key in obj ? __defProp(obj, key, { enumerable: true, configurable: true, writable: true, value }) : obj[key] = value;
var __publicField = (obj, key, value) => {
  __defNormalProp(obj, typeof key !== "symbol" ? key + "" : key, value);
  return value;
};
const common_vendor = require("../common/vendor.js");
class Request {
  constructor() {
    __publicField(this, "baseURL");
    __publicField(this, "requestInterceptors", []);
    __publicField(this, "responseInterceptors", []);
    this.baseURL = "http://localhost:8080/api";
  }
  /**
   * 添加请求拦截器
   */
  addRequestInterceptor(interceptor) {
    this.requestInterceptors.push(interceptor);
  }
  /**
   * 添加响应拦截器
   */
  addResponseInterceptor(interceptor) {
    this.responseInterceptors.push(interceptor);
  }
  /**
   * 发送请求
   */
  request(config) {
    let finalConfig = { ...config };
    for (const interceptor of this.requestInterceptors) {
      finalConfig = interceptor(finalConfig);
    }
    return new Promise((resolve, reject) => {
      common_vendor.index.request({
        url: this.baseURL + finalConfig.url,
        method: finalConfig.method || "GET",
        data: finalConfig.data,
        header: {
          "Content-Type": "application/json",
          ...finalConfig.header
        },
        timeout: finalConfig.timeout || 3e4,
        success: (res) => {
          let response = res;
          for (const interceptor of this.responseInterceptors) {
            response = interceptor(response);
          }
          resolve(response.data);
        },
        fail: (err) => {
          reject(err);
        }
      });
    });
  }
  /**
   * GET 请求
   */
  get(url, data) {
    return this.request({ url, method: "GET", data });
  }
  /**
   * POST 请求
   */
  post(url, data) {
    return this.request({ url, method: "POST", data });
  }
  /**
   * PUT 请求
   */
  put(url, data) {
    return this.request({ url, method: "PUT", data });
  }
  /**
   * DELETE 请求
   */
  delete(url, data) {
    return this.request({ url, method: "DELETE", data });
  }
}
const request = new Request();
request.addRequestInterceptor((config) => {
  const token = common_vendor.index.getStorageSync("token");
  if (token) {
    config.header = {
      ...config.header,
      "Authorization": `Bearer ${token}`
    };
  }
  return config;
});
request.addResponseInterceptor((response) => {
  if (response.statusCode >= 200 && response.statusCode < 300) {
    return response;
  }
  if (response.statusCode === 401) {
    common_vendor.index.showToast({
      title: "登录已过期，请重新登录",
      icon: "none"
    });
    common_vendor.index.navigateTo({ url: "/pages/login/index" });
  }
  return response;
});
exports.request = request;
