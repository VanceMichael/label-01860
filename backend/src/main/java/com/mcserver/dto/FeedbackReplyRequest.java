package com.mcserver.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Data
public class FeedbackReplyRequest {
    @NotBlank(message = "回复内容不能为空")
    @Length(max = 1000, message = "回复内容不能超过1000字")
    private String reply;
    
    private Integer status;
}
