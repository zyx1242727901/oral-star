package com.oralstar.utils;

import com.oralstar.entity.Question;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * 数学题目生成器
 * 根据年级和难度生成数学题
 */
@Slf4j
public class MathQuestionGenerator {

    /**
     * 题目类型枚举
     */
    public enum QuestionType {
        ADD("加法"),
        SUB("减法"),
        MUL("乘法"),
        DIV("除法"),
        DECIMAL_ADD("小数加法"),
        DECIMAL_SUB("小数减法"),
        FRACTION_ADD("分数加法"),
        FRACTION_SUB("分数减法");

        private final String description;

        QuestionType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 年级对应的题目范围
     */
    private static final Map<Integer, List<QuestionType>> GRADE_QUESTION_TYPES = new HashMap<>();

    static {
        // 一年级：10以内加减法
        GRADE_QUESTION_TYPES.put(1, Arrays.asList(QuestionType.ADD, QuestionType.SUB));

        // 二年级：100以内加减法、表内乘除法
        GRADE_QUESTION_TYPES.put(2, Arrays.asList(
                QuestionType.ADD, QuestionType.SUB,
                QuestionType.MUL, QuestionType.DIV
        ));

        // 三年级：万以内加减法、多位数乘除法
        GRADE_QUESTION_TYPES.put(3, Arrays.asList(
                QuestionType.ADD, QuestionType.SUB,
                QuestionType.MUL, QuestionType.DIV
        ));

        // 四年级：小数加减法、四则混合运算
        GRADE_QUESTION_TYPES.put(4, Arrays.asList(
                QuestionType.ADD, QuestionType.SUB,
                QuestionType.DECIMAL_ADD, QuestionType.DECIMAL_SUB
        ));

        // 五年级：分数加减法、小数乘除法
        GRADE_QUESTION_TYPES.put(5, Arrays.asList(
                QuestionType.ADD, QuestionType.SUB,
                QuestionType.MUL, QuestionType.DIV,
                QuestionType.DECIMAL_ADD, QuestionType.DECIMAL_SUB,
                QuestionType.FRACTION_ADD, QuestionType.FRACTION_SUB
        ));
    }

    /**
     * 生成题目
     *
     * @param grade      年级
     * @param difficulty 难度
     * @param count      生成数量
     * @param childId    孩子ID
     * @return 题目列表
     */
    public static List<Question> generateQuestions(Integer grade, String difficulty, Integer count, Long childId) {
        List<Question> questions = new ArrayList<>();
        Set<String> questionContents = new HashSet<>();

        List<QuestionType> availableTypes = GRADE_QUESTION_TYPES.getOrDefault(grade, GRADE_QUESTION_TYPES.get(1));

        for (int i = 0; i < count; i++) {
            Question question = generateSingleQuestion(grade, difficulty, availableTypes, childId);

            // 去重检查
            int retryCount = 0;
            while (questionContents.contains(question.getContent()) && retryCount < 10) {
                question = generateSingleQuestion(grade, difficulty, availableTypes, childId);
                retryCount++;
            }

            if (!questionContents.contains(question.getContent())) {
                questions.add(question);
                questionContents.add(question.getContent());
            }
        }

        return questions;
    }

    /**
     * 生成单个题目
     */
    private static Question generateSingleQuestion(Integer grade, String difficulty, List<QuestionType> availableTypes, Long childId) {
        Random random = new Random();
        QuestionType type = availableTypes.get(random.nextInt(availableTypes.size()));

        switch (type) {
            case ADD:
                return generateAddition(grade, difficulty, childId);
            case SUB:
                return generateSubtraction(grade, difficulty, childId);
            case MUL:
                return generateMultiplication(grade, difficulty, childId);
            case DIV:
                return generateDivision(grade, difficulty, childId);
            case DECIMAL_ADD:
                return generateDecimalAddition(grade, difficulty, childId);
            case DECIMAL_SUB:
                return generateDecimalSubtraction(grade, difficulty, childId);
            case FRACTION_ADD:
                return generateFractionAddition(grade, difficulty, childId);
            case FRACTION_SUB:
                return generateFractionSubtraction(grade, difficulty, childId);
            default:
                return generateAddition(grade, difficulty, childId);
        }
    }

