package com.oralstar.utils;

import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 答案比较工具类
 * 支持整数、小数、分数的比较
 */
@Slf4j
public class AnswerComparator {

    /**
     * 比较两个答案是否相等
     *
     * @param answer1    答案1（用户答案或正确答案）
     * @param answer2    答案2（用户答案或正确答案）
     * @return 是否相等
     */
    public static boolean isAnswerEqual(String answer1, String answer2) {
        if (answer1 == null || answer2 == null) {
            return false;
        }

        // 去除前后空格
        String a1 = answer1.trim();
        String a2 = answer2.trim();

        // 如果完全相同，直接返回
        if (a1.equals(a2)) {
            return true;
        }

        // 尝试按不同格式比较
        // 1. 都是整数
        if (isInteger(a1) && isInteger(a2)) {
            return parseInteger(a1).equals(parseInteger(a2));
        }

        // 2. 都是小数
        if (isDecimal(a1) && isDecimal(a2)) {
            return compareDecimals(a1, a2);
        }

        // 3. 都是分数
        if (isFraction(a1) && isFraction(a2)) {
            return compareFractions(a1, a2);
        }

        // 4. 混合比较：整数与分数
        if (isInteger(a1) && isFraction(a2)) {
            return compareIntegerWithFraction(a1, a2);
        }
        if (isFraction(a1) && isInteger(a2)) {
            return compareIntegerWithFraction(a2, a1);
        }

        // 5. 混合比较：整数与小数
        if (isInteger(a1) && isDecimal(a2)) {
            return compareIntegerWithDecimal(a1, a2);
        }
        if (isDecimal(a1) && isInteger(a2)) {
            return compareIntegerWithDecimal(a2, a1);
        }

        // 6. 混合比较：小数与分数
        if (isDecimal(a1) && isFraction(a2)) {
            return compareDecimalWithFraction(a1, a2);
        }
        if (isFraction(a1) && isDecimal(a2)) {
            return compareDecimalWithFraction(a2, a1);
        }

        // 无法识别的格式，直接比较字符串
        log.warn("无法识别的答案格式: answer1={}, answer2={}", a1, a2);
        return false;
    }

    /**
     * 判断是否为整数
     */
    private static boolean isInteger(String str) {
        try {
            Integer.parseInt(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * 判断是否为小数
     */
    private static boolean isDecimal(String str) {
        return str.contains(".") && !str.contains("/");
    }

    /**
     * 判断是否为分数
     */
    private static boolean isFraction(String str) {
        return str.contains("/") && !str.contains(".");
    }

    /**
     * 解析整数
     */
    private static Integer parseInteger(String str) {
        return Integer.parseInt(str);
    }

    /**
     * 比较小数（精度到小数点后2位）
     */
    private static boolean compareDecimals(String d1, String d2) {
        try {
            BigDecimal bd1 = new BigDecimal(d1).setScale(2, RoundingMode.HALF_UP);
            BigDecimal bd2 = new BigDecimal(d2).setScale(2, RoundingMode.HALF_UP);
            return bd1.compareTo(bd2) == 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * 比较分数（约分后比较）
     */
    private static boolean compareFractions(String f1, String f2) {
        try {
            FractionResult r1 = parseFraction(f1);
            FractionResult r2 = parseFraction(f2);
            return r1.numerator.equals(r2.numerator) && r1.denominator.equals(r2.denominator);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 比较整数与分数
     */
    private static boolean compareIntegerWithFraction(String integerStr, String fractionStr) {
        try {
            FractionResult fr = parseFraction(fractionStr);
            // 如果分母为1，则等于分子
            if (fr.denominator.equals(1)) {
                return parseInteger(integerStr).equals(fr.numerator);
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 比较整数与小数
     */
    private static boolean compareIntegerWithDecimal(String integerStr, String decimalStr) {
        try {
            Integer intValue = parseInteger(integerStr);
            BigDecimal decimalValue = new BigDecimal(decimalStr).setScale(2, RoundingMode.HALF_UP);
            return decimalValue.compareTo(new BigDecimal(intValue)) == 0;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 比较小数与分数
     */
    private static boolean compareDecimalWithFraction(String decimalStr, String fractionStr) {
        try {
            // 将分数转换为小数进行比较
            FractionResult fr = parseFraction(fractionStr);
            BigDecimal fractionDecimal = new BigDecimal(fr.numerator)
                    .divide(new BigDecimal(fr.denominator), 2, RoundingMode.HALF_UP);
            BigDecimal decimalValue = new BigDecimal(decimalStr).setScale(2, RoundingMode.HALF_UP);
            return fractionDecimal.compareTo(decimalValue) == 0;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 解析分数并约分
     *
     * @param fractionStr 分数字符串，如 "2/4"
     * @return 约分后的分数结果
     */
    private static FractionResult parseFraction(String fractionStr) {
        String[] parts = fractionStr.split("/");
        if (parts.length != 2) {
            throw new IllegalArgumentException("无效的分数格式: " + fractionStr);
        }

        Integer numerator = Integer.parseInt(parts[0].trim());
        Integer denominator = Integer.parseInt(parts[1].trim());

        if (denominator == 0) {
            throw new IllegalArgumentException("分母不能为0");
        }

        // 计算最大公约数
        Integer gcd = gcd(numerator, denominator);

        // 约分
        numerator = numerator / gcd;
        denominator = denominator / gcd;

        // 处理符号：如果分母为负，将符号移到分子
        if (denominator < 0) {
            numerator = -numerator;
            denominator = -denominator;
        }

        return new FractionResult(numerator, denominator);
    }

    /**
     * 计算最大公约数（欧几里得算法）
     */
    private static Integer gcd(Integer a, Integer b) {
        a = Math.abs(a);
        b = Math.abs(b);
        while (b != 0) {
            Integer temp = b;
            b = a % b;
            a = temp;
        }
        return a;
    }

    /**
     * 分数结果内部类
     */
    private static class FractionResult {
        Integer numerator;   // 分子
        Integer denominator; // 分母

        FractionResult(Integer numerator, Integer denominator) {
            this.numerator = numerator;
            this.denominator = denominator;
        }
    }
}
