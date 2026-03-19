
package com.oralstar.service.impl;

import com.itextpdf.io.font.PdfEncodings;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.oralstar.dto.GeneratePdfRequest;
import com.oralstar.dto.PdfResponse;
import com.oralstar.entity.Child;
import com.oralstar.entity.Question;
import com.oralstar.entity.User;
import com.oralstar.mapper.ChildMapper;
import com.oralstar.mapper.UserMapper;
import com.oralstar.service.PdfService;
import com.oralstar.utils.MathQuestionGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * PDF服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PdfServiceImpl implements PdfService {

    private final UserMapper userMapper;
    private final ChildMapper childMapper;

    /**
     * PDF存储目录
     */
    @Value("${pdf.storage.path:./pdf-files}")
    private String pdfStoragePath;

    /**
     * PDF下载URL前缀
     */
    @Value("${pdf.download.url-prefix:http://localhost:8080/api/v1/pdf/download/}")
    private String pdfDownloadUrlPrefix;

    /**
     * PDF过期时间（小时）
     */
    @Value("${pdf.expire.hours:24}")
    private int pdfExpireHours;

    /**
     * 免费用户每日PDF生成次数限制
     */
    private static final int FREE_USER_DAILY_LIMIT = 3;

    /**
     * 用户每日PDF生成次数记录（key: userOpenid_date, value: count）
     */
    private final Map<String, Integer> dailyPdfCountMap = new ConcurrentHashMap<>();

    /**
     * 等级称号映射
     */
    private static final Map<Integer, String> LEVEL_TITLES = Map.ofEntries(
            Map.entry(1, "数学小白"),
            Map.entry(2, "计算新手"),
            Map.entry(3, "算术学徒"),
            Map.entry(4, "数字达人"),
            Map.entry(5, "口算能手"),
            Map.entry(6, "速算高手"),
            Map.entry(7, "数学精英"),
            Map.entry(8, "计算大师"),
            Map.entry(9, "算术宗师"),
            Map.entry(10, "数学之神")
    );

    @Override
    public PdfResponse generatePdf(String userOpenid, GeneratePdfRequest request) {
        // 1. 获取用户信息
        User user = userMapper.selectByOpenid(userOpenid);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 2. 检查VIP状态和生成次数限制
        boolean isVip = checkVipStatus(user);
        if (!isVip) {
            int remainingCount = getRemainingCount(userOpenid);
            if (remainingCount <= 0) {
                throw new RuntimeException("今日免费生成次数已用完，请升级VIP获取无限次数");
            }
        }

        // 3. 获取孩子信息
        Child child = childMapper.selectById(request.getChildId());
        if (child == null) {
            throw new RuntimeException("孩子档案不存在");
        }
        if (!child.getUserOpenid().equals(userOpenid)) {
            throw new RuntimeException("无权访问该孩子档案");
        }

        // 4. 确定难度
        String difficulty = request.getDifficulty();
        if (difficulty == null || difficulty.isEmpty()) {
            difficulty = child.getDifficulty();
        }
        if (difficulty == null || difficulty.isEmpty()) {
            difficulty = "easy";
        }

        // 5. 生成题目
        List<Question> questions = MathQuestionGenerator.generateQuestions(
                child.getGrade(),
                difficulty,
                request.getQuestionCount(),
                child.getId()
        );

        // 6. 生成PDF文件
        String pdfFileName = generatePdfFile(questions, child, user, request, isVip);

        // 7. 更新生成次数（非VIP用户）
        if (!isVip) {
            incrementDailyCount(userOpenid);
        }

        // 8. 计算过期时间
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(pdfExpireHours);

        // 9. 构建响应
        return PdfResponse.builder()
                .pdfUrl(pdfDownloadUrlPrefix + pdfFileName)
                .expiresAt(expiresAt.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                .remainingCount(isVip ? -1 : getRemainingCount(userOpenid))
                .isVip(isVip)
                .build();
    }

    @Override
    public int getRemainingCount(String userOpenid) {
        User user = userMapper.selectByOpenid(userOpenid);
        if (user != null && checkVipStatus(user)) {
            return -1; // VIP用户无限制
        }

        String key = getDailyCountKey(userOpenid);
        int usedCount = dailyPdfCountMap.getOrDefault(key, 0);
        return Math.max(0, FREE_USER_DAILY_LIMIT - usedCount);
    }

    /**
     * 检查用户VIP状态
     */
    private boolean checkVipStatus(User user) {
        if (user.getIsVip() == null || !user.getIsVip()) {
            return false;
        }
        if (user.getVipExpireTime() == null) {
            return false;
        }
        return user.getVipExpireTime().isAfter(LocalDateTime.now());
    }

    /**
     * 获取每日计数key
     */
    private String getDailyCountKey(String userOpenid) {
        return userOpenid + "_" + LocalDate.now().toString();
    }

    /**
     * 增加每日生成次数
     */
    private void incrementDailyCount(String userOpenid) {
        String key = getDailyCountKey(userOpenid);
        dailyPdfCountMap.merge(key, 1, Integer::sum);
    }

    /**
     * 生成PDF文件
     */
    private String generatePdfFile(List<Question> questions, Child child, User user,
                                   GeneratePdfRequest request, boolean isVip) {
        // 确保存储目录存在
        File storageDir = new File(pdfStoragePath);
        if (!storageDir.exists()) {
            storageDir.mkdirs();
        }

        // 生成文件名
        String fileName = UUID.randomUUID().toString() + ".pdf";
        String filePath = pdfStoragePath + File.separator + fileName;

        try {
            // 确定页面方向
            PageSize pageSize = "horizontal".equals(request.getOrientation())
                    ? PageSize.A4.rotate()
                    : PageSize.A4;

            // 创建PDF文档
            PdfWriter writer = new PdfWriter(new FileOutputStream(filePath));
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc, pageSize);
            document.setMargins(36, 36, 36, 36);

            // 使用系统字体（支持中文）
            PdfFont font = PdfFontFactory.createFont("STSong-Light", "UniGB-UCS2-H");

            // 添加标题
            addTitle(document, font, child, isVip);

            // 添加题目表格
            addQuestionsTable(document, font, questions, request.getQuestionCount());

            // 如果需要答案页
            if (request.getIncludeAnswer() != null && request.getIncludeAnswer()) {
                // 新页面
                document.add(new Paragraph("\n").setFont(font));
                pdfDoc.addNewPage();

                // 添加答案页标题
                addAnswerTitle(document, font);

                // 添加答案表格
                addAnswersTable(document, font, questions);
            }

            document.close();
            log.info("PDF生成成功: {}", filePath);

        } catch (Exception e) {
            log.error("PDF生成失败", e);
            throw new RuntimeException("PDF生成失败: " + e.getMessage());
        }

        return fileName;
    }

    /**
     * 添加标题
     */
    private void addTitle(Document document, PdfFont font, Child child, boolean isVip) {
        // 主标题
        Paragraph title = new Paragraph("口算练习题")
                .setFont(font)
                .setFontSize(24)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER);
        document.add(title);

        // 副标题（孩子信息）
        StringBuilder subTitleText = new StringBuilder();
        subTitleText.append("姓名：").append(child.getName());
        subTitleText.append("    年级：").append(child.getGrade()).append("年级");

        // VIP用户显示等级和称号
        if (isVip && child.getLevel() != null) {
            String levelTitle = LEVEL_TITLES.getOrDefault(child.getLevel(), "数学小白");
            subTitleText.append("    等级：Lv.").append(child.getLevel());
            subTitleText.append(" ").append(levelTitle);
        }

        subTitleText.append("    日期：").append(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy年MM月dd日")));

        Paragraph subTitle = new Paragraph(subTitleText.toString())
                .setFont(font)
                .setFontSize(12)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(20);
        document.add(subTitle);
    }

    /**
     * 添加题目表格
     */
    private void addQuestionsTable(Document document, PdfFont font, List<Question> questions, int totalCount) {
        // 根据题目数量确定列数
        int columns = totalCount <= 20 ? 2 : (totalCount <= 50 ? 4 : 5);

        Table table = new Table(UnitValue.createPercentArray(columns))
                .useAllAvailableWidth();

        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            String questionText = (i + 1) + ". " + q.getContent().replace("= ?", "= ____");

            Cell cell = new Cell()
                    .add(new Paragraph(questionText).setFont(font).setFontSize(14))
                    .setPadding(10)
                    .setBorder(null);
            table.addCell(cell);
        }

        // 填充空单元格
        int remainder = questions.size() % columns;
        if (remainder != 0) {
            for (int i = 0; i < columns - remainder; i++) {
                table.addCell(new Cell().setBorder(null));
            }
        }

        document.add(table);
    }

    /**
     * 添加答案页标题
     */
    private void addAnswerTitle(Document document, PdfFont font) {
        Paragraph title = new Paragraph("参考答案")
                .setFont(font)
                .setFontSize(20)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(20);
        document.add(title);
    }

    /**
     * 添加答案表格
     */
    private void addAnswersTable(Document document, PdfFont font, List<Question> questions) {
        // 答案页使用更多列
        int columns = 5;

        Table table = new Table(UnitValue.createPercentArray(columns))
                .useAllAvailableWidth();

        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            String answerText = (i + 1) + ". " + q.getAnswer();

            Cell cell = new Cell()
                    .add(new Paragraph(answerText).setFont(font).setFontSize(12))
                    .setPadding(8)
                    .setBorder(null);
            table.addCell(cell);
        }

        // 填充空单元格
        int remainder = questions.size() % columns;
        if (remainder != 0) {
            for (int i = 0; i < columns - remainder; i++) {
                table.addCell(new Cell().setBorder(null));
            }
        }

        document.add(table);
    }
}
