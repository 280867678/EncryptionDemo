package com.example.encryption;

public class XorEncryption {

    /**
     * XOR 加密/解密字符串
     * @param input 原始字符串（加密或解密）
     * @param key 密钥
     * @return 加密/解密后的字符串（Base64 编码）
     */
    public static String xorEncryptDecrypt(String input, String key) {
        if (key == null || key.isEmpty()) {
            throw new IllegalArgumentException("密钥不能为空");
        }

        char[] inputChars = input.toCharArray();
        char[] keyChars = key.toCharArray();

        // 对每个字符进行 XOR 操作
        for (int i = 0; i < inputChars.length; i++) {
            inputChars[i] = (char) (inputChars[i] ^ keyChars[i % keyChars.length]);
        }

        return new String(inputChars);
    }


    public static String xorCode(String input) {
        if (input == null || input.isEmpty()) {
            throw new IllegalArgumentException("文本不能为空");
        }

        char[] inputChars = input.toCharArray();
//        char[] keyChars = key.toCharArray();

        // 对每个字符进行 XOR 操作
        for (int i = 0; i < inputChars.length; i++) {
            inputChars[i] = (char) (inputChars[i] ^ 202030);
        }

        return new String(inputChars);
    }




//    /**
//     * 将字符串转换为十六进制表示（可选，用于查看加密结果）
//     */
//    public static String toHexString(String input) {
//        StringBuilder hex = new StringBuilder();
//        for (char c : input.toCharArray()) {
//            hex.append(String.format("%02X", (int) c));
//        }
//        return hex.toString();
//    }

//    public static void main(String[] args) {
//        String originalText = "Hello, World!";
//        String key = "secretKey";
//
//        // 加密
//        String encrypted = xorEncryptDecrypt(originalText, key);
//        System.out.println("加密结果 (十六进制): " + toHexString(encrypted));
//
//        // 解密（再次调用 XOR 操作）
//        String decrypted = xorEncryptDecrypt(encrypted, key);
//        System.out.println("解密结果: " + decrypted);
//    }
}
