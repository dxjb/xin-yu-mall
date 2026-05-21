package com.wcw.xinyumall.controller.admin;

import cn.hutool.core.bean.BeanUtil;
import com.wcw.xinyumall.common.result.Result;
import com.wcw.xinyumall.entity.ReceiverDO;
import com.wcw.xinyumall.vo.admin.response.ReceiverRespVO;
import com.wcw.xinyumall.service.ReceiverService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "后台收货信息模块")
@Slf4j
@Validated
@RestController
@RequestMapping("/admin/receiver")
public class ReceiverController {

    @Resource
    private ReceiverService receiverServiceImpl;

    @GetMapping("/{id}")
    @Operation(summary = "获取收货信息详情")
    public Result<ReceiverRespVO> detail(@PathVariable @NotNull(message = "收件信息id不能为空") @Min(value = 1L, message = "收件信息id不能小于1") Long id) {
        log.info("获取收货信息详情:{}", id);
        ReceiverDO receiverDO = receiverServiceImpl.getDetail(id,1);
        return Result.success(BeanUtil.copyProperties(receiverDO, ReceiverRespVO.class));
    }
}
