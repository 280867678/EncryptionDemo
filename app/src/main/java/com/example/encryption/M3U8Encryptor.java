package com.example.encryption;

import android.util.Log;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.Writer;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Locale;

public class M3U8Encryptor {
    private static final String KEY = "e79465cfbbimgkcusimcuekd3b066a6e"; // 与解密端保持一致
    private static final String TRANSFORMATION = "AES/CFB/NoPadding";

    /**
     * 加密 TS 文件分片
     * @param tsData 原始 TS 分片的字节数据
     * @return 格式为 [IV(16字节)] + [加密后的TS数据] 的字节数组，IV 是随机生成的。
     */
    public static byte[] encryptTsSegment(byte[] tsData) throws Exception {
        // 生成一个随机的 16 字节初始化向量 (IV)
        SecureRandom secureRandom = new SecureRandom();
        byte[] iv = new byte[16];
        secureRandom.nextBytes(iv);

        SecretKeySpec secretKeySpec = new SecretKeySpec(KEY.getBytes("UTF-8"), "AES");
        IvParameterSpec ivParameterSpec = new IvParameterSpec(iv);

        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, ivParameterSpec);
        byte[] encryptedData = cipher.doFinal(tsData);

        // 将 IV 和加密后的数据拼接在一起，这是解密时读取 IV 的依据
        byte[] result = new byte[iv.length + encryptedData.length];
        System.arraycopy(iv, 0, result, 0, iv.length);
        System.arraycopy(encryptedData, 0, result, iv.length, encryptedData.length);

