package com.wcw.xinyumall.common.message;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockTaskMessage {
    private List<Long> productIds;
    private List<String> counts;
    private String serialNo;
}
