package com.oralstar.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.oralstar.dto.CreateChildRequest;
import com.oralstar.dto.ChildResponse;
import com.oralstar.dto.UpdateChildRequest;
import com.oralstar.dto.UpdateChildResponse;
import com.oralstar.entity.Child;
import com.oralstar.exception.BusinessException;
import com.oralstar.mapper.ChildMapper;
import com.oralstar.service.ChildService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * 孩子档案服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChildServiceImpl implements ChildService {

    private final ChildMapper childMapper;

    /**
     * 最大孩子数量限制
     */
    private static final int MAX_CHILDREN_COUNT = 3;

    /**
     * 主题色列表，用于多孩区分
     */
    private static final String[] THEME_COLORS = {
            "#FF6B6B", "#4ECDC4", "#45B7D1", "#96CEB4", "#FFEAA7", "#DDA0DD"
    };

    @Override
    @Transactional
    public ChildResponse createChild(String userOpenid, CreateChildRequest request) {
        // 1. 检查孩子数量是否超过限制
        int currentCount = childMapper.countByUserOpenid(userOpenid);
        if (currentCount >= MAX_CHILDREN_COUNT) {
            throw new BusinessException(400, "最多只能创建3个孩子档案");
        }

        // 2. 根据摸底测试结果计算推荐难度
        String difficulty = calculateDifficulty(request.getQuizResults(), request.getGrade());

        // 3. 创建孩子档案
        Child child = new Child();
        child.setUserOpenid(userOpenid);
        child.setName(request.getName());
        child.setGrade(request.getGrade());
        child.setDifficulty(difficulty);
        
        // 设置头像，如果未指定则随机分配
        if (request.getAvatarId() != null) {
            child.setAvatarId(request.getAvatarId());
        } else {
            child.setAvatarId(new Random().nextInt(12) + 1);
        }
        
        // 第一个孩子自动激活，后续孩子默认不激活
        child.setIsActive(currentCount == 0);
        child.setIsFrozen(false);
        child.setDailyTarget(20); // 默认每日目标20题
        child.setCreatedAt(LocalDateTime.now());
        
        // 设置主题色
        child.setThemeColor(THEME_COLORS[currentCount % THEME_COLORS.length]);
        
        // 初始等级和经验值
        child.setLevel(1);
        child.setExp(0);

        // 4. 保存到数据库
        childMapper.insert(child);
        
        log.info("创建孩子档案成功: userOpenid={}, childId={}, name={}, grade={}, difficulty={}",
                userOpenid, child.getId(), child.getName(), child.getGrade(), child.getDifficulty());

        return ChildResponse.fromEntity(child);
    }

    @Override
    public List<ChildResponse> getChildList(String userOpenid) {
        List<Child> children = childMapper.selectByUserOpenid(userOpenid);
        return children.stream()
                .map(ChildResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public ChildResponse getActiveChild(String userOpenid) {
        LambdaQueryWrapper<Child> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Child::getUserOpenid, userOpenid)
                .eq(Child::getIsActive, true);
        Child child = childMapper.selectOne(queryWrapper);
        return ChildResponse.fromEntity(child);
    }

    @Override
    @Transactional
    public ChildResponse switchActiveChild(String userOpenid, Long childId) {
        // 1. 验证孩子是否属于该用户
        Child targetChild = getChildByIdAndUser(userOpenid, childId);
        
        // 2. 检查是否被冻结
        if (targetChild.getIsFrozen()) {
            throw new BusinessException(400, "该孩子档案已被冻结，请升级VIP后解冻");
        }

        // 3. 将当前激活的孩子设为非激活
        LambdaUpdateWrapper<Child> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Child::getUserOpenid, userOpenid)
                .eq(Child::getIsActive, true)
                .set(Child::getIsActive, false);
        childMapper.update(null, updateWrapper);

        // 4. 将目标孩子设为激活
        targetChild.setIsActive(true);
        childMapper.updateById(targetChild);

        log.info("切换激活孩子成功: userOpenid={}, childId={}", userOpenid, childId);
        
        return ChildResponse.fromEntity(targetChild);
    }

    @Override
    @Transactional
    public ChildResponse updateChild(String userOpenid, Long childId, String name, Integer grade, Integer avatarId, Integer dailyTarget) {
        // 调用新方法，忽略gradeChanged标记
        UpdateChildRequest request = new UpdateChildRequest();
        request.setChildId(childId);
        request.setName(name);
        request.setGrade(grade);
        request.setAvatarId(avatarId);
        request.setDailyTarget(dailyTarget);
        return updateChildWithRequest(userOpenid, request);
    }

    @Override
    @Transactional
    public UpdateChildResponse updateChildWithRequest(String userOpenid, UpdateChildRequest request) {
        // 1. 验证孩子是否属于该用户
        Child child = getChildByIdAndUser(userOpenid, request.getChildId());
        
        // 记录原始年级，用于判断是否修改了年级
        Integer originalGrade = child.getGrade();
        boolean gradeChanged = false;

        // 2. 更新字段
        boolean updated = false;
        
        String name = request.getName();
        if (name != null && !name.isEmpty()) {
            // 验证姓名格式
            if (name.length() > 8) {
                throw new BusinessException(400, "孩子姓名最多8个字符");
            }
            if (!name.matches("^[\\u4e00-\\u9fa5a-zA-Z0-9]+$")) {
                throw new BusinessException(400, "姓名只能包含中文、英文、数字");
            }
            child.setName(name);
            updated = true;
        }
        
        Integer grade = request.getGrade();
        if (grade != null) {
            if (grade < 1 || grade > 5) {
                throw new BusinessException(400, "年级必须在1-5之间");
            }
            // 检查年级是否真的发生了变化
            if (!grade.equals(originalGrade)) {
                child.setGrade(grade);
                // 修改年级时自动调整difficulty
                String newDifficulty = "grade" + grade + "_normal";
                child.setDifficulty(newDifficulty);
                gradeChanged = true;
                log.info("年级变更，自动调整难度: childId={}, oldGrade={}, newGrade={}, newDifficulty={}", 
                        request.getChildId(), originalGrade, grade, newDifficulty);
            }
            updated = true;
        }
        
        Integer avatarId = request.getAvatarId();
        if (avatarId != null) {
            if (avatarId < 1 || avatarId > 12) {
                throw new BusinessException(400, "头像编号必须在1-12之间");
            }
            child.setAvatarId(avatarId);
            updated = true;
        }
        
        Integer dailyTarget = request.getDailyTarget();
        if (dailyTarget != null) {
            if (dailyTarget < 10 || dailyTarget > 100) {
                throw new BusinessException(400, "每日目标必须在10-100之间");
            }
            if (dailyTarget % 5 != 0) {
                throw new BusinessException(400, "每日目标必须是5的倍数");
            }
            child.setDailyTarget(dailyTarget);
            updated = true;
        }

        // 3. 保存更新
        if (updated) {
            childMapper.updateById(child);
            log.info("更新孩子信息成功: userOpenid={}, childId={}, gradeChanged={}", 
                    userOpenid, request.getChildId(), gradeChanged);
        }

        return UpdateChildResponse.fromEntity(child, gradeChanged);
    }

    @Override
    public int countChildren(String userOpenid) {
        return childMapper.countByUserOpenid(userOpenid);
    }

    @Override
    public boolean hasChildren(String userOpenid) {
        return childMapper.existsByUserOpenid(userOpenid);
    }

    /**
     * 根据摸底测试结果计算推荐难度
     *
     * @param quizResults 摸底测试结果
     * @param grade       年级
     * @return 推荐难度
     */
    private String calculateDifficulty(List<Boolean> quizResults, Integer grade) {
        // 统计正确数量
        long correctCount = quizResults.stream().filter(Boolean::booleanValue).count();
        
        // 根据正确数量和年级计算难度
        // 难度格式：grade{年级}_{难度等级}，如 grade1_easy, grade1_normal, grade1_hard
        String difficultyLevel;
        if (correctCount == 3) {
            // 全对 → 推荐较高难度
            difficultyLevel = "hard";
        } else if (correctCount == 2) {
            // 2对 → 推荐标准难度
            difficultyLevel = "normal";
        } else {
            // 1对或全错 → 推荐较低难度
            difficultyLevel = "easy";
        }
        
        return "grade" + grade + "_" + difficultyLevel;
    }

    /**
     * 根据ID和用户openid获取孩子，如果不存在或不属于该用户则抛出异常
     */
    private Child getChildByIdAndUser(String userOpenid, Long childId) {
        Child child = childMapper.selectById(childId);
        if (child == null) {
            throw new BusinessException(404, "孩子档案不存在");
        }
        if (!child.getUserOpenid().equals(userOpenid)) {
            throw new BusinessException(403, "无权操作该孩子档案");
        }
        return child;
    }

    @Override
    @Transactional
    public com.oralstar.dto.DeleteChildResponse deleteChild(String userOpenid, Long childId) {
        // 1. 验证孩子是否属于该用户
        Child targetChild = getChildByIdAndUser(userOpenid, childId);

        // 2. 检查孩子数量，至少保留一个
        int childCount = childMapper.countByUserOpenid(userOpenid);
        if (childCount <= 1) {
            throw new BusinessException(400, "至少保留一个孩子档案");
        }

        // 3. 检查是否是当前激活的孩子
        boolean wasActive = targetChild.getIsActive();
        Long switchedChildId = null;
        String switchedChildName = null;

        // 4. 删除孩子档案
        childMapper.deleteById(childId);
        log.info("删除孩子档案成功: userOpenid={}, childId={}", userOpenid, childId);

        // 5. 如果删除的是当前激活孩子，自动切换到其他孩子
        if (wasActive) {
            // 获取剩余的第一个孩子（按创建时间排序）
            LambdaQueryWrapper<Child> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Child::getUserOpenid, userOpenid)
                    .orderByAsc(Child::getCreatedAt)
                    .last("LIMIT 1");
            Child newActiveChild = childMapper.selectOne(queryWrapper);
            
            if (newActiveChild != null) {
                newActiveChild.setIsActive(true);
                childMapper.updateById(newActiveChild);
                switchedChildId = newActiveChild.getId();
                switchedChildName = newActiveChild.getName();
                log.info("自动切换激活孩子: newChildId={}, newChildName={}", switchedChildId, switchedChildName);
            }
        }

        // 6. 返回结果
        if (switchedChildId != null) {
            return com.oralstar.dto.DeleteChildResponse.success(switchedChildId, switchedChildName);
        } else {
            return com.oralstar.dto.DeleteChildResponse.success();
        }
    }
}
