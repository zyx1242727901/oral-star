
package com.oralstar.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * PDF生成响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PdfResponse {
    
    /**
     * PDF下载URL
     */
    private String pdfUrl;
    
    /**
     * 过期时间（ISO 8601格式）
     */
    private String expiresAt;
    
    /**
     * 今日剩余生成次数（免费用户）
     */
    private Integer remainingCount;
    
    /**
     * 是否VIP用户
     */
    private Boolean isVip;
}
