package com.lm.blogmanagement.Utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class Md5Util {

    private static final char[] HEX_CHARS = {'0','1','2','3','4','5','6','7','8','9','a','b','c','d','e','f'};

    public static String md5(String str) {
        if (str == null || str.isEmpty()) {
            return null;
        }

        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] bytes = md.digest(str.getBytes());

            // 使用 HEX_CHARS 转换，确保不报错、不警告
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(HEX_CHARS[(b >> 4) & 0x0F]);
                sb.append(HEX_CHARS[b & 0x0F]);
            }
            return sb.toString();

        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return null;
        }
    }
}