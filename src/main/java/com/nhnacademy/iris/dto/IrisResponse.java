package com.nhnacademy.iris.dto;

import java.util.Map;

/**
 * AI 모델의 예측 결과 및 확률 분포 데이터
 * @param predictedSpecies 예측된 품종명
 * @param probabilities 각 품종별 확률
 */
public record IrisResponse(
        String predictedSpecies,
        Map<String, Double> probabilities
) {
}
