package cn.mnjblog.rapid.orientation;

import cn.mnjblog.rapid.orientation.enitiy.OrientationResult;
import cn.mnjblog.rapid.orientation.enitiy.RapidOrientationConfig;
import cn.mnjblog.rapid.orientation.utils.*;
import org.opencv.core.Mat;

import java.util.*;

/**
 * 角度识别入口类
 *
 * @author wuyajun
 * @version 1.0.0
 * @description RapidOrientation
 * @date 2025/8/13 21:36
 */
public class RapidOrientation {

    private final LoadImage loadImg;

    private final Preprocess preprocess;

    private final OrtInferSession inferSession;

    private final List<String> labels;


    public RapidOrientation() {
        this(new RapidOrientationConfig());
    }

    public RapidOrientation(RapidOrientationConfig rapidOrientationConfig) {
        if (rapidOrientationConfig.getOpencvLibPath() != null) {
            OpencvLoader.loadOpencvLib(rapidOrientationConfig.getOpencvLibPath());
        } else {
            OpencvLoader.loadOpencvLib();
        }

        OrtInferConfig config = rapidOrientationConfig.getInferConfig();
        this.inferSession = new OrtInferSession(config);
        List<String> characterList = inferSession.getCharacterList("character");
        this.labels = characterList.isEmpty() ?
                Arrays.asList("0", "90", "180", "270") :
                characterList;

        this.preprocess = new Preprocess(3);

        // 初始化 LoadImage
        this.loadImg = new LoadImage();
    }

    /**
     * 图像方向检测主方法
     *
     * @param imgContent 图像内容，可以是文件路径、URL或Mat对象
     * @return 包含检测结果和耗时的Pair对象
     */
    public OrientationResult call(Object imgContent) throws Exception {
        // 加载图像
        Mat image = loadImg.call(imgContent);

        // 记录开始时间
        long startTime = System.nanoTime();

        // 预处理图像
        float[][][][] processedImage = preprocess.call(image);

        // 模型推理
        Object[] predictionOutput = inferSession.run(processedImage);
        // 获取第一个输出
        float[][] predOutput = (float[][]) predictionOutput[0];

        // 获取每个样本的预测索引
        List<Integer> predIds = new ArrayList<>();
        List<Float> predScores = new ArrayList<>();
        for (float[] row : predOutput) {
            int maxIndex = argmax(row);
            predIds.add(maxIndex);
            predScores.add(row[maxIndex]);
        }

        // 找到出现次数最多的索引
        int finalIdx = findMostFrequentIndex(predIds);

        // 根据索引获取预测文本
        String predTxt = labels.get(finalIdx);
        // 获取预测分数
        Float score = predScores.get(finalIdx);
        // 计算耗时（秒）
        double elapse = (System.nanoTime() - startTime) / 1_000_000_000.0;

        return OrientationResult.builder()
                .elapse(elapse)
                .score(score)
                .angle(Integer.parseInt(predTxt))
                .build();
    }

    /**
     * 查找列表中出现频率最高的元素索引
     *
     * @param list 输入列表
     * @return 出现次数最多的元素
     */
    private int findMostFrequentIndex(List<Integer> list) {
        Map<Integer, Integer> frequencyMap = new HashMap<>();

        // 统计每个元素出现的次数
        for (int value : list) {
            frequencyMap.put(value, frequencyMap.getOrDefault(value, 0) + 1);
        }

        // 找到出现次数最多的元素
        return Collections.max(frequencyMap.entrySet(), Map.Entry.comparingByValue()).getKey();
    }

    /**
     * 获取数组中的最大值索引
     *
     * @param array 输入数组
     * @return 最大值的索引
     */
    private int argmax(float[] array) {
        int maxIndex = 0;
        float maxValue = array[0];

        for (int i = 1; i < array.length; i++) {
            if (array[i] > maxValue) {
                maxValue = array[i];
                maxIndex = i;
            }
        }

        return maxIndex;
    }


}
