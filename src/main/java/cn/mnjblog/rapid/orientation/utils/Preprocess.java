package cn.mnjblog.rapid.orientation.utils;

import org.opencv.core.*;
import org.opencv.imgproc.Imgproc;

import java.util.Random;

/**
 * 预处理
 * @author wuyajun
 * @version 1.0.0
 * @description Preprocess
 * @date 2025/8/14 11:24
 */
public class Preprocess {
    private ResizeImage resizeImg;
    private CropImage cropImg;
    private RandCropImageV2 randCrop;
    private NormalizeImage normalImg;
    private ToCHWImage cvtChannel;
    private int batchSize = 3;

    public Preprocess(int batchSize) {
        this.resizeImg = new ResizeImage(0, 256);
        this.cropImg = new CropImage(224);
        this.randCrop = new RandCropImageV2(224);
        this.normalImg = new NormalizeImage();
        this.cvtChannel = new ToCHWImage();
        this.batchSize = batchSize;
    }

    public float[][][][] call(Mat img) {
        Mat oriImg = resizeImg.apply(img);

        float[][][][] normImgBatch = new float[batchSize][][][];

        for (int i = 0; i < batchSize; i++) {
            Mat croppedImg = cropImg.apply(oriImg.clone());
            Mat normalizedImg = normalImg.apply(croppedImg);
            float[][][] chwImg = cvtChannel.apply(normalizedImg);
            normImgBatch[i] = chwImg;
        }

        return normImgBatch;
    }

    static class ResizeImage {
        private Integer resizeShort;
        private Integer w;
        private Integer h;

        public ResizeImage(Integer size, Integer resizeShort) {
            if (resizeShort != null && resizeShort > 0) {
                this.resizeShort = resizeShort;
                this.w = null;
                this.h = null;
            } else if (size != null) {
                this.resizeShort = null;
                this.w = size;
                this.h = size;
            } else {
                throw new IllegalArgumentException(
                        "invalid params for ResizeImage for both 'size' and 'resize_short' are None"
                );
            }
        }

        public Mat apply(Mat img) {
            int imgH = img.rows();
            int imgW = img.cols();

            int targetW = w != null ? w : 0;
            int targetH = h != null ? h : 0;

            if (resizeShort != null) {
                double percent = (double) resizeShort / Math.min(imgW, imgH);
                targetW = (int) Math.round(imgW * percent);
                targetH = (int) Math.round(imgH * percent);
            }

            Mat resizedImg = new Mat();
            Imgproc.resize(img, resizedImg, new Size(targetW, targetH), 0, 0, Imgproc.INTER_LANCZOS4);
            return resizedImg;
        }
    }

    static class CropImage {
        private int[] size;

        public CropImage(int size) {
            this.size = new int[]{size, size};
        }

        public CropImage(int[] size) {
            this.size = size;
        }

        public Mat apply(Mat img) {
            int w = size[0];
            int h = size[1];
            int imgH = img.rows();
            int imgW = img.cols();

            if (imgH < h || imgW < w) {
                throw new IllegalArgumentException(
                        String.format("The size(%d, %d) of CropImage must be greater than size(%d, %d) of image.",
                                h, w, imgH, imgW)
                );
            }

            int wStart = (imgW - w) / 2;
            int hStart = (imgH - h) / 2;

            int wEnd = wStart + w;
            int hEnd = hStart + h;

            return img.submat(hStart, hEnd, wStart, wEnd);
        }
    }

    static class RandCropImageV2 {
        private int[] size;
        private Random random = new Random();

        public RandCropImageV2(int size) {
            this.size = new int[]{size, size};
        }

        public RandCropImageV2(int[] size) {
            this.size = size;
        }

        public Mat apply(Mat img) {
            int imgH = img.rows();
            int imgW = img.cols();

            int tw = size[1];
            int th = size[0];

            if (imgH + 1 < th || imgW + 1 < tw) {
                throw new IllegalArgumentException(
                        String.format("Required crop size (%d, %d) is larger then input image size (%d, %d)",
                                th, tw, imgH, imgW)
                );
            }

            if (imgW == tw && imgH == th) {
                return img;
            }

            int top = random.nextInt(imgH - th + 1);
            int left = random.nextInt(imgW - tw + 1);
            return img.submat(top, top + th, left, left + tw);
        }
    }

    static class NormalizeImage {
        private float scale;
        private float[][][] mean;
        private float[][][] std;

        public NormalizeImage() {
            this.scale = 1.0f / 255.0f;
            float[] meanVals = {0.485f, 0.456f, 0.406f};
            float[] stdVals = {0.229f, 0.224f, 0.225f};

            // Reshape to [1, 1, 3]
            this.mean = new float[1][1][3];
            this.std = new float[1][1][3];

            for (int i = 0; i < 3; i++) {
                this.mean[0][0][i] = meanVals[i];
                this.std[0][0][i] = stdVals[i];
            }
        }

        public Mat apply(Mat img) {
            // Convert to float
            Mat floatImg = new Mat();
            img.convertTo(floatImg, CvType.CV_32FC3);

            // Scale: img * scale
            Mat scaledImg = new Mat();
            floatImg.convertTo(scaledImg, CvType.CV_32FC3, scale);

            // Subtract mean and divide by std
            Scalar meanScalar = new Scalar(0.485, 0.456, 0.406);
            Scalar stdScalar = new Scalar(0.229, 0.224, 0.225);

            Mat normalizedImg = new Mat();
            Core.subtract(scaledImg, meanScalar, normalizedImg);
            Core.divide(normalizedImg, stdScalar, normalizedImg);

            return normalizedImg;
        }
    }

    static class ToCHWImage {
        public float[][][] apply(Mat img) {
            int h = img.rows();
            int w = img.cols();
            int c = img.channels();

            float[][][] output = new float[c][h][w];

            for (int row = 0; row < h; row++) {
                for (int col = 0; col < w; col++) {
                    double[] pixel = img.get(row, col);
                    for (int ch = 0; ch < c; ch++) {
                        output[ch][row][col] = (float) pixel[ch];
                    }
                }
            }
            return output;
        }
    }
}
