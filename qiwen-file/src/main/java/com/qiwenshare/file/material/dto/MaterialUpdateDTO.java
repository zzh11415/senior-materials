package com.qiwenshare.file.material.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 * 编辑资料元数据
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MaterialUpdateDTO {
    private String title;
    private Long courseId;
    private Integer type;
    private String major;
    private String grade;
    private String description;
}
