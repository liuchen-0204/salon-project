package com.salon.modules.appointment.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 创建预约请求
 */
@Data
public class AppointmentCreateDTO {

    @NotNull(message = "发型师ID不能为空")
    private Long stylistId;

    @NotNull(message = "服务ID不能为空")
    private Long serviceId;

    @NotNull(message = "预约时间不能为空")
    private LocalDateTime appointTime;

    private String remark;
}
