package com.nhnacademy.iris.service;

import com.nhnacademy.iris.dto.IrisRequest;
import com.nhnacademy.iris.dto.IrisResponse;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.deeplearning4j.nn.multilayer.MultiLayerNetwork;
import org.nd4j.linalg.api.ndarray.INDArray;
import org.nd4j.linalg.factory.Nd4j;
import org.springframework.stereotype.Service;

/**
 * 붓꽃(Iris) 품종을 분류하는 예측 서비스 클래스입니다.
 * MultiLayerNetworkConfig에서 생성된 모델을 주입받아 사용합니다.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class IrisModelService {
    private final MultiLayerNetwork model;

    /**
     * 사용자의 요청 데이터를 받아 품종을 예측합니다.
     */
    public IrisResponse predict(IrisRequest request) {
        INDArray input = Nd4j.create(new double[][] {
                {request.sepalLength(), request.sepalWidth(), request.petalLength(), request.petalWidth()}
        });

        // 모델에게 질문하여 결과(확률 행렬) 받기
        INDArray output = model.output(input);

        //  결과 가공
        double[] probabilities = output.toDoubleVector();
        String[] labels = {"Setosa", "Versicolor", "Virginica"};

        int maxIdx = 0;
        Map<String, Double> probMap = new HashMap<>();
        for (int i = 0; i < labels.length; i++) {
            // 확률을 퍼센트(%)로 변환하고 소수점 셋째 자리에서 반올림
            double percentage = Math.round(probabilities[i] * 10000.0) / 100.0;
            probMap.put(labels[i], percentage);

            if(probabilities[i] > probabilities[maxIdx]) {
                maxIdx = i;
            }
        }

        // 최종 결과 반환
        return new IrisResponse(labels[maxIdx], probMap);
    }
}
