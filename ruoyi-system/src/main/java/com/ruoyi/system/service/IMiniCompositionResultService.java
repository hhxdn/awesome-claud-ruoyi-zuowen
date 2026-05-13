package com.ruoyi.system.service;

import com.ruoyi.system.domain.MiniCompositionResult;

/**
 * 作文批改结果Service接口
 */
public interface IMiniCompositionResultService {

    MiniCompositionResult selectResultById(Long resultId);

    MiniCompositionResult selectResultByCompositionId(Long compositionId);

    int insertResult(MiniCompositionResult result);

    int updateResult(MiniCompositionResult result);
    int deleteResultById(Long resultId);

    int deleteResultByCompositionId(Long compositionId);
}
