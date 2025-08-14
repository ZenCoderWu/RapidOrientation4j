package cn.mnjblog.rapid.orientation.utils;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wuyajun
 * @version 1.0.0
 * @description OrtInferConfig
 * @date 2025/8/13 21:38
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
public class OrtInferConfig {

    /**
     * 单图处理线程数
     */
    public int intraOpNumThreads;

    /**
     * 推理线程数
     */
    public int interOpNumThreads;

    /**
     * 是否使用cuda
     */
    public boolean useCuda = false;

    /**
     * 是否使用dml
     */
    public boolean useDml = false;

    /**
     * 模型路径
     */
    public String modelPath = "models/rapid_orientation.onnx";

    /**
     * 使用 arena
     */
    public boolean useArena;

}
