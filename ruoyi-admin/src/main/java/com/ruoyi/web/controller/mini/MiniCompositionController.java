package com.ruoyi.web.controller.mini;

import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.system.domain.MiniComposition;
import com.ruoyi.system.domain.MiniCompositionResult;
import com.ruoyi.system.service.IMiniCompositionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 小程序作文批改API
 */
@RestController
@RequestMapping("/mini/api/composition")
public class MiniCompositionController extends BaseController {

    @Autowired
    private IMiniCompositionService compositionService;

    /**
     * 提交作文批改
     */
    @Anonymous
    @PostMapping("/submit")
    public AjaxResult submit(@Validated @RequestBody MiniComposition composition) {
        if (composition.getUserId() == null) {
          return error("用户ID不能为空");
        }
      if (composition.getGradeType() == null || composition.getGradeType().isEmpty()) {
            return error("学段不能为空");
        }
      if (composition.getMode() == null || composition.getMode().isEmpty()) {
            return error("业务模式不能为空");
    }
        if (composition.getOriginalContent() == null || composition.getOriginalContent().isEmpty()) {
         return error("作文内容不能为空");
        }

        Map<String, Object> result = compositionService.submitComposition(composition);
        return success(result);
    }

    /**
     * 获取批改结果
     */
    @Anonymous
  @GetMapping("/result/{compositionId}")
    public AjaxResult getResult(@PathVariable Long compositionId) {
        MiniComposition composition = compositionService.selectCompositionById(compositionId);
        if (composition == null) {
            return error("作文记录不存在");
        }

        MiniCompositionResult result = compositionService.getCompositionResult(compositionId);

        return success(Map.of(
        "composition", composition,
      "result", result
        ));
    }

    /**
     * 获取用户作文列表
     */
    @Anonymous
    @GetMapping("/list/{userId}")
    public TableDataInfo list(@PathVariable Long userId,
               @RequestParam(required = false) String gradeType,
                           @RequestParam(required = false) String mode,
                              @RequestParam(required = false) String status) {
        startPage();
        MiniComposition query = new MiniComposition();
        query.setUserId(userId);
        query.setGradeType(gradeType);
     query.setMode(mode);
        query.setStatus(status);
        List<MiniComposition> list = compositionService.selectCompositionList(query);
        return getDataTable(list);
    }

  /**
     * 获取作文详情
     */
    @Anonymous
    @GetMapping("/{compositionId}")
    public AjaxResult getInfo(@PathVariable Long compositionId) {
        MiniComposition composition = compositionService.selectCompositionById(compositionId);
        if (composition == null) {
            return error("作文记录不存在");
        }
        return success(composition);
    }

    /**
     * 删除作文记录
     */
    @Anonymous
    @DeleteMapping("/{compositionId}")
    public AjaxResult remove(@PathVariable Long compositionId) {
        return toAjax(compositionService.deleteCompositionById(compositionId));
    }

    /**
     * 健康检查
     */
    @Anonymous
    @GetMapping("/health")
    public AjaxResult health() {
        return success("服务正常");
    }
}
