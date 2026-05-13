package com.ruoyi.web.controller.mini;

import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 小程序统计API
 */
@RestController
@RequestMapping("/mini/api/stats")
public class MiniStatsController extends BaseController {

    /**
     * 获取用户统计数据
     */
    @Anonymous
    @GetMapping("/user/{userId}")
    public AjaxResult getUserStats(@PathVariable Long userId) {
        Map<String, Object> stats = new HashMap<>();

        // 总作文数
     stats.put("totalCompositions", 0);

        // 平均分
      stats.put("averageScore", 0);

     // 最高分
      stats.put("highestScore", 0);

        // 本周作文数
    stats.put("weeklyCount", 0);

        // 学段分布
        Map<String, Integer> gradeDistribution = new HashMap<>();
      gradeDistribution.put("小学低年级", 0);
        gradeDistribution.put("小学高年级", 0);
      gradeDistribution.put("初中", 0);
     gradeDistribution.put("高中", 0);
        stats.put("gradeDistribution", gradeDistribution);

        // 模式分布
        Map<String, Integer> modeDistribution = new HashMap<>();
        modeDistribution.put("批改打分润色", 0);
        modeDistribution.put("原创写作", 0);
        stats.put("modeDistribution", modeDistribution);

        // 最近7天趋势
        List<Map<String, Object>> trend = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            Map<String, Object> day = new HashMap<>();
          Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_MONTH, -i);
            day.put("date", String.format("%02d-%02d",
                cal.get(Calendar.MONTH) + 1,
              cal.get(Calendar.DAY_OF_MONTH)));
            day.put("count", 0);
            day.put("avgScore", 0);
       trend.add(day);
        }
        stats.put("weeklyTrend", trend);

        return success(stats);
    }

    /**
     * 获取作文分数分布
     */
    @Anonymous
    @GetMapping("/score-distribution/{userId}")
    public AjaxResult getScoreDistribution(@PathVariable Long userId) {
        Map<String, Integer> distribution = new LinkedHashMap<>();
        distribution.put("0-59", 0);
        distribution.put("60-69", 0);
        distribution.put("70-79", 0);
        distribution.put("80-89", 0);
        distribution.put("90-100", 0);

        return success(distribution);
    }

    /**
     * 获取常见错误统计
     */
    @Anonymous
    @GetMapping("/common-errors/{userId}")
    public AjaxResult getCommonErrors(@PathVariable Long userId) {
      List<Map<String, Object>> errors = new ArrayList<>();

        String[] errorTypes = {"错别字", "标点错误", "病句", "语序不当", "用词不当"};
        for (String type : errorTypes) {
            Map<String, Object> error = new HashMap<>();
            error.put("type", type);
            error.put("count", 0);
            error.put("percentage", 0);
            errors.add(error);
        }

        return success(errors);
    }
}
