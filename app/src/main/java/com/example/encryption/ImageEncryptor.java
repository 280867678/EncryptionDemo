package com.example.encryption;



import android.graphics.BitmapFactory;
import android.util.Log;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Locale;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * 图片加密解密工具类（基于原C4721a密钥生成逻辑）
 * 使用AES/CFB/NoPadding算法进行加密
 */
public  class ImageEncryptor {

    private static volatile ImageEncryptor instance;
    private static final String ALGORITHM = "AES/CFB/NoPadding";
    private static final String KEY_ALGORITHM = "AES";
    private static final String CHARSET = "UTF-8";
    private static final String MD5_ALGORITHM = "MD5";

    // 默认加密密钥（与原代码保持一致）
    private static final String DEFAULT_KEY = "e79465cfbbimgkcusimcuekd3b066a6e";

    // IV长度
    private static final int IV_LENGTH = 16;

    private ImageEncryptor() {
        // 私有构造函数
    }

    /**
     * 获取单例实例
     */
    public static ImageEncryptor getInstance() {
        if (instance == null) {
            synchronized (ImageEncryptor.class) {
                if (instance == null) {
                    instance = new ImageEncryptor();
                }
            }
        }
        return instance;
    }

    /**
     * 加密字节数据
     * @param data 原始数据
     * @param key 加密密钥
     * @return 加密后的数据（十六进制字符串格式）
     */
    public byte[] encryptData(byte[] data, String key) {
        try {
            if (data == null || data.length == 0) {
                Log.e("ImageEncryptor", "加密数据为空");
                return null;
            }

            // 生成随机IV
            byte[] iv = generateIV();

            // 使用原代码的密钥生成逻辑
            byte[][] keyMaterial = generateKeyMaterial(32, 16, null, key.getBytes(CHARSET), 0);
            SecretKeySpec secretKeySpec = new SecretKeySpec(keyMaterial[0], KEY_ALGORITHM);
            IvParameterSpec ivParameterSpec = new IvParameterSpec(iv);

            // 初始化加密器
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, ivParameterSpec);

            // 加密数据
            byte[] encryptedData = cipher.doFinal(data);

            // 组合IV和加密数据：IV(16字节) + 加密数据
            byte[] combinedData = new byte[iv.length + encryptedData.length];
            System.arraycopy(iv, 0, combinedData, 0, iv.length);
            System.arraycopy(encryptedData, 0, combinedData, iv.length, encryptedData.length);

            // 转换为十六进制字符串（对应原代码的编码方式）
            return bytesToHexString(combinedData).getBytes(CHARSET);

        } catch (Exception e) {
            Log.e("ImageEncryptor", "加密数据失败", e);
            return null;
        }
    }

    /**
     * 加密字节数据
     * @param data 原始数据
     * @param key 加密密钥
     * @return 加密后的数据（十六进制字符串格式）
     */
    public byte[] encryptData(byte[] data, String key,String ivs) {
        try {
            if (data == null || data.length == 0) {
                Log.e("ImageEncryptor", "加密数据为空");
                return null;
            }

            // 生成随机IV
            byte[] iv = ivs.getBytes(StandardCharsets.UTF_8);

            // 使用原代码的密钥生成逻辑
            byte[][] keyMaterial = generateKeyMaterial(32, 16, null, key.getBytes(CHARSET), 0);
            SecretKeySpec secretKeySpec = new SecretKeySpec(keyMaterial[0], KEY_ALGORITHM);
            IvParameterSpec ivParameterSpec = new IvParameterSpec(iv);

            // 初始化加密器
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, ivParameterSpec);

            // 加密数据
            byte[] encryptedData = cipher.doFinal(data);

            // 组合IV和加密数据：IV(16字节) + 加密数据
            byte[] combinedData = new byte[iv.length + encryptedData.length];
            System.arraycopy(iv, 0, combinedData, 0, iv.length);
            System.arraycopy(encryptedData, 0, combinedData, iv.length, encryptedData.length);

            // 转换为十六进制字符串（对应原代码的编码方式）
            return bytesToHexString(combinedData).getBytes(CHARSET);

        } catch (Exception e) {
            Log.e("ImageEncryptor", "加密数据失败", e);
            return null;
        }
    }

    /**
     * 解密字节数据（与原代码完全兼容）
     */
    public byte[] decryptData(byte[] encryptedData, String key) {
        try {
            if (encryptedData == null || encryptedData.length == 0) {
                Log.e("ImageEncryptor", "解密数据为空");
                return null;
            }

            // 十六进制解码（对应原代码的C4721a.m4933a）
            byte[] decodedData = hexStringToBytes(new String(encryptedData, CHARSET));
            if (decodedData == null || decodedData.length <= 16) {
                Log.e("ImageEncryptor", "解密数据格式错误或长度不足");
                return null;
            }

            // 分离IV和加密数据
            byte[] iv = Arrays.copyOfRange(decodedData, 0, 16);
            byte[] data = Arrays.copyOfRange(decodedData, 16, decodedData.length);

            // 使用原代码的密钥生成逻辑
            byte[][] keyMaterial = generateKeyMaterial(32, 16, null, key.getBytes(CHARSET), 0);
            SecretKeySpec secretKeySpec = new SecretKeySpec(keyMaterial[0], KEY_ALGORITHM);
            IvParameterSpec ivParameterSpec = new IvParameterSpec(iv);

            // 初始化解密器
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, ivParameterSpec);

            return cipher.doFinal(data);

        } catch (Exception e) {
            Log.e("ImageEncryptor", "解密数据失败", e);
            return null;
        }
    }

    /**
     * 加密图片文件
     * @param sourceFile 源图片文件
     * @param targetFile 加密后文件
     * @return 是否加密成功
     */
    public boolean encryptImageFile(File sourceFile, File targetFile) {
        return encryptImageFile(sourceFile, targetFile, DEFAULT_KEY);
    }

    /**
     * 加密图片文件
     * @param sourceFile 源图片文件
     * @param targetFile 加密后文件
     * @return 是否加密成功
     */
    public boolean encryptImageFile(File sourceFile, File targetFile,String key,String iv) {
        FileInputStream fis = null;
        FileOutputStream fos = null;

        try {
            // 检查源文件是否存在
            if (!sourceFile.exists()) {
                Log.e("ImageEncryptor", "源文件不存在: " + sourceFile.getAbsolutePath());
                return false;
            }

            // 读取源文件
            fis = new FileInputStream(sourceFile);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            int length;

            while ((length = fis.read(buffer)) != -1) {
                baos.write(buffer, 0, length);
            }

            byte[] fileData = baos.toByteArray();

            // 加密数据
            byte[] encryptedData = encryptData(fileData, key,iv);
            if (encryptedData == null) {
                Log.e("ImageEncryptor", "数据加密失败");
                return false;
            }

            // 写入加密文件
            fos = new FileOutputStream(targetFile);
            fos.write(encryptedData);
            fos.flush();

            Log.i("ImageEncryptor", "图片加密成功: " + sourceFile.getName() + " -> " + targetFile.getName());
            Log.i("ImageEncryptor", "原文件大小: " + fileData.length + " bytes, 加密后: " + encryptedData.length + " bytes");
            return true;

        } catch (Exception e) {
            Log.e("ImageEncryptor", "加密图片文件失败", e);
            return false;
        } finally {
            try {
                if (fis != null) fis.close();
                if (fos != null) fos.close();
            } catch (IOException e) {
                Log.e("ImageEncryptor", "关闭文件流失败", e);
            }
        }
    }


    /**
     * 加密图片文件（使用指定密钥）
     * @param sourceFile 源图片文件
     * @param targetFile 加密后文件
     * @param key 加密密钥
     * @return 是否加密成功
     */
    public boolean encryptImageFile(File sourceFile, File targetFile, String key) {
        FileInputStream fis = null;
        FileOutputStream fos = null;

        try {
            // 检查源文件是否存在
            if (!sourceFile.exists()) {
                Log.e("ImageEncryptor", "源文件不存在: " + sourceFile.getAbsolutePath());
                return false;
            }

            // 读取源文件
            fis = new FileInputStream(sourceFile);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            int length;

            while ((length = fis.read(buffer)) != -1) {
                baos.write(buffer, 0, length);
            }

            byte[] fileData = baos.toByteArray();

            // 加密数据
            byte[] encryptedData = encryptData(fileData, key);
            if (encryptedData == null) {
                Log.e("ImageEncryptor", "数据加密失败");
                return false;
            }

            // 写入加密文件
            fos = new FileOutputStream(targetFile);
            fos.write(encryptedData);
            fos.flush();

            Log.i("ImageEncryptor", "图片加密成功: " + sourceFile.getName() + " -> " + targetFile.getName());
            Log.i("ImageEncryptor", "原文件大小: " + fileData.length + " bytes, 加密后: " + encryptedData.length + " bytes");
            return true;

        } catch (Exception e) {
            Log.e("ImageEncryptor", "加密图片文件失败", e);
            return false;
        } finally {
            try {
                if (fis != null) fis.close();
                if (fos != null) fos.close();
            } catch (IOException e) {
                Log.e("ImageEncryptor", "关闭文件流失败", e);
            }
        }
    }

    /**
     * 解密图片文件
     * @param encryptedFile 加密文件
     * @param targetFile 解密后文件
     * @return 是否解密成功
     */
    public boolean decryptImageFile(File encryptedFile, File targetFile) {
        return decryptImageFile(encryptedFile, targetFile, DEFAULT_KEY);
    }

    /**
     * 解密图片文件（使用指定密钥）
     * @param encryptedFile 加密文件
     * @param targetFile 解密后文件
     * @param key 解密密钥
     * @return 是否解密成功
     */
    public boolean decryptImageFile(File encryptedFile, File targetFile, String key) {
        FileInputStream fis = null;
        FileOutputStream fos = null;

        try {
            // 检查加密文件是否存在
            if (!encryptedFile.exists()) {
                Log.e("ImageEncryptor", "加密文件不存在: " + encryptedFile.getAbsolutePath());
                return false;
            }

            // 读取加密文件
            fis = new FileInputStream(encryptedFile);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            int length;

            while ((length = fis.read(buffer)) != -1) {
                baos.write(buffer, 0, length);
            }

            byte[] encryptedData = baos.toByteArray();

            // 解密数据
            byte[] decryptedData = decryptData(encryptedData, key);
            if (decryptedData == null) {
                Log.e("ImageEncryptor", "数据解密失败");
                return false;
            }

            // 写入解密文件
            fos = new FileOutputStream(targetFile);
            fos.write(decryptedData);
            fos.flush();

            Log.i("ImageEncryptor", "图片解密成功: " + encryptedFile.getName() + " -> " + targetFile.getName());
            Log.i("ImageEncryptor", "加密文件大小: " + encryptedData.length + " bytes, 解密后: " + decryptedData.length + " bytes");
            return true;

        } catch (Exception e) {
            Log.e("ImageEncryptor", "解密图片文件失败", e);
            return false;
        } finally {
            try {
                if (fis != null) fis.close();
                if (fos != null) fos.close();
            } catch (IOException e) {
                Log.e("ImageEncryptor", "关闭文件流失败", e);
            }
        }
    }

    /**
     * 检查文件是否为有效图片
     */
    public static boolean isValidImage(String filePath) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(filePath, options);
        return options.outMimeType != null;
    }

    /**
     * 生成随机IV
     */
    public byte[] generateIV() {
        byte[] iv = new byte[IV_LENGTH];
        new SecureRandom().nextBytes(iv);
        return iv;
    }

    /**
     * 密钥生成逻辑（与原代码C4721a.m4934a完全一致）
     */
    private byte[][] generateKeyMaterial(int keyLen, int ivLen, byte[] salt, byte[] password, int iterations) throws Exception {
        MessageDigest digest = MessageDigest.getInstance(MD5_ALGORITHM);
        byte[] key = new byte[keyLen];
        byte[] iv = new byte[ivLen];
        byte[][] result = {key, iv};

        if (password == null) {
            return result;
        }

        byte[] lastDigest = null;
        int keyRemaining = keyLen;
        int ivRemaining = ivLen;
        int keyIndex = 0;
        int ivIndex = 0;
        int round = 0;

        while (true) {
            digest.reset();

            // 第round+1轮
            if (round > 0) {
                digest.update(lastDigest);
            }
            digest.update(password);

            if (salt != null) {
                digest.update(salt, 0, 8);
            }

            byte[] currentDigest = digest.digest();

            // 迭代计算
            for (int i = 1; i < iterations; i++) {
                digest.reset();
                digest.update(currentDigest);
                currentDigest = digest.digest();
            }

            int digestIndex = 0;

            // 填充密钥
            if (keyRemaining > 0) {
                while (keyRemaining != 0 && digestIndex != currentDigest.length) {
                    key[keyIndex] = currentDigest[digestIndex];
                    keyRemaining--;
                    digestIndex++;
                    keyIndex++;
                }
            }

            // 填充IV
            if (ivRemaining > 0 && digestIndex != currentDigest.length) {
                while (ivRemaining != 0 && digestIndex != currentDigest.length) {
                    iv[ivIndex] = currentDigest[digestIndex];
                    ivRemaining--;
                    digestIndex++;
                    ivIndex++;
                }
            }

            // 检查是否完成
            if (keyRemaining == 0 && ivRemaining == 0) {
                break;
            }

            round++;
            lastDigest = currentDigest;
        }

        // 清理临时数据
        for (int i = 0; i < lastDigest.length; i++) {
            lastDigest[i] = 0;
        }

        return result;
    }

    /**
     * 字节数组转十六进制字符串（对应C4721a.m4933a的逆操作）
     */
    private String bytesToHexString(byte[] bytes) {
        if (bytes == null) {
            return null;
        }
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xFF & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString().toUpperCase();
    }

    /**
     * 十六进制字符串转字节数组（与原代码C4721a.m4933a完全一致）
     */
    private byte[] hexStringToBytes(String hexString) {
        if (hexString == null) {
            return null;
        }
        int length = hexString.length();
        if (length % 2 == 1) {
            return null;
        }
        int byteCount = length / 2;
        byte[] bytes = new byte[byteCount];
        for (int i = 0; i < byteCount; i++) {
            int strIndex = i * 2;
            bytes[i] = (byte) Integer.parseInt(hexString.substring(strIndex, strIndex + 2), 16);
        }
        return bytes;
    }

//    /**
//     * 使用示例
//     */
//    public static void main(String[] args) {
//        ImageEncryptor encryptor = ImageEncryptor.getInstance();
//
//        // 示例文件路径
//        File sourceImage = new File("/path/to/source/image.jpg");
//        File encryptedImage = new File("/path/to/encrypted/image.enc");
//        File decryptedImage = new File("/path/to/decrypted/image.jpg");
//
//        // 加密图片
//        boolean encryptSuccess = encryptor.encryptImageFile(sourceImage, encryptedImage);
//        if (encryptSuccess) {
//            Log.i("ImageEncryptor", "图片加密完成");
//
//            // 解密图片
//            boolean decryptSuccess = encryptor.decryptImageFile(encryptedImage, decryptedImage);
//            if (decryptSuccess) {
//                Log.i("ImageEncryptor", "图片解密完成");
//
//                // 验证图片有效性
//                if (isValidImage(decryptedImage.getAbsolutePath())) {
//                    Log.i("ImageEncryptor", "解密后的图片有效");
//                } else {
//                    Log.e("ImageEncryptor", "解密后的图片无效");
//                }
//            }
//        }
//    }
}
