
package com.oralstar.controller;

import com.oralstar.common.ApiResponse;
import com.oralstar.dto.GeneratePdfRequest;
import com.oralstar.dto.PdfResponse;
import com.oralstar.service.PdfService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;

/**
 * PDF控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/pdf")
@RequiredArgsConstructor
public class PdfController {

    private final PdfService pdfService;

    /**
     * 生成PDF练习题
     * POST /api/v1/pdf/generate
     */
    @PostMapping("/generate")
    public ApiResponse<PdfResponse> generatePdf(
            @Valid @RequestBody GeneratePdfRequest request,
            HttpServletRequest httpRequest) {
        
        // 从JWT拦截器获取userOpenid
        String userOpenid = (String) httpRequest.getAttribute("userOpenid");
        if (userOpenid == null || userOpenid.isEmpty()) {
            return ApiResponse.error(401, "未登录或登录已过期");
        }

        try {
            PdfResponse response = pdfService.generatePdf(userOpenid, request);
            return ApiResponse.success(response);
        } catch (RuntimeException e) {
            log.error("生成PDF失败: {}", e.getMessage());
            return ApiResponse.error(400, e.getMessage());
        }
    }

    /**
     * 获取今日剩余PDF生成次数
     * GET /api/v1/pdf/remaining-count
     */
    @GetMapping("/remaining-count")
    public ApiResponse<Integer> getRemainingCount(HttpServletRequest httpRequest) {
        String userOpenid = (String) httpRequest.getAttribute("userOpenid");
        if (userOpenid == null || userOpenid.isEmpty()) {
            return ApiResponse.error(401, "未登录或登录已过期");
        }

        int remainingCount = pdfService.getRemainingCount(userOpenid);
        return ApiResponse.success(remainingCount);
    }

    /**
     * 下载PDF文件
     * GET /api/v1/pdf/download/{fileName}
     */
    @GetMapping("/download/{fileName}")
    public ResponseEntity<Resource> downloadPdf(@PathVariable String fileName) {
        try {
            // 安全检查：防止路径遍历攻击
            if (fileName.contains("..") || fileName.contains("/") || fileName.contains("\\")) {
                return ResponseEntity.badRequest().build();
            }

            // 确保文件名以.pdf结尾
            if (!fileName.endsWith(".pdf")) {
                return ResponseEntity.badRequest().build();
            }

            File file = new File("./pdf-files/" + fileName);
            if (!file.exists()) {
                return ResponseEntity.notFound().build();
            }

            Resource resource = new FileSystemResource(file);

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                    .body(resource);

        } catch (Exception e) {
            log.error("下载PDF失败: {}", e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }
}
