package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.MiniComposition;
import java.util.List;

/**
 * 作文记录Mapper接口
 */
public interface MiniCompositionMapper {

    MiniComposition selectCompositionById(Long compositionId);

    List<MiniComposition> selectCompositionList(MiniComposition composition);

    List<MiniComposition> selectCompositionByUserId(Long userId);

    int insertComposition(MiniComposition composition);

    int updateComposition(MiniComposition composition);

    int deleteCompositionById(Long compositionId);

    int deleteCompositionByIds(Long[] compositionIds);
}
