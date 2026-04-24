package com.wcw.xinyumall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wcw.xinyumall.entity.pojo.ReceiverDO;
import com.wcw.xinyumall.entity.vo.app.request.ReceiverCreateReqVO;
import com.wcw.xinyumall.entity.vo.app.request.ReceiverUpdateReqVO;
import com.wcw.xinyumall.entity.vo.app.response.ReceiverRespVO;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public interface ReceiverService extends IService<ReceiverDO> {
    /**
     * 创建收货人信息
     * @param receiverCreateReqVO 收货人信息
     */
    void createReceiver(ReceiverCreateReqVO receiverCreateReqVO);

    /**
     * 删除收货人信息
     * @param id 收货人id
     */
    void deleteReceiver(Long id);

    /**
     * 修改收货人信息
     * @param receiverUpdateReqVO 收货人信息
     */
    void updateReceiver(Long id,ReceiverUpdateReqVO receiverUpdateReqVO);

    /**
     * 设置默认收货人
     * @param id 收货人id
     */
    void selectedReceiver(Long id);

    /**
     * 获取收货人信息
     * @param id 收货人id
     * @return 收货人信息
     */
    ReceiverDO getDetail(Long id,Integer isAdmin);

    /**
     * 获取收货人列表
     * @return 收货人列表
     */
    List<ReceiverRespVO> getList();
}
