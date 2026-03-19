package com.oralstar.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.oralstar.dto.AnswerResultResponse;
import com.oralstar.dto.GenerateQuestionRequest;
import com.oralstar.dto.QuestionResponse;
import com.oralstar.dto.SubmitAnswerRequest;
import com.oralstar.entity.Child;
import com.oralstar.entity.Question;
import com.oralstar.entity.WrongQuestion;
import com.oralstar.mapper.ChildMapper;
import com.oralstar.mapper.WrongQuestionMapper;
import com.oralstar.service.QuestionService;
import com.oralstar.utils.AnswerComparator;
import com.oralstar.utils.MathQuestionGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 题目服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionServiceImpl implements QuestionService {

    private final ChildMapper childMapper;
    private final WrongQuestionMapper wrongQuestionMapper;

    /**
     * 题目缓存（题目ID -> 题目实体，包含答案）
     * 用于后续答案校验
     */
    private static final Map<String, Question> QUESTION_CACHE = new ConcurrentHashMap<>();

    /**
     * 生成题目
     *
     * @param request 生成题目请求
     * @return 题目响应
     */
    @Override
    public QuestionResponse generateQuestions(GenerateQuestionRequest request) {
        log.info("开始生成题目, childId={}, count={}", request.getChildId(), request.getCount());

        // 1. 查询孩子信息
        Child child = childMapper.selectById(request.getChildId());
        if (child == null) {
            log.error("孩子档案不存在, childId={}", request.getChildId());
            throw new RuntimeException("孩子档案不存在");
        }

        // 2. 查询错题库
        List<WrongQuestion> wrongQuestions = getWrongQuestions(request.getChildId());

        // 3. 计算题型比例
        int totalCount = request.getCount();
        int newQuestionCount = calculateNewQuestionCount(totalCount, wrongQuestions.size());
        int wrongQuestionCount = calculateWrongQuestionCount(totalCount, wrongQuestions.size());
        int weakQuestionCount = totalCount - newQuestionCount - wrongQuestionCount;

        log.info("题型分配: 新题={}, 错题复习={}, 薄弱点强化={}", newQuestionCount, wrongQuestionCount, weakQuestionCount);

        // 4. 生成题目列表
        List<Question> questions = new ArrayList<>();

        // 4.1 生成新题
        if (newQuestionCount > 0) {
            List<Question> newQuestions = MathQuestionGenerator.generateQuestions(
                    child.getGrade(),
                    child.getDifficulty(),
                    newQuestionCount,
                    child.getId()
            );
            questions.addAll(newQuestions);
        }

        // 4.2 从错题库中选取错题复习
        if (wrongQuestionCount > 0 && !wrongQuestions.isEmpty()) {
            int count = Math.min(wrongQuestionCount, wrongQuestions.size());
            List<Question> reviewQuestions = convertWrongQuestionsToQuestions(
                    wrongQuestions.subList(0, count),
                    child.getId()
            );
            questions.addAll(reviewQuestions);
        }

        // 4.3 生成薄弱点强化题（简化处理：生成新题）
        if (weakQuestionCount > 0) {
            List<Question> weakQuestions = MathQuestionGenerator.generateQuestions(
                    child.getGrade(),
                    child.getDifficulty(),
                    weakQuestionCount,
                    child.getId()
            );
            weakQuestions.forEach(q -> q.setSource("weak"));
            questions.addAll(weakQuestions);
        }

        // 5. 将题目存入缓存（包含答案）
        for (Question question : questions) {
            QUESTION_CACHE.put(question.getId(), question);
        }

        log.info("题目生成完成, 总数={}", questions.size());

        // 6. 转换为响应DTO（不包含答案）
        return QuestionResponse.builder()
                .questions(questions.stream()
                        .map(q -> QuestionResponse.QuestionItem.builder()
                                .id(q.getId())
                                .content(q.getContent())
                                .type(q.getType())
                                .difficulty(q.getDifficulty())
                                .build())
                        .collect(Collectors.toList()))
                .build();
    }

    /**
     * 提交答案
     *
     * @param request 提交答案请求
     * @return 答案结果响应
     */
    @Override
    public AnswerResultResponse submitAnswer(SubmitAnswerRequest request) {
        log.info("收到提交答案请求, questionId={}, childId={}, answer={}", 
                request.getQuestionId(), request.getChildId(), request.getAnswer());

        // 1. 从缓存中获取题目
        Question question = QUESTION_CACHE.get(request.getQuestionId());
        if (question == null) {
            log.error("题目不存在, questionId={}", request.getQuestionId());
            throw new RuntimeException("题目不存在");
        }

        // 2. 比较答案
        boolean isCorrect = AnswerComparator.isAnswerEqual(request.getAnswer(), question.getAnswer());
        log.info("答案比较结果: userAnswer={}, correctAnswer={}, isCorrect={}", 
                request.getAnswer(), question.getAnswer(), isCorrect);

        // 3. 计算经验值
        Integer expEarned = isCorrect ? 10 : 0;

        // 4. 处理错题逻辑
        if (isCorrect) {
            // 答对：检查是否需要从错题库移出
            handleCorrectAnswer(request.getChildId(), question);
        } else {
            // 答错：记录到错题库
            handleWrongAnswer(request.getChildId(), question, request.getAnswer());
        }

        // 5. 从缓存中移除题目
        removeQuestionFromCache(request.getQuestionId());

        // 6. 返回结果
        return AnswerResultResponse.builder()
                .isCorrect(isCorrect)
                .correctAnswer(question.getAnswer())
                .expEarned(expEarned)
                .build();
    }

    /**
     * 处理答对的情况
     * 检查是否需要从错题库移出（连续2次答对）
     */
    private void handleCorrectAnswer(Long childId, Question question) {
        // 查询错题库中是否存在该题目
        LambdaQueryWrapper<WrongQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WrongQuestion::getChildId, childId)
                .eq(WrongQuestion::getContent, question.getContent())
                .eq(WrongQuestion::getType, question.getType())
                .eq(WrongQuestion::getIsMastered, false);
        
        WrongQuestion wrongQuestion = wrongQuestionMapper.selectOne(wrapper);
        
        if (wrongQuestion != null) {
            // 错题答对：增加连续答对次数
            Integer currentCount = wrongQuestion.getConsecutiveCorrectCount();
            if (currentCount == null) {
                currentCount = 0;
            }
            int newCount = currentCount + 1;
            wrongQuestion.setConsecutiveCorrectCount(newCount);
            wrongQuestion.setLastCorrectTime(LocalDateTime.now());
            wrongQuestion.setUpdatedAt(LocalDateTime.now());
            
            // 连续2次答对则标记为已掌握
            if (newCount >= 2) {
                wrongQuestion.setIsMastered(true);
                log.info("错题连续答对2次，已标记为掌握, childId={}, content={}", childId, question.getContent());
            } else {
                log.info("错题答对，连续答对次数={}, childId={}, content={}", newCount, childId, question.getContent());
            }
            
            wrongQuestionMapper.updateById(wrongQuestion);
        }
    }

    /**
     * 处理答错的情况
     * 加入错题库或增加错误次数
     */
    private void handleWrongAnswer(Long childId, Question question, String userAnswer) {
        // 查询错题库中是否已存在该题目
        LambdaQueryWrapper<WrongQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WrongQuestion::getChildId, childId)
                .eq(WrongQuestion::getContent, question.getContent())
                .eq(WrongQuestion::getType, question.getType())
                .eq(WrongQuestion::getDifficulty, question.getDifficulty());
        
        WrongQuestion wrongQuestion = wrongQuestionMapper.selectOne(wrapper);
        
        if (wrongQuestion != null) {
            // 已存在：增加错误次数，更新最后错误时间，重置连续答对次数
            wrongQuestion.setWrongCount(wrongQuestion.getWrongCount() + 1);
            wrongQuestion.setUserAnswer(userAnswer);
            wrongQuestion.setLastWrongAt(LocalDateTime.now());
            wrongQuestion.setConsecutiveCorrectCount(0); // 答错时重置连续答对次数
            wrongQuestion.setUpdatedAt(LocalDateTime.now());
            wrongQuestionMapper.updateById(wrongQuestion);
            log.info("错题已存在，增加错误次数并重置连续答对次数, childId={}, content={}, wrongCount={}", 
                    childId, question.getContent(), wrongQuestion.getWrongCount());
        } else {
            // 不存在：新增错题记录
            wrongQuestion = new WrongQuestion();
            wrongQuestion.setChildId(childId);
            wrongQuestion.setContent(question.getContent());
            wrongQuestion.setType(question.getType());
            wrongQuestion.setDifficulty(question.getDifficulty());
            wrongQuestion.setCorrectAnswer(question.getAnswer());
            wrongQuestion.setUserAnswer(userAnswer);
            wrongQuestion.setWrongCount(1);
            wrongQuestion.setLastWrongAt(LocalDateTime.now());
            wrongQuestion.setConsecutiveCorrectCount(0); // 初始化连续答对次数为0
            wrongQuestion.setIsMastered(false);
            wrongQuestion.setCreatedAt(LocalDateTime.now());
            wrongQuestion.setUpdatedAt(LocalDateTime.now());
            wrongQuestionMapper.insert(wrongQuestion);
            log.info("新增错题记录, childId={}, content={}", childId, question.getContent());
        }
    }

    /**
     * 根据题目ID获取题目（包含答案，用于校验）
     *
     * @param questionId 题目ID
     * @return 题目实体（包含答案）
     */
    @Override
    public Question getQuestionById(String questionId) {
        return QUESTION_CACHE.get(questionId);
    }

    /**
     * 从缓存中移除题目（答题完成后清理）
     *
     * @param questionId 题目ID
     */
    @Override
    public void removeQuestionFromCache(String questionId) {
        QUESTION_CACHE.remove(questionId);
        log.debug("已从缓存中移除题目, questionId={}", questionId);
    }

    /**
     * 查询孩子的错题
     *
     * @param childId 孩子ID
     * @return 错题列表
     */
    private List<WrongQuestion> getWrongQuestions(Long childId) {
        LambdaQueryWrapper<WrongQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WrongQuestion::getChildId, childId)
                .eq(WrongQuestion::getIsMastered, false)
                .orderByDesc(WrongQuestion::getLastWrongAt);
        return wrongQuestionMapper.selectList(wrapper);
    }

    /**
     * 计算新题数量
     * 
     * @param totalCount 总题数
     * @param wrongCount 错题数量
     * @return 新题数量
     */
    private int calculateNewQuestionCount(int totalCount, int wrongCount) {
        if (wrongCount == 0) {
            // 错题库为空时100%新题
            return totalCount;
        }
        // 70%新题
        return (int) (totalCount * 0.7);
    }

    /**
     * 计算错题复习数量
     * 
     * @param totalCount 总题数
     * @param wrongCount 错题数量
     * @return 错题复习数量
     */
    private int calculateWrongQuestionCount(int totalCount, int wrongCount) {
        if (wrongCount == 0) {
            // 错题库为空时0%错题
            return 0;
        }
        // 20%错题复习
        int count = (int) (totalCount * 0.2);
        return Math.min(count, wrongCount);
    }

    /**
     * 将错题转换为题目对象
     * 
     * @param wrongQuestions 错题列表
     * @param childId 孩子ID
     * @return 题目列表
     */
    private List<Question> convertWrongQuestionsToQuestions(List<WrongQuestion> wrongQuestions, Long childId) {
        return wrongQuestions.stream()
                .map(wq -> Question.builder()
                        .id(UUID.randomUUID().toString())
                        .content(wq.getContent())
                        .type(wq.getType())
                        .difficulty(wq.getDifficulty())
                        .answer(wq.getCorrectAnswer())
                        .source("wrong")
                        .childId(childId)
                        .createdAt(System.currentTimeMillis())
                        .build())
                .collect(Collectors.toList());
    }
}