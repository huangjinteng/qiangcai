package com.hjt;

import java.awt.image.BufferedImage;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.imageio.ImageIO;
import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.TessAPI;
import net.sourceforge.tess4j.Tesseract;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;


public class TestDaRunFa {
    private static DataOutputStream dops;
    public static void main(String args[]) {
        ITesseract instance = new Tesseract();
        instance.setDatapath("E:\\tools\\Tesseract-OCR");
//        instance.setLanguage("chi_sim+eng");
        instance.setLanguage("chi_sim+eng");
        instance.setOcrEngineMode(TessAPI.TessOcrEngineMode.OEM_DEFAULT);
        try {
            Process process = Runtime.getRuntime().exec("cmd /c " + adb + " shell");
            OutputStream ops = process.getOutputStream();
            dops = new DataOutputStream(ops);
//            dops.writeBytes("");
//            dops.flush();
        } catch ( Exception e) {
            e.printStackTrace();
        }
        try {
            FileUtils.forceMkdir(new File("Z:\\hjt\\"));
        } catch (IOException e) {
            e.printStackTrace();
        }
        while (true) {
            try {
                Thread.sleep(animation);
                task(instance);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
    private static int animation = 300;
    private static void task(ITesseract instance) {
        try {
            Runtime.getRuntime().exec("cmd /c " + adb + " shell input tap 830 2300").waitFor();

            Thread.sleep(animation);
            Thread.sleep(animation);

            Runtime.getRuntime().exec("cmd /c " + adb + " shell screencap -p /sdcard/screen.png").waitFor();
            Thread.sleep(10);
            Runtime.getRuntime().exec("cmd /c " + adb + " pull /sdcard/screen.png Z:\\hjt\\screen.png").waitFor();

            start = System.currentTimeMillis();
            FileInputStream fis = new FileInputStream("Z:\\hjt\\screen.png");
            cost("fis");
            mainImage = ImageIO.read(fis);
            cost("ImageIO.read");
//            System.out.println("height = " +    image.getHeight() + " width = " + image.getWidth());
            // 2400 1080
            int height = 2400 - 2270;
            int width = 1080 - 750;
//            BufferedImage subImage = mainImage.getSubimage(width, 1000, 400, 100);
            BufferedImage subImage = mainImage.getSubimage(750, 2160, 310, 110);
            cost("image.getSubimage");
            es.execute(() -> {
                try {
                    ImageIO.write(subImage, "PNG", new File("Z:\\hjt\\qaz.png"));
                    cost("ImageIO.write");
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });
            String result = instance.doOCR(subImage).replace(" ", "");
            cost("doOCR");
            System.out.println(result);


            if (StringUtils.isBlank( result.trim() ) || result.contains("订单") ||result.contains("约满") || result.contains("前方")|| result.contains("拥堵")) {
                Runtime.getRuntime().exec("cmd /c " + adb + " shell input tap 970 2300").waitFor();
            } else {

                Runtime.getRuntime().exec("C:/Windows/System32/cmd.exe /k start C:/Users/huangjinteng/beep.bat");
                System.exit(0);
            }
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }

    private static void cost(String str) {
//        System.out.println(str + " = " + (System.currentTimeMillis() - start));
//        start = System.currentTimeMillis();
    }


    private static BufferedImage mainImage;
    private static String adb = "E:\\tools\\platform-tools\\adb";
    private static long start = System.currentTimeMillis();
    private static ExecutorService es = Executors.newFixedThreadPool(2);
}