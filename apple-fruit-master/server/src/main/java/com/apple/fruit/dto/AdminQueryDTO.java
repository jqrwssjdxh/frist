package com.apple.fruit.dto;

import lombok.Data;

@Data
public class AdminQueryDTO {

    private String username;

    private String permissions;

    private Integer status;

    private Integer pageNo = 1;

    private Integer pageSize = 20;
}
