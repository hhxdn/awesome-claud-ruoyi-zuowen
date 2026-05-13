package com.ruoyi.system.service.impl;

import com.ruoyi.system.domain.MiniCompositionResult;
import com.ruoyi.system.mapper.MiniCompositionResultMapper;
import com.ruoyi.system.service.IMiniCompositionResultService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 作文批改结果Service实现
 */
@Service
public class MiniCompositionResultServiceImpl implements IMiniCompositionResultService {

    @Autowired
    private MiniCompositionResultMapper resultMapper;

    @Override
    public MiniCompositionResult selectResultById(Long resultId) {
        return resultMapper.selectResultById(resultId);
    }

    @Override
    public MiniCompositionResult selectResultByCompositionId(Long compositionId) {
      return resultMapper.selectResultByCompositionId(compositionId);
    }

    @Override
    public int insertResult(MiniCompositionResult result) {
        return resultMapper.insertResult(result);
    }

    @Override
    public int updateResult(MiniCompositionResult result) {
      return resultMapper.updateResult(result);
    }

    @Override
    public int deleteResultById(Long resultId) {
        return resultMapper.deleteResultById(resultId);
    }

    @Override
    public int deleteResultByCompositionId(Long compositionId) {
        return resultMapper.deleteResultByCompositionId(compositionId);
    }
}
