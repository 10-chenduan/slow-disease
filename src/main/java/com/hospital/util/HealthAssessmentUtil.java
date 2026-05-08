package com.hospital.util;

import java.math.BigDecimal;
import java.util.List;

/**
 * 健康评估工具类
 * 实现基于规则的自动化健康评估算法
 */
public class HealthAssessmentUtil {
    
    /**
     * 评估血压风险等级
     * @param systolic 收缩压
     * @param diastolic 舒张压
     * @return 风险等级：1-低风险，2-中风险，3-高风险，4-极高风险
     */
    public static int assessBloodPressureRisk(BigDecimal systolic, BigDecimal diastolic) {
        if (systolic == null || diastolic == null) {
            return 1; // 低风险
        }
        
        // 极高风险：收缩压≥180 或 舒张压≥120
        if (systolic.compareTo(new BigDecimal(180)) >= 0 || 
            diastolic.compareTo(new BigDecimal(120)) >= 0) {
            return 4;
        }
        
        // 高风险：收缩压≥160 或 舒张压≥100
        if (systolic.compareTo(new BigDecimal(160)) >= 0 || 
            diastolic.compareTo(new BigDecimal(100)) >= 0) {
            return 3;
        }
        
        // 中风险：收缩压≥140 或 舒张压≥90
        if (systolic.compareTo(new BigDecimal(140)) >= 0 || 
            diastolic.compareTo(new BigDecimal(90)) >= 0) {
            return 2;
        }
        
        // 低风险：收缩压<90 或 舒张压<60
        if (systolic.compareTo(new BigDecimal(90)) < 0 || 
            diastolic.compareTo(new BigDecimal(60)) < 0) {
            return 2; // 低血压也是中风险
        }
        
        return 1; // 正常范围，低风险
    }
    
    /**
     * 评估血糖风险等级
     * @param bloodSugar 血糖值
     * @param isFasting 是否空腹
     * @return 风险等级
     */
    public static int assessBloodSugarRisk(BigDecimal bloodSugar, boolean isFasting) {
        if (bloodSugar == null) {
            return 1;
        }
        
        if (isFasting) {
            // 空腹血糖
            if (bloodSugar.compareTo(new BigDecimal(10.0)) >= 0) {
                return 4; // 极高风险
            } else if (bloodSugar.compareTo(new BigDecimal(7.0)) >= 0) {
                return 3; // 高风险
            } else if (bloodSugar.compareTo(new BigDecimal(6.1)) >= 0) {
                return 2; // 中风险
            } else if (bloodSugar.compareTo(new BigDecimal(3.5)) < 0) {
                return 3; // 低血糖，高风险
            }
        } else {
            // 餐后血糖
            if (bloodSugar.compareTo(new BigDecimal(13.9)) >= 0) {
                return 4; // 极高风险
            } else if (bloodSugar.compareTo(new BigDecimal(11.1)) >= 0) {
                return 3; // 高风险
            } else if (bloodSugar.compareTo(new BigDecimal(7.8)) >= 0) {
                return 2; // 中风险
            } else if (bloodSugar.compareTo(new BigDecimal(3.5)) < 0) {
                return 3; // 低血糖，高风险
            }
        }
        
        return 1; // 正常范围，低风险
    }
    
    /**
     * 计算总体风险评分（0-100分）
     */
    public static BigDecimal calculateOverallRiskScore(List<Integer> riskLevels) {
        if (riskLevels == null || riskLevels.isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        int totalRisk = 0;
        for (Integer risk : riskLevels) {
            if (risk != null) {
                totalRisk += risk;
            }
        }
        
        // 转换为0-100分制
        // 假设最多有5个风险因素，每个最高4分，总分20分，转换为100分制
        BigDecimal score = new BigDecimal(totalRisk)
                .divide(new BigDecimal(riskLevels.size()), 2, java.math.RoundingMode.HALF_UP)
                .multiply(new BigDecimal(25)); // 4分制转100分制
        
        return score.min(new BigDecimal(100)); // 最高100分
    }
    
    /**
     * 根据风险评分确定总体风险等级
     */
    public static int determineOverallRiskLevel(BigDecimal riskScore) {
        if (riskScore == null) {
            return 1;
        }
        
        if (riskScore.compareTo(new BigDecimal(75)) >= 0) {
            return 4; // 极高风险
        } else if (riskScore.compareTo(new BigDecimal(50)) >= 0) {
            return 3; // 高风险
        } else if (riskScore.compareTo(new BigDecimal(25)) >= 0) {
            return 2; // 中风险
        } else {
            return 1; // 低风险
        }
    }
}

