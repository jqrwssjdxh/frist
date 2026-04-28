package com.apple.fruit.dto;

import lombok.Data;

@Data
public class UserQueryDTO {

    private String username;

    private String nickname;

    private String phone;

    private Integer status;

    private Integer pageNo = 1;

    private Integer pageSize = 20;
}
