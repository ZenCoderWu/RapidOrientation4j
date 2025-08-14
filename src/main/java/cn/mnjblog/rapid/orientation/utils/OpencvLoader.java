package cn.mnjblog.rapid.orientation.utils;

import lombok.extern.slf4j.Slf4j;
import nu.pattern.OpenCV;

import java.io.File;

/**
 * Opencv加载器
 * 参考：https://github.com/hzkitty/RapidOCR4j/blob/main/src/main/java/io/github/hzkitty/utils/OpencvLoader.java
 * @author wuyajun
 * @version 1.0.0
 * @description OpencvLoader
 * @date 2025/8/14 10:43
 */
@Slf4j
public class OpencvLoader {

    private static volatile boolean loaded = false;
    private static final Object LOAD_LOCK = new Object();

    /**
     * Opencv加载指定Lib
     *
     * @param filename
     */
    public static void loadOpencvLib(String filename) {
        if (!loaded) {
            File libFile = new File(filename);
            if (!libFile.exists()) {
                throw new IllegalArgumentException("OpenCV native library file does not exist: " + filename);
            } else {
                synchronized (LOAD_LOCK) {
                    if (!loaded) {
                        System.load(filename);
                        loaded = true;
                        log.info("Loaded OpenCV library success from " + filename);
                    }
                }
            }
        }
    }

    /**
     * Opencv加载默认Lib
     */
    public static void loadOpencvLib() {
        if (!loaded) {
            synchronized (LOAD_LOCK) {
                if (!loaded) {
                    OpenCV.loadShared();
                    log.info("Loaded OpenCV library success");
                }
            }
        }
    }

}
