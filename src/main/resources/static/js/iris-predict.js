let chart = null;

async function predict() {
    // 입력 필드에서 값 가져오기
    const data = {
        sepalLength: parseFloat(document.getElementById('sepalLength').value),
        sepalWidth: parseFloat(document.getElementById('sepalWidth').value),
        petalLength: parseFloat(document.getElementById('petalLength').value),
        petalWidth: parseFloat(document.getElementById('petalWidth').value)
    };

    // 모든 값이 입력되었는지 확인
    if (Object.values(data).some(isNaN)) {
        alert('모든 수치를 정확히 입력해주세요.');
        return;
    }

    try {
        // 서버의 REST API 호출
        const response = await fetch('/api/iris/predict', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        });

        if (!response.ok) {
            throw new Error('서버 응답 오류');
        }

        const result = await response.json();
        
        // 결과 영역 표시 및 데이터 업데이트
        document.getElementById('result-area').style.display = 'block';
        document.getElementById('predictedSpecies').innerText = result.predictedSpecies;
        
        // 차트 그리기
        renderChart(result.probabilities);

        // 결과 영역으로 스크롤 이동
        document.getElementById('result-area').scrollIntoView({ behavior: 'smooth' });

    } catch (error) {
        console.error('Error:', error);
        alert('예측 중 오류가 발생했습니다. 서버 상태를 확인해주세요.');
    }
}

/**
 * Chart.js를 사용하여 확률 분포를 막대 그래프로 렌더링합니다.
 * @param {Object} probabilities { "Setosa": 99.8, ... } 형태의 데이터
 */
function renderChart(probabilities) {
    const ctx = document.getElementById('probabilityChart').getContext('2d');
    
    // 객체 형태의 데이터를 차트용 배열로 변환
    const labels = Object.keys(probabilities);
    const data = Object.values(probabilities);

    // 기존 차트가 있다면 파괴하고 새로 생성 (중복 렌더링 방지)
    if (chart) {
        chart.destroy();
    }

    chart = new Chart(ctx, {
        type: 'bar', // 막대 그래프
        data: {
            labels: labels,
            datasets: [{
                label: '확률 (%)',
                data: data,
                backgroundColor: [
                    'rgba(52, 152, 219, 0.7)', // 파랑
                    'rgba(46, 204, 113, 0.7)', // 초록
                    'rgba(155, 89, 182, 0.7)'  // 보라
                ],
                borderColor: [
                    'rgba(52, 152, 219, 1)',
                    'rgba(46, 204, 113, 1)',
                    'rgba(155, 89, 182, 1)'
                ],
                borderWidth: 1
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            scales: {
                y: {
                    beginAtZero: true,
                    max: 100, // 퍼센트이므로 최대값 100
                    title: {
                        display: true,
                        text: '확률 (%)'
                    }
                }
            },
            plugins: {
                legend: {
                    display: false // 범례 숨김
                }
            }
        }
    });
}
