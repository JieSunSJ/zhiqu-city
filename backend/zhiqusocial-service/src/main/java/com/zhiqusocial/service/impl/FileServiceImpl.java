package com.zhiqusocial.service.impl;

import cn.hutool.core.util.IdUtil;
import com.aliyun.oss.OSS;
import com.zhiqusocial.config.OssProperties;
import com.zhiqusocial.service.FileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private static final Set<String> ALLOWED_TYPES = Set.of(
            "image/jpeg", "image/jpg", "image/png", "image/gif", "image/webp"
    );

    private final ObjectProvider<OSS> ossClientProvider;
    private final OssProperties ossProperties;

    @Override
    public String uploadImage(MultipartFile file, String folder) {
        OSS ossClient = ossClientProvider.getIfAvailable();
        if (ossClient == null) {
            throw new RuntimeException("未配置阿里云 OSS，无法上传图片");
        }

        if (file == null || file.isEmpty()) {
            throw new RuntimeException("请选择要上传的图片");
        }

        String contentType = file.getContentType();
        if (!StringUtils.hasText(contentType) || !ALLOWED_TYPES.contains(contentType.toLowerCase())) {
            throw new RuntimeException("仅支持 jpg/png/gif/webp 图片");
        }

        String originalFilename = file.getOriginalFilename();
        String ext;
        if (StringUtils.hasText(originalFilename) && originalFilename.contains(".")) {
            ext = originalFilename.substring(originalFilename.lastIndexOf('.'));
        } else if ("image/png".equalsIgnoreCase(contentType)) {
            ext = ".png";
        } else if ("image/gif".equalsIgnoreCase(contentType)) {
            ext = ".gif";
        } else if ("image/webp".equalsIgnoreCase(contentType)) {
            ext = ".webp";
        } else {
            ext = ".jpg";
        }

        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String dirPrefix = resolveDirPrefix(folder);
        String objectKey = dirPrefix + datePath + "/" + IdUtil.simpleUUID() + ext;

        try (InputStream inputStream = file.getInputStream()) {
            ossClient.putObject(ossProperties.getBucketName(), objectKey, inputStream);
        } catch (Exception e) {
            log.error("OSS 上传失败: {}", e.getMessage(), e);
            throw new RuntimeException("图片上传失败，请稍后重试");
        }

        String urlPrefix = ossProperties.getUrlPrefix();
        if (urlPrefix.endsWith("/")) {
            urlPrefix = urlPrefix.substring(0, urlPrefix.length() - 1);
        }
        return urlPrefix + "/" + objectKey;
    }

    private String resolveDirPrefix(String folder) {
        if (StringUtils.hasText(folder)) {
            String cleaned = folder.trim().replaceAll("^/+|/+$", "");
            if (cleaned.matches("^[a-zA-Z0-9_-]+$")) {
                return cleaned + "/";
            }
        }
        String dirPrefix = ossProperties.getDirPrefix() == null ? "posts/" : ossProperties.getDirPrefix();
        if (StringUtils.hasText(dirPrefix) && !dirPrefix.endsWith("/")) {
            dirPrefix = dirPrefix + "/";
        }
        return dirPrefix;
    }
}
