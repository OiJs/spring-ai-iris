package com.nhnacademy.iris.dto;

/**
 * 붓꽃 특징 데이터
 * @param sepalLength 꽃받침 길이
 * @param sepalWidth 꽃받침 너비
 * @param petalLength 꽃잎 길이
 * @param petalWidth 꽃잎 너비
 */
public record IrisRequest(
        double sepalLength,
        double sepalWidth,
        double petalLength,
        double petalWidth
) {
}