        return result;
    }








    /**
     * 使用 AES-CFB 模式加密 M3U8 内容
     */
    public static String encryptM3U8Content(String originalContent, HLSEncryptionHelper.EncryptionKeys keys) {
        try {
            // 生成随机 IV（16字节）
            SecureRandom secureRandom = new SecureRandom();
            byte[] iv = new byte[16];
            secureRandom.nextBytes(iv);

            // 使用提供的密钥
            String key = "e79465cfbbimgkcusimcuekd3b066a6e"; // 与解密端保持一致

            // 准备密钥和加密器
            byte[][] keyAndIv = generateKeyAndIV(32, 16, null, key.getBytes("UTF-8"), 0);
            SecretKeySpec secretKeySpec = new SecretKeySpec(keyAndIv[0], "AES");
            IvParameterSpec ivParameterSpec = new IvParameterSpec(iv);

            Cipher cipher = Cipher.getInstance("AES/CFB/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, ivParameterSpec);

            // 加密内容
            byte[] encryptedData = cipher.doFinal(originalContent.getBytes("UTF-8"));

            // 组合 IV + 加密数据
            byte[] combined = new byte[iv.length + encryptedData.length];
            System.arraycopy(iv, 0, combined, 0, iv.length);
            System.arraycopy(encryptedData, 0, combined, iv.length, encryptedData.length);

            // 转换为十六进制字符串格式（与您的解密代码匹配）
            return bytesToHex(combined);

        } catch (Exception e) {
            Log.e("M3U8Encryption", "Failed to encrypt M3U8 content", e);
            // 如果加密失败，返回原始内容
            return originalContent;
        }
    }

    /**
     * 解密方法 - 与encryptM3U8Content方法对应
     */
    public static String decryptM3U8Content(String encryptedHex, String key) {
        try {
            // 将十六进制字符串转换为字节数组
            byte[] encryptedBytes = hexStringToByteArray(encryptedHex);

            // 分离IV（前16字节）和加密数据
            byte[] iv = Arrays.copyOfRange(encryptedBytes, 0, 16);
            byte[] encryptedData = Arrays.copyOfRange(encryptedBytes, 16, encryptedBytes.length);

            // 密钥派生（与加密时相同）
            byte[][] derivedKeys = deriveKeyAndIV(32, 16, null, key.getBytes("UTF-8"), 0);
            SecretKeySpec secretKeySpec = new SecretKeySpec(derivedKeys[0], "AES");
            IvParameterSpec ivParameterSpec = new IvParameterSpec(iv);

            // 解密
            Cipher cipher = Cipher.getInstance("AES/CFB/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, ivParameterSpec);
            byte[] decryptedData = cipher.doFinal(encryptedData);

            return new String(decryptedData, "UTF-8");

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 十六进制字符串转字节数组
     */
    private static byte[] hexStringToByteArray(String hex) {
        int len = hex.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(hex.charAt(i), 16) << 4)
                    + Character.digit(hex.charAt(i+1), 16));
        }
        return data;
    }

    /**
     * 字节数组转十六进制字符串（与您的 Cfb_256crypt 类中的格式匹配）
     */
    public static String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString().toUpperCase();
    }

    /**
     * 生成密钥和IV（复制自您的 Cfb_256crypt 类）
     */
    public static byte[][] generateKeyAndIV(int keyLength, int ivLength, byte[] salt, byte[] password, int iterationCount)
            throws Exception {
        // 这里直接复制您 Cfb_256crypt 类中的 m15640a 方法逻辑
        MessageDigest digest = MessageDigest.getInstance("MD5");

        byte[] key = new byte[keyLength];
        byte[] iv = new byte[ivLength];
        byte[][] result = {key, iv};

        if (password == null) {
            return result;
        }

        byte[] previous = null;
        int keyIndex = 0;
        int ivIndex = 0;
        int keyRemaining = keyLength;
        int ivRemaining = ivLength;
        int iteration = 0;

        while (keyRemaining > 0 || ivRemaining > 0) {
            iteration++;

            digest.reset();
            if (iteration > 1) {
                digest.update(previous);
            }
            digest.update(password);
            if (salt != null) {
                digest.update(salt, 0, 8);
            }

            byte[] current = digest.digest();
            for (int i = 1; i < iterationCount; i++) {
                digest.reset();
                digest.update(current);
                current = digest.digest();
            }

            int used = 0;

            // 填充密钥
            if (keyRemaining > 0) {
                int keyCopy = Math.min(keyRemaining, current.length - used);
                System.arraycopy(current, used, key, keyIndex, keyCopy);
                keyIndex += keyCopy;
                keyRemaining -= keyCopy;
                used += keyCopy;
            }

            // 填充IV
            if (ivRemaining > 0 && used < current.length) {
                int ivCopy = Math.min(ivRemaining, current.length - used);
                System.arraycopy(current, used, iv, ivIndex, ivCopy);
                ivIndex += ivCopy;
                ivRemaining -= ivCopy;
            }

            previous = current;
        }

        // 清理临时数据
        Arrays.fill(previous, (byte) 0);

        return result;
    }



    public static void copy(InputStream inputStream, Writer writer, String str) throws IOException {
        if (str == null) {
            copy(inputStream, writer);
        } else {
            copy(new InputStreamReader(inputStream, str), writer);
        }
    }

    public static void copy(InputStream inputStream, Writer writer) throws IOException {
        copy(new InputStreamReader(inputStream), writer);
    }


    public static int copy(Reader reader, Writer writer) throws IOException {
        long copyLarge = copyLarge(reader, writer);
        if (copyLarge > 2147483647L) {
            return -1;
        }
        return (int) copyLarge;
    }

    public static long copyLarge(Reader reader, Writer writer) throws IOException {
        char[] cArr = new char[4096];
        long j = 0;
        while (true) {
            int read = reader.read(cArr);
            if (-1 == read) {
                return j;
            }
            writer.write(cArr, 0, read);
            j += (long) read;
        }
    }




    /**
     * 密钥派生方法 - 与您的 m15640a 方法对应
     * 从原始密钥派生出实际的加密密钥和IV
     *
     * @param keyLength 密钥长度（字节数），通常为32（AES-256）
     * @param ivLength IV长度（字节数），通常为16
     * @param salt 盐值，可以为null
     * @param password 原始密钥字节数组
     * @param iterationCount 迭代次数
     * @return 二维字节数组，[0]=密钥，[1]=IV
     */
    public static byte[][] deriveKeyAndIV(int keyLength, int ivLength, byte[] salt,
                                          byte[] password, int iterationCount) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("MD5");

        byte[] key = new byte[keyLength];
        byte[] iv = new byte[ivLength];
        byte[][] result = {key, iv};

        if (password == null) {
            return result;
        }

        byte[] previous = null;
        int keyIndex = 0;
        int ivIndex = 0;
        int keyRemaining = keyLength;
        int ivRemaining = ivLength;
        int iteration = 0;

        while (keyRemaining > 0 || ivRemaining > 0) {
            iteration++;

            digest.reset();
            if (iteration > 1) {
                digest.update(previous);
            }
            digest.update(password);
            if (salt != null) {
                digest.update(salt, 0, 8); // 只使用盐值的前8字节
            }

            byte[] current = digest.digest();

            // 迭代哈希（如果iterationCount > 1）
            for (int i = 1; i < iterationCount; i++) {
                digest.reset();
                digest.update(current);
                current = digest.digest();
            }

            int used = 0;

            // 填充密钥
            if (keyRemaining > 0) {
                int keyCopy = Math.min(keyRemaining, current.length - used);
                System.arraycopy(current, used, key, keyIndex, keyCopy);
                keyIndex += keyCopy;
                keyRemaining -= keyCopy;
                used += keyCopy;
            }

            // 填充IV
            if (ivRemaining > 0 && used < current.length) {
                int ivCopy = Math.min(ivRemaining, current.length - used);
                System.arraycopy(current, used, iv, ivIndex, ivCopy);
                ivIndex += ivCopy;
                ivRemaining -= ivCopy;
            }

            previous = current;
        }

        // 清理临时数据
        if (previous != null) {
            Arrays.fill(previous, (byte) 0);
        }

        return result;
    }



}
