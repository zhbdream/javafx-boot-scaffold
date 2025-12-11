package io.javafxboot.util;

import lombok.extern.slf4j.Slf4j;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * 图片处理工具类
 * 提供常用的图片处理方法
 *
 * @author ceadeal
 * @date 2024
 */
@Slf4j
public class ImageUtil {
    
    /**
     * 读取图片
     */
    public static BufferedImage readImage(String imagePath) {
        try {
            return ImageIO.read(new File(imagePath));
        } catch (IOException e) {
            log.error("读取图片失败: {}", imagePath, e);
            return null;
        }
    }
    
    /**
     * 保存图片
     */
    public static boolean saveImage(BufferedImage image, String imagePath) {
        return saveImage(image, imagePath, "png");
    }
    
    /**
     * 保存图片（指定格式）
     */
    public static boolean saveImage(BufferedImage image, String imagePath, String format) {
        if (image == null) {
            return false;
        }
        try {
            File file = new File(imagePath);
            // 确保父目录存在
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            return ImageIO.write(image, format, file);
        } catch (IOException e) {
            log.error("保存图片失败: {}", imagePath, e);
            return false;
        }
    }
    
    /**
     * 缩放图片
     */
    public static BufferedImage resize(BufferedImage image, int width, int height) {
        if (image == null) {
            return null;
        }
        BufferedImage resized = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = resized.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(image, 0, 0, width, height, null);
        g.dispose();
        return resized;
    }
    
    /**
     * 按比例缩放图片
     */
    public static BufferedImage resizeByScale(BufferedImage image, double scale) {
        if (image == null) {
            return null;
        }
        int width = (int) (image.getWidth() * scale);
        int height = (int) (image.getHeight() * scale);
        return resize(image, width, height);
    }
    
    /**
     * 获取图片宽度
     */
    public static int getWidth(String imagePath) {
        BufferedImage image = readImage(imagePath);
        return image != null ? image.getWidth() : -1;
    }
    
    /**
     * 获取图片高度
     */
    public static int getHeight(String imagePath) {
        BufferedImage image = readImage(imagePath);
        return image != null ? image.getHeight() : -1;
    }
    
    /**
     * 获取图片尺寸
     */
    public static Dimension getSize(String imagePath) {
        BufferedImage image = readImage(imagePath);
        if (image == null) {
            return null;
        }
        return new Dimension(image.getWidth(), image.getHeight());
    }
    
    /**
     * 裁剪图片
     */
    public static BufferedImage crop(BufferedImage image, int x, int y, int width, int height) {
        if (image == null) {
            return null;
        }
        return image.getSubimage(x, y, width, height);
    }
    
    /**
     * 图片格式转换
     */
    public static boolean convertFormat(String sourcePath, String targetPath, String targetFormat) {
        BufferedImage image = readImage(sourcePath);
        if (image == null) {
            return false;
        }
        return saveImage(image, targetPath, targetFormat);
    }
}

