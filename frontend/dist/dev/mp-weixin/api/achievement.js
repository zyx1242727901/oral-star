"use strict";
const api_request = require("./request.js");
const getAchievements = (childId) => {
  return api_request.request.get(`/api/achievement/list/${childId}`);
};
const getAchievementProgress = (childId) => {
  return api_request.request.get(`/api/achievement/progress/${childId}`);
};
const claimAchievementReward = (achievementId) => {
  return api_request.request.post(`/api/achievement/claim/${achievementId}`);
};
exports.claimAchievementReward = claimAchievementReward;
exports.getAchievementProgress = getAchievementProgress;
exports.getAchievements = getAchievements;
