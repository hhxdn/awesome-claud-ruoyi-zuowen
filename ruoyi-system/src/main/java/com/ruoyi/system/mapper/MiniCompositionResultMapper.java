package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.MiniCompositionResult;

/**
 * 作文批改结果Mapper接口
 */
public interface MiniCompositionResultMapper {

    MiniCompositionResult selectResultById(Long resultId);

  MiniCompositionResult selectResultByCompositionId(Long compositionId);

    int insertResult(MiniCompositionResult result);

    int updateResult(MiniCompositionResult result);

    int deleteResultById(Long resultId);

    int deleteResultByCompositionId(Long compositionId);
}
