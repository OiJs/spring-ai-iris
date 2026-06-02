package com.nhnacademy.iris.config;

import java.io.File;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.deeplearning4j.datasets.iterator.impl.IrisDataSetIterator;
import org.deeplearning4j.nn.conf.MultiLayerConfiguration;
import org.deeplearning4j.nn.conf.NeuralNetConfiguration;
import org.deeplearning4j.nn.conf.layers.DenseLayer;
import org.deeplearning4j.nn.conf.layers.OutputLayer;
import org.deeplearning4j.nn.multilayer.MultiLayerNetwork;
import org.deeplearning4j.nn.weights.WeightInit;
import org.deeplearning4j.util.ModelSerializer;
import org.nd4j.linalg.activations.Activation;
import org.nd4j.linalg.dataset.api.iterator.DataSetIterator;
import org.nd4j.linalg.learning.config.Sgd;
import org.nd4j.linalg.lossfunctions.LossFunctions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * AI 모델(MultiLayerNetwork)을 생성하고 스프링 빈(Bean)으로 등록하는 설정 클래스입니다.
 * 앱이 켜질 때 모델 파일이 없으면 직접 학습하여 생성합니다.
 */
@Configuration
@RequiredArgsConstructor
@Slf4j
public class MultiLayerNetworkConfig {
    private final ModelProperties modelProperties;

    @Bean
    public MultiLayerNetwork multiLayerNetwork() throws IOException {
        File modelFile = new File(modelProperties.getModelPath());

        // 모델 파일이 없으면 새로 학습하여 저장합니다.
        if(!modelFile.exists()) {
            log.info("학습된 모델 파일이 없습니다. 새로 학습을 시작합니다...");
            trainAndSaveModel(modelFile);
        } else {
            log.info("학습된 모델 파일이 이미 존재합니다. 파일을 로드합니다.");
        }

        // 저장된 파일로부터 모델 객체를 생성하여 스프링 빈으로 등록합니다.
        return ModelSerializer.restoreMultiLayerNetwork(modelFile);
    }

    /**
     * AI 모델을 설계하고 학습시킨 뒤 파일로 저장하는 메서드입니다.
     */
    private void trainAndSaveModel(File modelFile) throws IOException {
        // 데이터 준비
        DataSetIterator trainIter = new IrisDataSetIterator(150, 150);

        // 신경망 설계도 작성
        MultiLayerConfiguration conf = new NeuralNetConfiguration.Builder()
                .seed(123)
                .activation(Activation.RELU)
                .weightInit(WeightInit.XAVIER)
                .updater(new Sgd(0.1))
                .list()
                .layer(new DenseLayer.Builder().nIn(4).nOut(10).build())
                .layer(new OutputLayer.Builder(LossFunctions.LossFunction.NEGATIVELOGLIKELIHOOD)
                        .activation(Activation.SOFTMAX)
                        .nIn(10).nOut(3).build())
                .build();

        // 모델 생성 및 학습
        MultiLayerNetwork model = new MultiLayerNetwork(conf);
        model.init();

        for(int i = 0; i < 300; i++) {
            model.fit(trainIter);
        }

        // 학습 결과 저장
        ModelSerializer.writeModel(model, modelFile, true);
        log.info("모델 학습 및 저장이 완료되었습니다: {}", modelFile.getPath());
    }
}
