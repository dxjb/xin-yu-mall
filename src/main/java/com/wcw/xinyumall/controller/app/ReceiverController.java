package com.wcw.xinyumall.controller.app;

import cn.hutool.core.bean.BeanUtil;
import com.wcw.xinyumall.common.result.Result;
import com.wcw.xinyumall.entity.ReceiverDO;
import com.wcw.xinyumall.vo.app.request.ReceiverCreateReqVO;
import com.wcw.xinyumall.vo.app.request.ReceiverUpdateReqVO;
import com.wcw.xinyumall.vo.app.response.ReceiverRespVO;
import com.wcw.xinyumall.service.ReceiverService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@Validated
@Tag(name = "用户端收货人信息模块")
@RestController("appReceiverController")
@RequestMapping("app/receiver")
public class ReceiverController {

    @Resource
    private ReceiverService receiverServiceImpl;

    @PostMapping
    @Operation(summary = "创建收货人信息")
    public Result<Void> createReceiver(@RequestBody ReceiverCreateReqVO receiverCreateReqVO) {
        log.info("创建收货人信息:{}", receiverCreateReqVO);
        receiverServiceImpl.createReceiver(receiverCreateReqVO);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除收货人信息")
    public Result<Void> deleteReceiver(@PathVariable @NotNull(message = "收件信息id不能为空")@Min(value = 1L, message = "收件信息id不能小于1") Long id) {
        log.info("删除收货人信息:{}", id);
        receiverServiceImpl.deleteReceiver(id);
        return Result.success();
    }

    @PutMapping("/{id}")
    @Operation(summary = "修改收货人信息")
    public Result<Void> updateReceiver(@PathVariable @NotNull(message = "收件信息id不能为空")@Min(value = 1L, message = "收件信息id不能小于1") Long id,
                                 @RequestBody ReceiverUpdateReqVO receiverUpdateReqVO) {
        log.info("修改收货人信息:{}", id);
        receiverServiceImpl.updateReceiver(id,receiverUpdateReqVO);
        return Result.success();
    }

    @PutMapping("/{id}/selected")
    @Operation(summary = "设置默认收货人信息")
    public Result<Void> selectedReceiver(@PathVariable @NotNull(message = "收件信息id不能为空")@Min(value = 1L, message = "收件信息id不能小于1") Long id) {
        log.info("设置默认收货人信息:{}", id);
        receiverServiceImpl.selectedReceiver(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取收货信息详情")
    public Result<ReceiverRespVO> detail(@PathVariable @NotNull(message = "收件信息id不能为空")@Min(value = 1L, message = "收件信息id不能小于1") Long id) {
        log.info("获取收货人信息:{}", id);
        ReceiverDO receiverDO = receiverServiceImpl.getDetail(id,0);
        return Result.success(BeanUtil.copyProperties(receiverDO, ReceiverRespVO.class));
    }

    @GetMapping("/list")
    @Operation(summary = "获取收货信息列表")
    public Result<List<ReceiverRespVO>> list() {
        log.info("获取收货人信息列表");
        List<ReceiverRespVO> list = receiverServiceImpl.getList();
        return Result.success(list);
    }
}
