package cn.mnjblog.rapid.orientation.enitiy;

import lombok.Builder;
import lombok.Data;

/**
 * 角度识别结果
 *
 * @author wuyajun
 * @version 1.0.0
 * @description OrientationResult
 * @date 2025/8/13 21:32
 */
@Data
@Builder
public class OrientationResult {

    /**
     * 识别的角度 0、90、180、270
     */
    private Integer angle;

    /**
     * 花费时间（秒）
     */
    private Double elapse;

    /**
     * 预测分数
     */
    private Float score;

}
