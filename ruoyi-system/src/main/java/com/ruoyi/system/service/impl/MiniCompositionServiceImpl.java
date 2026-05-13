package com.ruoyi.system.service.impl;

import com.ruoyi.system.domain.MiniComposition;
import com.ruoyi.system.domain.MiniCompositionResult;
import com.ruoyi.system.mapper.MiniCompositionMapper;
import com.ruoyi.system.mapper.MiniCompositionResultMapper;
import com.ruoyi.system.service.IMiniCompositionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 作文批改Service实现
 */
@Service
public class MiniCompositionServiceImpl implements IMiniCompositionService {

    @Autowired
    private MiniCompositionMapper compositionMapper;

    @Autowired
    private MiniCompositionResultMapper resultMapper;

    @Autowired
    private ClaudeAIService claudeAIService;

    @Override
    public MiniComposition selectCompositionById(Long compositionId) {
        return compositionMapper.selectCompositionById(compositionId);
    }

    @Override
    public List<MiniComposition> selectCompositionList(MiniComposition composition) {
        return compositionMapper.selectCompositionList(composition);
    }

    @Override
    public List<MiniComposition> selectCompositionByUserId(Long userId) {
        return compositionMapper.selectCompositionByUserId(userId);
    }

    @Override
    @Transactional
    public int insertComposition(MiniComposition composition) {
        composition.setStatus("0");
        return compositionMapper.insertComposition(composition);
    }

    @Override
    public int updateComposition(MiniComposition composition) {
        return compositionMapper.updateComposition(composition);
    }

    @Override
    @Transactional
    public int deleteCompositionById(Long compositionId) {
        resultMapper.deleteResultByCompositionId(compositionId);
        return compositionMapper.deleteCompositionById(compositionId);
    }

    @Override
    @Transactional
    public int deleteCompositionByIds(Long[] compositionIds) {
        for (Long id : compositionIds) {
        resultMapper.deleteResultByCompositionId(id);
        }
        return compositionMapper.deleteCompositionByIds(compositionIds);
    }

    @Override
    @Transactional
    public Map<String, Object> submitComposition(MiniComposition composition) {
        composition.setStatus("0");
        compositionMapper.insertComposition(composition);

        Long compositionId = composition.getCompositionId();

        try {
            composition.setStatus("1");
            compositionMapper.updateComposition(composition);

            processComposition(compositionId);

         composition.setStatus("2");
            compositionMapper.updateComposition(composition);

          MiniCompositionResult result = resultMapper.selectResultByCompositionId(compositionId);

            Map<String, Object> response = new HashMap<>();
            response.put("compositionId", compositionId);
          response.put("status", "success");
            response.put("result", result);
            return response;

        } catch (Exception e) {
            composition.setStatus("3");
            composition.setRemark("处理失败: " + e.getMessage());
            compositionMapper.updateComposition(composition);

            Map<String, Object> response = new HashMap<>();
          response.put("compositionId", compositionId);
            response.put("status", "failed");
            response.put("message", e.getMessage());
            return response;
        }
    }

    @Override
    public MiniCompositionResult getCompositionResult(Long compositionId) {
        return resultMapper.selectResultByCompositionId(compositionId);
    }

    @Override
    @Transactional
    public void processComposition(Long compositionId) {
   MiniComposition composition = compositionMapper.selectCompositionById(compositionId);
        if (composition == null) {
            throw new RuntimeException("作文记录不存在");
        }

        long startTime = System.currentTimeMillis();

        Map<String, Object> aiResult = claudeAIService.processComposition(
            composition.getGradeType(),
            composition.getMode(),
            composition.getOriginalContent(),
          composition.getTitle(),
        composition.getRequirements()
        );

        long processTime = System.currentTimeMillis() - startTime;

      MiniCompositionResult result = new MiniCompositionResult();
        result.setCompositionId(compositionId);
        result.setScore((Integer) aiResult.get("score"));
        result.setErrorAnnotations((String) aiResult.get("errorAnnotations"));
        result.setPolishedContent((String) aiResult.get("polishedContent"));
        result.setSuggestions((String) aiResult.get("suggestions"));
        result.setAiModel((String) aiResult.get("model"));
     result.setTokensUsed((Integer) aiResult.get("tokensUsed"));
        result.setProcessTime((int) processTime);

        resultMapper.insertResult(result);
    }
}
