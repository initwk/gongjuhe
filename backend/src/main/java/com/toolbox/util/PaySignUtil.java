package com.toolbox.util;

import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.util.*;

public class PaySignUtil {

    public static boolean verifyWxSign(Map<String, String> params, String apiKey) {
        String sign = params.remove("sign");
        List<String> keys = new ArrayList<>(params.keySet());
        Collections.sort(keys);
        StringBuilder sb = new StringBuilder();
        for (String key : keys) {
            String val = params.get(key);
            if (val != null && !val.isEmpty()) {
                sb.append(key).append("=").append(val).append("&");
            }
        }
        sb.append("key=").append(apiKey);
        String calculated = md5(sb.toString()).toUpperCase();
        return calculated.equals(sign);
    }

    public static boolean verifyAliSign(Map<String, String> params, String publicKeyStr) {
        try {
            String sign = params.remove("sign");
            String signType = params.remove("sign_type");
            List<String> keys = new ArrayList<>(params.keySet());
            Collections.sort(keys);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < keys.size(); i++) {
                String val = params.get(keys.get(i));
                if (val != null && !val.isEmpty()) {
                    if (sb.length() > 0) sb.append("&");
                    sb.append(keys.get(i)).append("=").append(val);
                }
            }
            byte[] keyBytes = Base64.getDecoder().decode(publicKeyStr);
            X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);
            PublicKey publicKey = KeyFactory.getInstance("RSA").generatePublic(keySpec);
            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initVerify(publicKey);
            signature.update(sb.toString().getBytes("UTF-8"));
            return signature.verify(Base64.getDecoder().decode(sign));
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private static String md5(String input) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(input.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) sb.append(String.format("%02x", b & 0xff));
            return sb.toString();
        } catch (Exception e) { throw new RuntimeException(e); }
    }
}
