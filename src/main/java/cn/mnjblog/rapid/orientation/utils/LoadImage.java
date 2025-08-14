package cn.mnjblog.rapid.orientation.utils;

import org.opencv.core.*;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * 图片加载器
 *
 * @author wuyajun
 * @version 1.0.0
 * @description LoadImage
 * @date 2025/8/13 21:32
 */
public class LoadImage {

    /**
     * 图片加载异常
     *
     * @author wuyajun
     * @version 1.0.0
     * @description LoadImageError
     * @date 2025/8/13 21:32
     */
    public static class LoadImageError extends Exception {
        public LoadImageError(String message) {
            super(message);
        }
    }

    public LoadImage() {
    }

    /**
     * 图片转换
     *
     * @param img 图片，可以是String、Path、byte[]、Mat、BufferedImage
     * @return
     * @throws LoadImageError
     */
    public Mat call(Object img) throws LoadImageError {
        if (!(img instanceof String) && !(img instanceof Path) && !(img instanceof byte[]) && !(img instanceof Mat) && !(img instanceof BufferedImage)) {
            throw new LoadImageError("输入类型不被支持: " + img.getClass().getName());
        } else {
            Class<?> originImgType = img.getClass();
            Mat mat = this.loadImg(img);
            Mat converted = this.convertImg(mat, originImgType);
            return converted;
        }
    }

    /**
     * 图片加载
     *
     * @param img img 图片，可以是String、Path、byte[]、Mat、BufferedImage
     * @return
     * @throws LoadImageError
     */
    private Mat loadImg(Object img) throws LoadImageError {
        Mat mat;
        if (!(img instanceof String) && !(img instanceof Path)) {
            if (img instanceof byte[]) {
                byte[] bytes = (byte[]) ((byte[]) img);
                MatOfByte mob = new MatOfByte(bytes);
                mat = Imgcodecs.imdecode(mob, 1);
                if (mat.empty()) {
                    throw new LoadImageError("无法识别或读取二进制图片数据");
                } else {
                    return mat;
                }
            } else if (img instanceof Mat) {
                return (Mat) img;
            } else if (img instanceof BufferedImage) {
                return this.bufferedImageToMat((BufferedImage) img);
            } else {
                throw new LoadImageError("不支持的图片输入类型: " + img.getClass().getName());
            }
        } else {
            String filePath = img instanceof String ? (String) img : ((Path) img).toString();
            this.verifyExist(filePath);
            boolean containsChinese = filePath.matches(".*[\\u4e00-\\u9fa5]+.*");
            if (!containsChinese) {
                mat = Imgcodecs.imread(filePath, 1);
            } else {
                byte[] bytes;
                try {
                    bytes = Files.readAllBytes(Paths.get(filePath));
                } catch (IOException var7) {
                    throw new LoadImageError("无法识别或读取图片: " + filePath);
                }

                MatOfByte mob = new MatOfByte(bytes);
                mat = Imgcodecs.imdecode(mob, 1);
            }

            if (mat.empty()) {
                throw new LoadImageError("无法识别或读取图片: " + filePath);
            } else {
                return mat;
            }
        }
    }

    /**
     * 图片转换
     *
     * @param img
     * @param originImgType
     * @return
     * @throws LoadImageError
     */
    private Mat convertImg(Mat img, Class<?> originImgType) throws LoadImageError {
        int channels = img.channels();
        Mat bgrMat;
        if (channels == 1) {
            bgrMat = new Mat();
            Imgproc.cvtColor(img, bgrMat, 8);
            return bgrMat;
        } else if (channels == 2) {
            return this.cvtTwoToThree(img);
        } else if (channels == 3) {
            if (!String.class.isAssignableFrom(originImgType) && !Path.class.isAssignableFrom(originImgType) && !byte[].class.isAssignableFrom(originImgType) && !BufferedImage.class.isAssignableFrom(originImgType)) {
                return img;
            } else {
                bgrMat = new Mat();
                Imgproc.cvtColor(img, bgrMat, 4);
                return bgrMat;
            }
        } else if (channels == 4) {
            return this.cvtFourToThree(img);
        } else {
            throw new LoadImageError("图像通道数(" + channels + ")不在[1, 2, 3, 4]范围内！");
        }
    }

    /**
     * gray + alpha → BGR
     *
     * @param img
     * @return
     */
    private Mat cvtTwoToThree(Mat img) {
        List<Mat> channels = new ArrayList();
        Core.split(img, channels);
        Mat gray = (Mat) channels.get(0);
        Mat alpha = (Mat) channels.get(1);
        Mat bgr = new Mat();
        Imgproc.cvtColor(gray, bgr, 8);
        Mat notAlpha = new Mat();
        Core.bitwise_not(alpha, notAlpha);
        Mat notAlpha3 = new Mat();
        Imgproc.cvtColor(notAlpha, notAlpha3, 8);
        Mat newImg = new Mat();
        Core.bitwise_and(bgr, bgr, newImg, alpha);
        Core.add(newImg, notAlpha3, newImg);
        return newImg;
    }

    /**
     * RGBA → BGR
     *
     * @param img
     * @return
     */
    private Mat cvtFourToThree(Mat img) {
        List<Mat> channels = new ArrayList();
        Core.split(img, channels);
        Mat r = (Mat) channels.get(0);
        Mat g = (Mat) channels.get(1);
        Mat b = (Mat) channels.get(2);
        Mat a = (Mat) channels.get(3);
        List<Mat> bgrList = new ArrayList();
        bgrList.add(b);
        bgrList.add(g);
        bgrList.add(r);
        Mat bgr = new Mat();
        Core.merge(bgrList, bgr);
        Mat notA = new Mat();
        Core.bitwise_not(a, notA);
        Mat notA3 = new Mat();
        Imgproc.cvtColor(notA, notA3, 8);
        Mat newImg = new Mat();
        Core.bitwise_and(bgr, bgr, newImg, a);
        Scalar meanScalar = Core.mean(newImg);
        double avgColor = (meanScalar.val[0] + meanScalar.val[1] + meanScalar.val[2]) / 3.0;
        if (avgColor <= 0.0) {
            Core.add(newImg, notA3, newImg);
        } else {
            Core.bitwise_not(newImg, newImg);
        }

        return newImg;
    }

    /**
     * 判断文件是否存在
     *
     * @param filePath
     * @throws LoadImageError
     */
    private void verifyExist(String filePath) throws LoadImageError {
        File f = new File(filePath);
        if (!f.exists() || !f.isFile()) {
            throw new LoadImageError("文件不存在: " + filePath);
        }
    }

    /**
     * BufferedImage 转 Mat
     *
     * @param bi BufferedImage图片
     * @return
     */
    private Mat bufferedImageToMat(BufferedImage bi) {
        int width = bi.getWidth();
        int height = bi.getHeight();
        Mat mat = new Mat(height, width, CvType.CV_8UC3);

        for (int y = 0; y < height; ++y) {
            for (int x = 0; x < width; ++x) {
                int pixel = bi.getRGB(x, y);
                int alpha = pixel >> 24 & 255;
                int red = pixel >> 16 & 255;
                int green = pixel >> 8 & 255;
                int blue = pixel & 255;
                mat.put(y, x, new byte[]{(byte) blue, (byte) green, (byte) red});
            }
        }

        if (mat.channels() == 1) {
            Mat grayImg = new Mat();
            Imgproc.cvtColor(mat, grayImg, 6);
            return grayImg;
        } else {
            return mat;
        }
    }
}
