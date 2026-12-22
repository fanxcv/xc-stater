package `fun`.fan.xc.plugin.proxy.hook

import `fun`.fan.xc.plugin.proxy.client.ProxyClient
import `fun`.fan.xc.plugin.proxy.config.ProxyRoute
import org.slf4j.LoggerFactory
import javax.servlet.http.HttpServletRequest

/**
 * 代理请求切点链
 *
 * 按 {@link ProxyHook#getOrder()} 升序执行 before，命中短路即返回；
 * after 按逆序执行，返回的响应替换当前响应。
 * 单个钩子抛异常时仅记录日志并跳过，不影响代理主流程。
 */
class ProxyHookChain(hooks: List<ProxyHook>) {

    private val hooks: List<ProxyHook> = hooks.sortedBy { it.order }
    private val log = LoggerFactory.getLogger(ProxyHookChain::class.java)

    fun before(request: HttpServletRequest, route: ProxyRoute): ProxyClient.ProxyResponse? {
        for (hook in hooks) {
            try {
                val response = hook.before(request, route)
                if (response != null) {
                    log.debug(
                        "Proxy hook short-circuited request: hook={}, uri={}",
                        hook.javaClass.simpleName, request.requestURI
                    )
                    return response
                }
            } catch (e: Exception) {
                log.warn(
                    "Proxy hook before failed, skipped: hook={}, uri={}",
                    hook.javaClass.simpleName, request.requestURI, e
                )
            }
        }
        return null
    }

    fun after(
        request: HttpServletRequest,
        route: ProxyRoute,
        response: ProxyClient.ProxyResponse
    ): ProxyClient.ProxyResponse {
        var current = response
        for (hook in hooks.asReversed()) {
            try {
                current = hook.after(request, route, current) ?: current
            } catch (e: Exception) {
                log.warn(
                    "Proxy hook after failed, skipped: hook={}, uri={}",
                    hook.javaClass.simpleName, request.requestURI, e
                )
            }
        }
        return current
    }
}
