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


public class TestDingDong {
    private static DataOutputStream dops;
    public static void main(String args[]) {
        ITesseract instance = new Tesseract();
        instance.setDatapath("E:\\tools\\Tesseract-OCR");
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
    private static int animation = 1000;
    private static void task(ITesseract instance) {
        try {
            toSettle();
            Thread.sleep(animation);
            toPay();
            Thread.sleep(animation);

            Runtime.getRuntime().exec("cmd /c " + adb + " shell screencap -p /sdcard/screen.png").waitFor();
            Thread.sleep(10);
            Runtime.getRuntime().exec("cmd /c " + adb + " pull /sdcard/screen.png Z:\\hjt\\screen.png").waitFor();
//            InputStream is = Runtime.getRuntime().exec("cmd /c " + adb + " pull /sdcard/screen.png D:\\screen.png").getInputStream();
//            BufferedReader input = new BufferedReader(new InputStreamReader(is,"GBK"));
//            String s = "";
//            while ((s = input.readLine()) != null) {
//                System.out.println("s = " + s);
//            }
            start = System.currentTimeMillis();
            FileInputStream fis = new FileInputStream("Z:\\hjt\\screen.png");
            cost("fis");
            image = ImageIO.read(fis);
            cost("ImageIO.read");
//            System.out.println("height = " +    image.getHeight() + " width = " + image.getWidth());
            // 2400 1080
            int height = image.getHeight() / 2 - 50;
            int width = 300;
            image = image.getSubimage(width, height, image.getWidth() - width, height - 300);
            cost("image.getSubimage");
            es.execute(() -> {
                try {
                    ImageIO.write(image, "PNG", new File("Z:\\hjt\\qaz.png"));
                    cost("ImageIO.write");
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });
            String result = instance.doOCR(image).replace(" ", "");
            cost("doOCR");
            System.out.println(result);
            if(result.contains("前页面拥挤")){
                Runtime.getRuntime().exec("cmd /c " + adb + " shell input tap 560 1600").waitFor();
                Thread.sleep(50);
                Runtime.getRuntime().exec("cmd /c " + adb + " shell input tap 70 220").waitFor();
            } else if (result.contains("消")) {
                Runtime.getRuntime().exec("cmd /c " + adb + " shell input tap 300 1600").waitFor();
                Thread.sleep(50);
                Runtime.getRuntime().exec("cmd /c " + adb + " shell input tap 70 220").waitFor();
            } else {
                if (result.contains("特殊") || result.contains("#")) {
                    exitClick();
                    return;
                }
                int character = findChar(result, "-");
                int china = findChar(result, "约满");
                int traffic = findChar(result, "交通");
//                System.out.println("character = " + character + " china = " + china);
                if (character == china || character == traffic) {
                    exitClick();
                } else {
                    es.execute(()->{
                        try {
                            chooseTime();
                            Runtime.getRuntime().exec("C:/Windows/System32/cmd.exe /k start C:/Users/huangjinteng/beep.bat");
                            System.exit(0);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    });
                }
            }
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }

    private static int findChar(String input, String target) {
        return StringUtils.countMatches(input, target);
    }

    private static void exitClick() {
        try {
            Runtime.getRuntime().exec("cmd /c " + adb + " shell input tap 70 220").waitFor();
            Thread.sleep(50);
            Runtime.getRuntime().exec("cmd /c " + adb + " shell input tap 70 220").waitFor();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void cost(String str) {
//        System.out.println(str + " = " + (System.currentTimeMillis() - start));
//        start = System.currentTimeMillis();
    }

    private static void chooseTime() {
        // x = 600 , y = 1220  1340 1450 1560
        try {
            // 为何 1450 放在第一排，可能会击穿，点到下边的"优惠券"，所以先把优惠券的这排点了
            Runtime.getRuntime().exec("cmd /c " + adb + " shell input tap 600 1450").waitFor();
            Runtime.getRuntime().exec("cmd /c " + adb + " shell input tap 600 1560").waitFor();

            Runtime.getRuntime().exec("cmd /c " + adb + " shell input tap 600 1220").waitFor();
            Runtime.getRuntime().exec("cmd /c " + adb + " shell input tap 600 1340").waitFor();
            Thread.sleep(100);
            toPay();
        } catch (Exception e) {
            e.printStackTrace();
        }
//        System.out.println(str + " = " + (System.currentTimeMillis() - start));
//        start = System.currentTimeMillis();
    }

    private static void toPay(){
        try {
            Runtime.getRuntime().exec("cmd /c " + adb + " shell input tap 950 2300").waitFor();
//            Thread.sleep(20);
//            Runtime.getRuntime().exec("cmd /c " + adb + " shell input tap 950 2300").waitFor();
//
//            dops.writeBytes("cmd /c " + adb + " shell input tap 950 2300");
//            dops.flush();
//            Thread.sleep(100);
//            dops.writeBytes("cmd /c " + adb + " shell input tap 950 2300");
//            dops.flush();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void toSettle(){
        try {
            Runtime.getRuntime().exec("cmd /c " + adb + " shell input tap 830 2250").waitFor();
            Thread.sleep(20);
            Runtime.getRuntime().exec("cmd /c " + adb + " shell input tap 830 2250").waitFor();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static BufferedImage image;
    private static String adb = "E:\\tools\\platform-tools\\adb";
    private static long start = System.currentTimeMillis();
    private static ExecutorService es = Executors.newFixedThreadPool(2);
}