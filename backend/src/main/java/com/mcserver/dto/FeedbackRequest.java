package com.mcserver.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Data
public class FeedbackRequest {
    @NotBlank(message = "留言内容不能为空")
    @Length(max = 1000, message = "留言内容不能超过1000字")
    private String content;
    
    @Length(max = 200, message = "联系方式不能超过200字")
    private String contact;
}
