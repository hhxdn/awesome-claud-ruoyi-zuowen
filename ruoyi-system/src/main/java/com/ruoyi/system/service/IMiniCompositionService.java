package com.ruoyi.system.service;

import com.ruoyi.system.domain.MiniComposition;
import com.ruoyi.system.domain.MiniCompositionResult;

import java.util.List;
import java.util.Map;

/**
 * 作文批改Service接口
 */
public interface IMiniCompositionService {

    MiniComposition selectCompositionById(Long compositionId);

    List<MiniComposition> selectCompositionList(MiniComposition composition);

    List<MiniComposition> selectCompositionByUserId(Long userId);

    int insertComposition(MiniComposition composition);

    int updateComposition(MiniComposition composition);

    int deleteCompositionById(Long compositionId);

    int deleteCompositionByIds(Long[] compositionIds);

    /**
     * 提交作文批改请求
     */
    Map<String, Object> submitComposition(MiniComposition composition);

    /**
     * 获取批改结果
     */
    MiniCompositionResult getCompositionResult(Long compositionId);

    /**
     * 处理作文批改(调用AI)
     */
    void processComposition(Long compositionId);
}
