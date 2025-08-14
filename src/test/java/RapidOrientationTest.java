import cn.mnjblog.rapid.orientation.RapidOrientation;
import cn.mnjblog.rapid.orientation.enitiy.OrientationResult;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.File;

/**
 * @author wuyajun
 * @version 1.0.0
 * @description RapidOrientationTest
 * @date 2025/8/14 11:35
 */
public class RapidOrientationTest {

    /**
     * 角度识别测试
     *
     * @throws Exception
     */
    @Test
    public void orientationTest() throws Exception {
        RapidOrientation rapidOrientation = new RapidOrientation();
        File file0 = new File("src/test/resources/test_files/img_rot0_demo.jpg");
        OrientationResult orientationResult = rapidOrientation.call(file0.getAbsolutePath());
        Assertions.assertEquals(0, orientationResult.getOrientation());

        File file180 = new File("src/test/resources/test_files/img_rot180_demo.jpg");
        orientationResult = rapidOrientation.call(file180.getAbsolutePath());
        Assertions.assertEquals(180, orientationResult.getOrientation());
    }
}
