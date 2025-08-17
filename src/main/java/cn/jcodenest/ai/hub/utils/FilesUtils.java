package cn.jcodenest.ai.hub.utils;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.RandomUtil;
import cn.jcodenest.ai.hub.exception.BaseException;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * 文件工具类
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/16
 * <p>
 * Copyright (c) 2025 spring-ai-alibaba-playground
 * All rights reserved.
 */
@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class FilesUtils {

    /**
     * 保存临时文件
     *
     * @param file 上传的文件
     * @param path 保存路径
     * @return 临时文件路径
     * @throws IOException IO异常
     */
    public static String saveTempFile(MultipartFile file, String path) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new BaseException("文件不能为空");
        }

        String randomFileName = RandomUtil.randomNumbers(8) + FileUtil.getSuffix(file.getOriginalFilename());
        String tempFilePath = System.getProperty("user.dir") + path + randomFileName;
        FileUtil.writeBytes(file.getBytes(), tempFilePath);
        return tempFilePath;
    }
}
