package com.chuanxin.repository;

import com.chuanxin.entity.ThanksRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ThanksRecordRepository extends JpaRepository<ThanksRecord, Long> {

    boolean existsByUserIdAndMaterialId(Long userId, Long materialId);

    long countByMaterialId(Long materialId);
}
