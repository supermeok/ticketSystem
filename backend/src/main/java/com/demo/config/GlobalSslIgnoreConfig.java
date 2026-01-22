package com.demo.config;

import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;

import javax.net.ssl.*;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;

@Configuration
public class GlobalSslIgnoreConfig {

    @PostConstruct
    public void ignoreSslVerification() {
        try {
            // 1. TrustManager：信任所有证书
            TrustManager[] trustAllCerts = new TrustManager[]{
                    new X509TrustManager() {
                        @Override
                        public void checkClientTrusted(X509Certificate[] chain, String authType) {
                        }

                        @Override
                        public void checkServerTrusted(X509Certificate[] chain, String authType) {
                        }

                        @Override
                        public X509Certificate[] getAcceptedIssuers() {
                            return new X509Certificate[0];
                        }
                    }
            };

            // 2. 创建 SSLContext
            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(null, trustAllCerts, new SecureRandom());

            // 3. 设置 JVM 默认 SSLContext
            SSLContext.setDefault(sslContext);

            // 4. 设置全局 HostnameVerifier（忽略域名校验）
            HttpsURLConnection.setDefaultHostnameVerifier(
                    (hostname, session) -> true
            );

            System.out.println("⚠️ 已启用【全局 SSL 忽略模式】（仅限开发环境）");

        } catch (Exception e) {
            throw new RuntimeException("Failed to disable SSL verification", e);
        }
    }
}
