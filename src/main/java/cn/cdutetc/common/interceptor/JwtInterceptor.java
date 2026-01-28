package cn.cdutetc.common.interceptor;

import cn.cdutetc.common.constants.ResultCode;
import cn.cdutetc.common.context.BaseContext;
import cn.cdutetc.common.exception.BusinessException;
import cn.cdutetc.common.util.JwtUtil;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * JWT 鉴权拦截器：校验 Authorization: Bearer {token}，将 userId、role 放入请求属性和上下文
 */
@Component
@RequiredArgsConstructor
public class JwtInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    public static final String ATTR_USER_ID = "userId";
    public static final String ATTR_ROLE = "role";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 放行 OPTIONS 预检请求
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        
        String auth = request.getHeader("Authorization");
        if (StringUtils.isBlank(auth) || !auth.startsWith("Bearer ")) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "未授权，请登录");
        }
        String token = auth.substring(7).trim();
        Claims claims = jwtUtil.parseToken(token);
        if (claims == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "Token无效或已过期");
        }
        Long userId = jwtUtil.getUserId(claims);
        Integer role = jwtUtil.getRole(claims);
        request.setAttribute(ATTR_USER_ID, userId);
        request.setAttribute(ATTR_ROLE, role);
        
        // 设置到上下文，供Service层使用
        BaseContext.setCurrentId(userId);
        
        return true;
    }
    
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 请求完成后清理上下文
        BaseContext.removeCurrentId();
    }
}
