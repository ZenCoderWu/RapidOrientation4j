package cn.mnjblog.rapid.orientation.enitiy;

import cn.mnjblog.rapid.orientation.utils.OrtInferConfig;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wuyajun
 * @version 1.0.0
 * @description RapidOrientationConfig
 * @date 2025/8/14 11:24
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RapidOrientationConfig {

    /**
     * opencv lib路径
     */
    private String opencvLibPath;

    /**
     * 推理参数
     */
    private OrtInferConfig inferConfig = new OrtInferConfig();

}
