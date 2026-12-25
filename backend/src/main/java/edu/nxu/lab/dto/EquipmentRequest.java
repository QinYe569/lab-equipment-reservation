package edu.nxu.lab.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class EquipmentRequest {

    @NotBlank(message = "设备名称不能为空")
    @Size(max = 100, message = "设备名称不能超过 100 个字符")
    private String name;

    @NotBlank(message = "设备编号不能为空")
    @Size(max = 50, message = "设备编号不能超过 50 个字符")
    private String code;

    @NotBlank(message = "设备状态不能为空")
    private String status;

    @Size(max = 500, message = "设备说明不能超过 500 个字符")
    private String description;

    // 图片只传相对路径，由 /api/upload 返回
    private String imagePath;

    @NotNull(message = "所属实验室不能为空")
    private Long labId;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public Long getLabId() {
        return labId;
    }

    public void setLabId(Long labId) {
        this.labId = labId;
    }
}
