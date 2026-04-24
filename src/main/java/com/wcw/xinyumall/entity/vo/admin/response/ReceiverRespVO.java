package com.wcw.xinyumall.entity.vo.admin.response;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ReceiverRespVO {
    private Long id;
    private String name;
    private String phone;
    private Long userId;
    private String address;
    private Integer selected;
}
