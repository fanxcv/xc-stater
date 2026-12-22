package fun.fan.xc.plugin.proxy.hook;

import fun.fan.xc.plugin.proxy.client.ProxyClient;
import fun.fan.xc.plugin.proxy.config.ProxyRoute;
import org.springframework.core.Ordered;

import javax.servlet.http.HttpServletRequest;

/**
 * 代理请求切点，类似 AOP 的 before / after 通知。
 *
 * <p>实现类注册为 Spring Bean 即自动生效，按 {@link Ordered} 升序执行 before、
 * 逆序执行 after（同 @Order / Ordered 语义）。</p>
 *
 * <p>典型用途：缓存、鉴权、请求/响应日志、响应改写等。</p>
 *
 * @author fan
 */
public interface ProxyHook extends Ordered {

    /**
     * 请求转发前切点。
     *
     * @param request 原始 Servlet 请求
     * @param route   命中的代理路由配置
     * @return 返回非 null 响应则短路：不再请求目标、不再执行后续钩子与 after
     */
    default ProxyClient.ProxyResponse before(HttpServletRequest request, ProxyRoute route) {
        return null;
    }

    /**
     * 请求转发后切点，可修改或替换代理响应。
     *
     * @param request  原始 Servlet 请求
     * @param route    命中的代理路由配置
     * @param response 代理（或短路）返回的响应
     * @return 替换后的响应；返回 null 视为不修改
     */
    default ProxyClient.ProxyResponse after(HttpServletRequest request, ProxyRoute route, ProxyClient.ProxyResponse response) {
        return response;
    }

    @Override
    default int getOrder() {
        return 0;
    }
}
