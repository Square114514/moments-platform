package cn.szu.app.common.utils;

import cn.szu.app.config.UploadProperties;

public class UrlGenerator {

    /**
     * 生成可访问的资源URL
     * 
     * @param path 资源路径
     * @param uploadProperties 上传配置
     * @return 可访问的资源URL
     */
    public static String makeResourseUrl(String path, UploadProperties uploadProperties) {
        String baseURL = uploadProperties.getBaseUrl();
        String publicPrefix = uploadProperties.getPublicPrefix();
        return baseURL + publicPrefix + "/" + path;
    }
}
