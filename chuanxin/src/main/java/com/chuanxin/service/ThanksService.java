package com.chuanxin.service;

import com.chuanxin.common.BizException;
import com.chuanxin.common.ResultCode;
import com.chuanxin.entity.Material;
import com.chuanxin.entity.ThanksRecord;
import com.chuanxin.repository.MaterialRepository;
import com.chuanxin.repository.ThanksRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 感谢业务：同一用户对同一资料只能感谢一次，成功后资料感谢数 +1
 */
@Service
@RequiredArgsConstructor
public class ThanksService {

    private final MaterialRepository materialRepository;
    private final ThanksRecordRepository thanksRecordRepository;

    @Transactional(rollbackFor = Exception.class)
    public int thank(Long materialId, Long userId) {
        if (!materialRepository.existsById(materialId)) {
            throw new BizException(ResultCode.MATERIAL_NOT_FOUND);
        }
        if (thanksRecordRepository.existsByUserIdAndMaterialId(userId, materialId)) {
            throw new BizException(ResultCode.THANKS_REPEAT);
        }
        try {
            thanksRecordRepository.saveAndFlush(new ThanksRecord(userId, materialId));
        } catch (DataIntegrityViolationException e) {
            // 并发重复感谢：唯一索引兜底
            throw new BizException(ResultCode.THANKS_REPEAT);
        }
        materialRepository.incrementThanksCount(materialId);
        return materialRepository.findById(materialId)
                .map(Material::getThanksCount)
                .orElse(0);
    }
}
