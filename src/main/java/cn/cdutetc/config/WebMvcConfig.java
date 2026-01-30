package cn.cdutetc.config;

import cn.cdutetc.common.interceptor.JwtInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * WebMvc 配置：CORS、JWT 拦截器及白名单
 */
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final JwtInterceptor jwtInterceptor;

    @Value("${file.upload.path:uploads}")
    private String uploadPath;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")
                .allowedHeaders("*")
                .exposedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 配置静态资源映射，使上传的图片可以通过URL访问
        // 获取项目根目录的绝对路径
        String projectPath = System.getProperty("user.dir");
        String absoluteUploadPath = projectPath + java.io.File.separator + uploadPath + java.io.File.separator;
        
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + absoluteUploadPath);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        // 健康检查
                        "/api/health",
                        // 用户登录
                        "/api/user/login",
                        // 骑手登录和抢单列表
                        "/api/rider/login",
                        "/api/rider/order/grab-list",
                        // 商家相关（公开）
                        "/api/merchant/login",
                        "/api/merchant/list",
                        "/api/merchant/{merchantId}",
                        "/api/merchant/{merchantId}/category",
                        "/api/merchant/auth/**",
                        "/api/merchant/manage/login",
                        // 商品相关（公开）
                        "/api/goods/list",
                        "/api/goods/{goodsId}",
                        // 管理员登录
                        "/api/admin/login",
                        "/api/admin/auth/**",
                        // 公共接口（公告、轮播图）
                        "/api/public/**",
                        // 文件上传（需要登录）
                        // "/api/upload/**",
                        // API文档
                        "/doc.html",
                        "/webjars/**",
                        "/swagger-resources/**",
                        "/v3/api-docs/**",
                        "/v2/api-docs/**"
                );
    }
}
