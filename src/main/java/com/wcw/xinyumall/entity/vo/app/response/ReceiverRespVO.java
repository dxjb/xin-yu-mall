package com.wcw.xinyumall.entity.vo.app.response;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ReceiverRespVO {
    private Long id;
    private String name;
    private String phone;
    private String address;
    private Integer selected;
}
