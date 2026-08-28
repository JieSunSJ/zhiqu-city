package com.zhiqusocial.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "jwt")
public class JwtConfig {

    /** JWT密钥 */
    private String secret;

    /** 过期时间(毫秒)，默认24小时 */
    private Long expiration = 86400000L;
}