    /**
     * 生成加法题
     */
    private static Question generateAddition(Integer grade, String difficulty, Long childId) {
        Random random = new Random();
        int a, b, result;

        switch (grade) {
            case 1:
                // 一年级：10以内
                a = random.nextInt(10);
                b = random.nextInt(10 - a);
                break;
            case 2:
                // 二年级：100以内
                a = random.nextInt(100);
                b = random.nextInt(100 - a);
                break;
            case 3:
                // 三年级：万以内
                a = random.nextInt(10000);
                b = random.nextInt(10000 - a);
                break;
            default:
                a = random.nextInt(100);
                b = random.nextInt(100 - a);
        }

        result = a + b;

        return Question.builder()
                .id(UUID.randomUUID().toString())
                .content(a + " + " + b + " = ?")
                .type("add")
                .type(QuestionType.ADD.getDescription())
                .difficulty(difficulty)
                .answer(String.valueOf(result))
                .source("new")
                .childId(childId)
                .createdAt(System.currentTimeMillis())
                .build();
    }

    /**
     * 生成减法题
     */
    private static Question generateSubtraction(Integer grade, String difficulty, Long childId) {
        Random random = new Random();
        int a, b, result;

        switch (grade) {
            case 1:
                // 一年级：10以内
                a = random.nextInt(10) + 1;
                b = random.nextInt(a);
                break;
            case 2:
                // 二年级：100以内
                a = random.nextInt(100) + 1;
                b = random.nextInt(a);
                break;
            case 3:
                // 三年级：万以内
                a = random.nextInt(10000) + 1;
                b = random.nextInt(a);
                break;
            default:
                a = random.nextInt(100) + 1;
                b = random.nextInt(a);
        }

        result = a - b;

        return Question.builder()
                .id(UUID.randomUUID().toString())
                .content(a + " - " + b + " = ?")
                .type("sub")
                .type(QuestionType.SUB.getDescription())
                .difficulty(difficulty)
                .answer(String.valueOf(result))
                .source("new")
                .childId(childId)
                .createdAt(System.currentTimeMillis())
                .build();
    }

    /**
     * 生成乘法题
     */
    private static Question generateMultiplication(Integer grade, String difficulty, Long childId) {
        Random random = new Random();
        int a, b, result;

        if (grade == 2) {
            // 二年级：表内乘法（九九乘法表）
            a = random.nextInt(9) + 1;
            b = random.nextInt(9) + 1;
        } else if (grade == 3) {
            // 三年级：多位数乘法
            a = random.nextInt(100) + 1;
            b = random.nextInt(10) + 1;
        } else {
            a = random.nextInt(9) + 1;
            b = random.nextInt(9) + 1;
        }

        result = a * b;

        return Question.builder()
                .id(UUID.randomUUID().toString())
                .content(a + " × " + b + " = ?")
                .type("mul")
                .type(QuestionType.MUL.getDescription())
                .difficulty(difficulty)
                .answer(String.valueOf(result))
                .source("new")
                .childId(childId)
                .createdAt(System.currentTimeMillis())
                .build();
    }

    /**
     * 生成除法题
     */
    private static Question generateDivision(Integer grade, String difficulty, Long childId) {
        Random random = new Random();
        int a, b, result;

        if (grade == 2) {
            // 二年级：表内除法
            b = random.nextInt(9) + 1;
            result = random.nextInt(9) + 1;
            a = b * result;
        } else if (grade == 3) {
            // 三年级：多位数除法
            b = random.nextInt(10) + 1;
            result = random.nextInt(100) + 1;
            a = b * result;
        } else {
            b = random.nextInt(9) + 1;
            result = random.nextInt(9) + 1;
            a = b * result;
        }

        return Question.builder()
                .id(UUID.randomUUID().toString())
                .content(a + " ÷ " + b + " = ?")
                .type("div")
                .type(QuestionType.DIV.getDescription())
                .difficulty(difficulty)
                .answer(String.valueOf(result))
                .source("new")
                .childId(childId)
                .createdAt(System.currentTimeMillis())
                .build();
    }

