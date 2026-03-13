package com.mcserver.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class FaqRequest {
    @NotBlank(message = "问题不能为空")
    private String question;
    @NotBlank(message = "回答不能为空")
    private String answer;
    @NotBlank(message = "分类不能为空")
    private String category;
    private Integer sortOrder = 0;
    private Integer status = 1;
}
