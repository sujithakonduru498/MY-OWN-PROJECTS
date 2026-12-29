package com.school.assessment;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity @Table(name = "exam_evaluations")
public class ExamEvaluationEntity {
    @Id @Column(name = "attempt_id", length = 36) private String attemptId;
    @Column(nullable = false, precision = 12, scale = 2) private BigDecimal score;
    @Column(name = "max_score", nullable = false, precision = 12, scale = 2) private BigDecimal maxScore;
    @Column(nullable = false, precision = 6, scale = 2) private BigDecimal percentage;
    @Column(name = "grade_tier", nullable = false, length = 8) private String gradeTier;
    @Column(nullable = false, length = 32) private String status;
    protected ExamEvaluationEntity() {}
    public ExamEvaluationEntity(String id,BigDecimal score,BigDecimal max,BigDecimal percentage,String tier,String status) {
        this.attemptId=id;this.score=score;this.maxScore=max;this.percentage=percentage;this.gradeTier=tier;this.status=status;
    }
    public String getAttemptId(){return attemptId;} public BigDecimal getScore(){return score;}
    public BigDecimal getMaxScore(){return maxScore;} public BigDecimal getPercentage(){return percentage;}
    public String getGradeTier(){return gradeTier;} public String getStatus(){return status;}
}