    /**
     * 生成小数加法题
     */
    private static Question generateDecimalAddition(Integer grade, String difficulty, Long childId) {
        Random random = new Random();
        BigDecimal a = new BigDecimal(random.nextInt(100) + random.nextDouble())
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal b = new BigDecimal(random.nextInt(100) + random.nextDouble())
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal result = a.add(b).setScale(2, RoundingMode.HALF_UP);

        return Question.builder()
                .id(UUID.randomUUID().toString())
                .content(a + " + " + b + " = ?")
                .type("decimal_add")
                .type(QuestionType.DECIMAL_ADD.getDescription())
                .difficulty(difficulty)
                .answer(result.stripTrailingZeros().toPlainString())
                .source("new")
                .childId(childId)
                .createdAt(System.currentTimeMillis())
                .build();
    }

    /**
     * 生成小数减法题
     */
    private static Question generateDecimalSubtraction(Integer grade, String difficulty, Long childId) {
        Random random = new Random();
        BigDecimal a = new BigDecimal(random.nextInt(100) + 10 + random.nextDouble())
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal b = new BigDecimal(random.nextInt(100) + random.nextDouble())
                .setScale(2, RoundingMode.HALF_UP);

        if (a.compareTo(b) < 0) {
            BigDecimal temp = a;
            a = b;
            b = temp;
        }

        BigDecimal result = a.subtract(b).setScale(2, RoundingMode.HALF_UP);

        return Question.builder()
                .id(UUID.randomUUID().toString())
                .content(a + " - " + b + " = ?")
                .type("decimal_sub")
                .type(QuestionType.DECIMAL_SUB.getDescription())
                .difficulty(difficulty)
                .answer(result.stripTrailingZeros().toPlainString())
                .source("new")
                .childId(childId)
                .createdAt(System.currentTimeMillis())
                .build();
    }

    /**
     * 生成分数加法题
     */
    private static Question generateFractionAddition(Integer grade, String difficulty, Long childId) {
        Random random = new Random();
        int a1 = random.nextInt(9) + 1;
        int a2 = random.nextInt(9) + 1;
        int b1 = random.nextInt(9) + 1;
        int b2 = random.nextInt(9) + 1;

        // 计算通分
        int denominator = a2 * b2;
        int numerator = a1 * b2 + b1 * a2;

        // 约分
        int gcd = gcd(numerator, denominator);
        numerator /= gcd;
        denominator /= gcd;

        String answer;
        if (denominator == 1) {
            answer = String.valueOf(numerator);
        } else {
            answer = numerator + "/" + denominator;
        }

        return Question.builder()
                .id(UUID.randomUUID().toString())
                .content(a1 + "/" + a2 + " + " + b1 + "/" + b2 + " = ?")
                .type("fraction_add")
                .type(QuestionType.FRACTION_ADD.getDescription())
                .difficulty(difficulty)
                .answer(answer)
                .source("new")
                .childId(childId)
                .createdAt(System.currentTimeMillis())
                .build();
    }

    /**
     * 生成分数减法题
     */
    private static Question generateFractionSubtraction(Integer grade, String difficulty, Long childId) {
        Random random = new Random();
        int a1 = random.nextInt(9) + 1;
        int a2 = random.nextInt(9) + 1;
        int b1 = random.nextInt(9) + 1;
        int b2 = random.nextInt(9) + 1;

        // 计算通分
        int denominator = a2 * b2;
        int numerator = a1 * b2 - b1 * a2;

        // 确保结果为正数
        if (numerator < 0) {
            numerator = -numerator;
        }

        // 约分
        int gcd = gcd(numerator, denominator);
        numerator /= gcd;
        denominator /= gcd;

        String answer;
        if (denominator == 1) {
            answer = String.valueOf(numerator);
        } else {
            answer = numerator + "/" + denominator;
        }

        return Question.builder()
                .id(UUID.randomUUID().toString())
                .content(a1 + "/" + a2 + " - " + b1 + "/" + b2 + " = ?")
                .type("fraction_sub")
                .type(QuestionType.FRACTION_SUB.getDescription())
                .difficulty(difficulty)
                .answer(answer)
                .source("new")
                .childId(childId)
                .createdAt(System.currentTimeMillis())
                .build();
    }

    /**
     * 计算最大公约数
     */
    private static int gcd(int a, int b) {
        while (b != 0) {
            int temp = b;
            b = a % b;
            a = temp;
        }
        return a;
    }
}
