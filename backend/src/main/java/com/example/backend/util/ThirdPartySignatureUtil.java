package com.example.backend.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.time.ZoneId;
import java.util.*;

/**
 * 第三方接口签名工具类
 * 实现POP签名算法：HmacSHA1 + Base64
 */
@Slf4j
public class ThirdPartySignatureUtil {

    private static final String DATE_FORMAT_STRING = "yyyy-MM-dd HH:mm:ss";
    private static final String TIME_ZONE = "Asia/Shanghai";
    private static final String CHARSET = "UTF-8";
    private static final String ALGORITHM_HMAC_SHA1 = "HmacSHA1";

    /**
     * 生成当前时间戳
     *
     * @return 时间戳字符串，格式：yyyy-MM-dd HH:mm:ss
     */
    public static String generateTimestamp() {
        SimpleDateFormat df = new SimpleDateFormat(DATE_FORMAT_STRING);
        df.setTimeZone(TimeZone.getTimeZone(TIME_ZONE));
        return df.format(new Date());
    }

    /**
     * 特殊URL编码
     * 在一般的URLEncode后再增加三种字符替换：
     * 加号（+）替换成 %20、星号（*）替换成 %2A、%7E 替换回波浪号（~）
     *
     * @param value 待编码的值
     * @return 编码后的字符串
     * @throws UnsupportedEncodingException 编码异常
     */
    public static String specialUrlEncode(String value) throws UnsupportedEncodingException {
        if (StringUtils.isBlank(value)) {
            return "";
        }
        return URLEncoder.encode(value, CHARSET)
                .replace("+", "%20")
                .replace("*", "%2A")
                .replace("%7E", "~");
    }

    /**
     * 构造待签名字符串
     *
     * @param url        请求路径
     * @param method     HTTP方法
     * @param appKey     应用Key
     * @param timestamp  时间戳
     * @param parasMap   业务参数Map
     * @return 待签名字符串
     * @throws UnsupportedEncodingException 编码异常
     */
    public static String buildSignString(String url, String method, String appKey,
                                       String timestamp, Map<String, Object> parasMap)
            throws UnsupportedEncodingException {
        // 复制参数避免修改原参数
        Map<String, Object> params = new HashMap<>(parasMap);

        // 加入appKey
        params.put("appKey", appKey);
        // 加入timestamp时间参数
        params.put("timestamp", timestamp);

        // 根据参数Key排序
        TreeMap<String, Object> sortParasMap = new TreeMap<>(params);

        // 把排序后的参数顺序拼接成如下格式：specialUrlEncode(参数Key) + "=" + specialUrlEncode(参数值)
        Iterator<String> it = sortParasMap.keySet().iterator();
        StringBuilder sortQueryStringTmp = new StringBuilder();
        while (it.hasNext()) {
            String key = it.next();
            sortQueryStringTmp.append("&")
                    .append(specialUrlEncode(key))
                    .append("=")
                    .append(specialUrlEncode(String.valueOf(sortParasMap.get(key))));
        }
        String sortedQueryString = sortQueryStringTmp.substring(1); // 去除第一个多余的&符号

        // 按POP的签名规则拼接成最终的待签名串
        // 规则：HTTPMethod + "&" + specialUrlEncode(url) + "&" + specialUrlEncode(sortedQueryString)
        return method.toUpperCase() + "&" +
                specialUrlEncode(url) + "&" +
                specialUrlEncode(sortedQueryString);
    }

    /**
     * 计算签名
     *
     * @param appSecret     应用密钥（注意：POP要求需要后面多加一个"&"字符，即appSecret + "&"）
     * @param stringToSign  待签名字符串
     * @return 签名结果
     * @throws NoSuchAlgorithmException 算法异常
     * @throws InvalidKeyException      密钥异常
     * @throws UnsupportedEncodingException 编码异常
     */
    public static String sign(String appSecret, String stringToSign)
            throws NoSuchAlgorithmException, InvalidKeyException, UnsupportedEncodingException {
        // POP要求需要后面多加一个"&"字符
        String secretWithAmp = appSecret + "&";
        
        SecretKeySpec signingKey = new SecretKeySpec(secretWithAmp.getBytes(CHARSET), ALGORITHM_HMAC_SHA1);
        Mac mac = Mac.getInstance(ALGORITHM_HMAC_SHA1);
        mac.init(signingKey);
        byte[] signData = mac.doFinal(stringToSign.getBytes(CHARSET));
        return Base64.getEncoder().encodeToString(signData);
    }

    /**
     * 主入口方法：生成签名
     *
     * @param method    HTTP方法（GET/POST等）
     * @param path      请求路径
     * @param queryParams 业务查询参数
     * @param appKey    应用Key
     * @param appSecret 应用密钥
     * @param timestamp 时间戳
     * @return 签名字符串
     * @throws Exception 签名过程中的各种异常
     */
    public static String generateSignature(String method, String path,
                                         Map<String, Object> queryParams,
                                         String appKey, String appSecret, String timestamp) throws Exception {
        try {
            String stringToSign = buildSignString(path, method, appKey, timestamp, queryParams);
            log.debug("待签名字符串: {}", stringToSign);
            
            String signature = sign(appSecret, stringToSign);
            log.debug("生成签名: {}", signature);
            
            return signature;
        } catch (Exception e) {
            log.error("生成签名失败: method={}, path={}, appKey={}", method, path, appKey, e);
            throw e;
        }
    }

    /**
     * 便捷方法：生成签名（自动生成时间戳）
     *
     * @param method    HTTP方法
     * @param path      请求路径
     * @param queryParams 业务查询参数
     * @param appKey    应用Key
     * @param appSecret 应用密钥
     * @return 签名字符串
     * @throws Exception 签名过程中的各种异常
     */
    public static String generateSignature(String method, String path,
                                         Map<String, Object> queryParams,
                                         String appKey, String appSecret) throws Exception {
        String timestamp = generateTimestamp();
        return generateSignature(method, path, queryParams, appKey, appSecret, timestamp);
    }
}