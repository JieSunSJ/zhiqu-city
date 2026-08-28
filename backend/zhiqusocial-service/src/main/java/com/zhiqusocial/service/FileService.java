package com.zhiqusocial.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileService {

    /**
     * 上传图片到阿里云 OSS，返回可访问 URL
     * @param folder 目录前缀，如 posts、activities；为空则用配置默认值
     */
    String uploadImage(MultipartFile file, String folder);
}
