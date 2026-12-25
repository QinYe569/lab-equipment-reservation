package edu.nxu.lab.dto;

import jakarta.validation.constraints.NotBlank;

public class AuditRequest {

    // 只允许 APPROVED 或 REJECTED
    @NotBlank(message = "审核结果不能为空")
    private String status;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
