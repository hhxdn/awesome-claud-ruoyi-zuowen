package com.ruoyi.system.domain;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Date;

/**
 * 作文批改结果对象 mini_composition_result
 */
public class MiniCompositionResult {
    private static final long serialVersionUID = 1L;

    private Long resultId;
    private Long compositionId;
    private Integer score;
    private String errorAnnotations;
    private String polishedContent;
    private String suggestions;
    private String aiModel;
    private Integer tokensUsed;
    private Integer processTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    public Long getResultId() {
        return resultId;
    }

    public void setResultId(Long resultId) {
        this.resultId = resultId;
    }

    public Long getCompositionId() {
        return compositionId;
    }

    public void setCompositionId(Long compositionId) {
        this.compositionId = compositionId;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public String getErrorAnnotations() {
        return errorAnnotations;
    }

    public void setErrorAnnotations(String errorAnnotations) {
        this.errorAnnotations = errorAnnotations;
    }

    public String getPolishedContent() {
        return polishedContent;
    }

    public void setPolishedContent(String polishedContent) {
        this.polishedContent = polishedContent;
    }

    public String getSuggestions() {
        return suggestions;
    }

    public void setSuggestions(String suggestions) {
      this.suggestions = suggestions;
    }

    public String getAiModel() {
     return aiModel;
    }

    public void setAiModel(String aiModel) {
        this.aiModel = aiModel;
    }

    public Integer getTokensUsed() {
        return tokensUsed;
    }

    public void setTokensUsed(Integer tokensUsed) {
      this.tokensUsed = tokensUsed;
    }

    public Integer getProcessTime() {
        return processTime;
    }

    public void setProcessTime(Integer processTime) {
        this.processTime = processTime;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}
