package com.example.backend.util;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ThirdPartySignatureUtilTest {

    @Test
    void testGenerateTimestamp() {
        String timestamp = ThirdPartySignatureUtil.generateTimestamp();
        assertNotNull(timestamp);
        assertTrue(timestamp.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}"));
        System.out.println("Generated timestamp: " + timestamp);
    }

    @Test
    void testSpecialUrlEncode() throws Exception {
        // 测试正常情况
        assertEquals("hello%20world", ThirdPartySignatureUtil.specialUrlEncode("hello world"));
        assertEquals("a%2Ab%2Ac", ThirdPartySignatureUtil.specialUrlEncode("a*b*c"));
        assertEquals("test~value", ThirdPartySignatureUtil.specialUrlEncode("test~value"));
        
        // 测试空值
        assertEquals("", ThirdPartySignatureUtil.specialUrlEncode(""));
        assertEquals("", ThirdPartySignatureUtil.specialUrlEncode(null));
        
        System.out.println("Special URL encode test passed");
    }

    @Test
    void testBuildSignString() throws Exception {
        String url = "/api/v1/dataapi/execute/dict/query";
        String method = "GET";
        String appKey = "test-app-key";
        String timestamp = "2023-01-01 12:00:00";
        
        Map<String, Object> params = new HashMap<>();
        params.put("pageNum", "1");
        params.put("pageSize", "10");
        params.put("dictType", "test-type");
        
        String signString = ThirdPartySignatureUtil.buildSignString(url, method, appKey, timestamp, params);
        
        assertNotNull(signString);
        assertTrue(signString.startsWith("GET&"));
        System.out.println("Sign string: " + signString);
    }

    @Test
    void testSign() throws Exception {
        String appSecret = "test-secret";
        String stringToSign = "GET&%2Fapi%2Fv1%2Fdataapi%2Fexecute%2Fdict%2Fquery&appKey%3Dtest-app-key%26dictType%3Dtest-type%26pageNum%3D1%26pageSize%3D10%26timestamp%3D2023-01-01%252012%253A00%253A00";
        
        String signature = ThirdPartySignatureUtil.sign(appSecret, stringToSign);
        assertNotNull(signature);
        System.out.println("Generated signature: " + signature);
    }

    @Test
    void testGenerateSignatureComplete() throws Exception {
        String method = "GET";
        String path = "/api/v1/dataapi/execute/dict/query";
        String appKey = "test-app-key";
        String appSecret = "test-secret";
        
        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("pageNum", "1");
        queryParams.put("pageSize", "10");
        queryParams.put("dictType", "test-type");
        
        String signature = ThirdPartySignatureUtil.generateSignature(method, path, queryParams, appKey, appSecret);
        
        assertNotNull(signature);
        assertFalse(signature.isEmpty());
        System.out.println("Complete signature generation test passed: " + signature);
    }

    @Test
    void testSignatureConsistency() throws Exception {
        String method = "GET";
        String path = "/api/v1/dataapi/execute/dict/query";
        String appKey = "test-app-key";
        String appSecret = "test-secret";
        String timestamp = "2023-01-01 12:00:00";
        
        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("pageNum", "1");
        queryParams.put("pageSize", "10");
        queryParams.put("dictType", "test-type");
        
        // 多次生成应该得到相同的结果（因为使用相同的timestamp）
        String signature1 = ThirdPartySignatureUtil.generateSignature(method, path, queryParams, appKey, appSecret, timestamp);
        String signature2 = ThirdPartySignatureUtil.generateSignature(method, path, queryParams, appKey, appSecret, timestamp);
        
        assertEquals(signature1, signature2);
        System.out.println("Signature consistency test passed");
    }
}