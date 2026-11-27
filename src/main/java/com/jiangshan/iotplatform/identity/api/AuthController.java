package com.jiangshan.iotplatform.identity.api;

import com.jiangshan.iotplatform.common.tracing.TraceIdFilter;
import com.jiangshan.iotplatform.identity.IdentityOperations;
import com.jiangshan.iotplatform.identity.LoginCommand;
import com.jiangshan.iotplatform.identity.LogoutCommand;
import com.jiangshan.iotplatform.identity.RefreshCommand;
import com.jiangshan.iotplatform.identity.TokenPair;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.MDC;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v2/auth")
class AuthController {

    private final IdentityOperations identityOperations;

    AuthController(IdentityOperations identityOperations) {
        this.identityOperations = identityOperations;
    }

    @PostMapping("/login")
    ResponseEntity<TokenPair> login(@Valid @RequestBody LoginRequest body, HttpServletRequest request) {
        TokenPair pair = identityOperations.login(new LoginCommand(
                body.tenantSlug(), body.email(), body.password(),
                clientIp(request), request.getHeader("User-Agent"), traceId()
        ));
        return tokenResponse(pair);
    }

    @PostMapping("/refresh")
    ResponseEntity<TokenPair> refresh(@Valid @RequestBody RefreshRequest body, HttpServletRequest request) {
        TokenPair pair = identityOperations.refresh(new RefreshCommand(
                body.refreshToken(), clientIp(request), request.getHeader("User-Agent"), traceId()
        ));
        return tokenResponse(pair);
    }

    @PostMapping("/logout")
    ResponseEntity<Void> logout(@Valid @RequestBody LogoutRequest body, HttpServletRequest request) {
        identityOperations.logout(new LogoutCommand(body.refreshToken(), clientIp(request), traceId()));
        return ResponseEntity.status(HttpStatus.NO_CONTENT)
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .header(HttpHeaders.PRAGMA, "no-cache")
                .build();
    }

    private ResponseEntity<TokenPair> tokenResponse(TokenPair pair) {
        // 令牌响应不能被浏览器、代理或网关缓存。
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .header(HttpHeaders.PRAGMA, "no-cache")
                .body(pair);
    }

    private String clientIp(HttpServletRequest request) {
        // 当前工程没有配置可信反向代理，因此不信任可伪造的 X-Forwarded-For。
        return request.getRemoteAddr();
    }

    private String traceId() {
        String value = MDC.get(TraceIdFilter.MDC_KEY);
        return value == null ? "none" : value;
    }
}
