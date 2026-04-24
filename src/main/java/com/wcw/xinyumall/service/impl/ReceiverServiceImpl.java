package com.wcw.xinyumall.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wcw.xinyumall.common.enums.ResultCodeEnum;
import com.wcw.xinyumall.common.exception.BusinessException;
import com.wcw.xinyumall.common.utils.ContextUtil;
import com.wcw.xinyumall.entity.pojo.ReceiverDO;
import com.wcw.xinyumall.entity.vo.app.request.ReceiverCreateReqVO;
import com.wcw.xinyumall.entity.vo.app.request.ReceiverUpdateReqVO;
import com.wcw.xinyumall.entity.vo.app.response.ReceiverRespVO;
import com.wcw.xinyumall.mapper.ReceiverMapper;
import com.wcw.xinyumall.service.ReceiverService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReceiverServiceImpl extends ServiceImpl<ReceiverMapper,ReceiverDO> implements ReceiverService {
    /**
     * 创建收货人信息
     * @param receiverCreateReqDO 收件人信息
     */
    @Override
    public void createReceiver(ReceiverCreateReqVO receiverCreateReqDO) {
        Long userId = ContextUtil.getUserId();
        ReceiverDO receiverDO = new ReceiverDO();
        BeanUtil.copyProperties(receiverCreateReqDO, receiverDO);
        receiverDO.setSelected(0);
        receiverDO.setUserId(userId);
        boolean save = this.save(receiverDO);
        if (!save){
            throw new BusinessException(ResultCodeEnum.RECEIVER_ADD_FAIL);
        }
    }

    /**
     * 删除收货人信息
     * @param id
     */
    @Override
    public void deleteReceiver(Long id) {
        Long userId = ContextUtil.getUserId();
        ReceiverDO receiverDO = this.lambdaQuery()
                .eq(ReceiverDO::getId, id)
                .one();
        if (receiverDO == null || receiverDO.getDeleted() == 1){
            throw new BusinessException(ResultCodeEnum.RECEIVER_NOT_EXIST);
        }
        if (!receiverDO.getUserId().equals(userId)){
            throw new BusinessException(ResultCodeEnum.FORBIDDEN);
        }
        boolean remove = this.lambdaUpdate()
                .eq(ReceiverDO::getId, id)
                .set(ReceiverDO::getDeleted, 1)
                .update();
        if (!remove){
            throw new BusinessException(ResultCodeEnum.RECEIVER_DELETE_FAIL);
        }
    }

    /**
     * 修改收货人信息
     * @param receiverUpdateReqVO
     */
    @Override
    public void updateReceiver(Long id,ReceiverUpdateReqVO receiverUpdateReqVO) {
        Long userId = ContextUtil.getUserId();
        ReceiverDO receiverDO = this.lambdaQuery()
                .eq(ReceiverDO::getId, id)
                .one();
        if (receiverDO == null || receiverDO.getDeleted() == 1){
            throw new BusinessException(ResultCodeEnum.RECEIVER_NOT_EXIST);
        }
        if (!receiverDO.getUserId().equals(userId)){
            throw new BusinessException(ResultCodeEnum.FORBIDDEN);
        }
        BeanUtil.copyProperties(receiverUpdateReqVO, receiverDO);
        boolean update = this.updateById(receiverDO);
        if (!update){
            throw new BusinessException(ResultCodeEnum.RECEIVER_UPDATE_FAIL);
        }
    }

    /**
     * 设置默认收货人
     * @param id
     */
    @Override
    @Transactional
    public void selectedReceiver(Long id) {
        Long userId = ContextUtil.getUserId();
        ReceiverDO receiverDO = this.lambdaQuery()
                .eq(ReceiverDO::getId, id)
                .one();
        if(receiverDO == null || receiverDO.getDeleted() == 1){
            throw new BusinessException(ResultCodeEnum.RECEIVER_NOT_EXIST);
        }
        if (!receiverDO.getUserId().equals(userId)){
            throw new BusinessException(ResultCodeEnum.FORBIDDEN);
        }
        this.lambdaUpdate()
                .eq(ReceiverDO::getUserId, userId)
                .set(ReceiverDO::getSelected, 0)
                .update();
        boolean update = this.lambdaUpdate()
                .eq(ReceiverDO::getId, id)
                .set(ReceiverDO::getSelected, 1)
                .update();
        if (!update){
            throw new BusinessException(ResultCodeEnum.RECEIVER_SELECTED_FAIL);
        }
    }

    /**
     * 获取收货人详情
     * @param id
     */
    @Override
    public ReceiverDO getDetail(Long id,Integer isAdmin) {
        Long userId = ContextUtil.getUserId();
        ReceiverDO receiverDO = this.lambdaQuery()
                .eq(ReceiverDO::getId, id)
                .one();
        if (receiverDO == null || isAdmin == 0 && receiverDO.getDeleted() == 1){
            throw new BusinessException(ResultCodeEnum.RECEIVER_NOT_EXIST);
        }
        if (!receiverDO.getUserId().equals(userId) && isAdmin == 0){
            throw new BusinessException(ResultCodeEnum.FORBIDDEN);
        }
        return receiverDO;
    }

    /**
     * 获取收货人列表
     */
    @Override
    public List<ReceiverRespVO> getList() {
        Long userId = ContextUtil.getUserId();
        List<ReceiverDO> list = this.lambdaQuery()
                .eq(ReceiverDO::getUserId, userId)
                .eq(ReceiverDO::getDeleted, 0)
                .orderByDesc(ReceiverDO::getSelected, ReceiverDO::getCreateTime)
                .list();
        return BeanUtil.copyToList(list, ReceiverRespVO.class);
    }
}
