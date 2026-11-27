package com.jiangshan.iotplatform.identity.internal;

import com.jiangshan.iotplatform.identity.IdentityOperations;
import com.jiangshan.iotplatform.identity.IdentitySecurityProperties;
import com.jiangshan.iotplatform.tenant.TenantOperations;
import com.jiangshan.iotplatform.tenant.TenantRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * 仅 local/test 启用的确定性演示数据，便于 Postman 学习。
 *
 * <p>生产 profile 强制关闭；真实项目会使用管理员邀请/注册流程。</p>
 */
@Component
class DemoIdentityDataInitializer implements ApplicationRunner {

    static final UUID ALPHA_TENANT_ID = UUID.fromString("10000000-0000-0000-0000-000000000001");
    static final UUID BETA_TENANT_ID = UUID.fromString("20000000-0000-0000-0000-000000000002");
    static final UUID ADMIN_USER_ID = UUID.fromString("30000000-0000-0000-0000-000000000003");
    static final UUID VIEWER_USER_ID = UUID.fromString("40000000-0000-0000-0000-000000000004");

    private static final Logger log = LoggerFactory.getLogger(DemoIdentityDataInitializer.class);

    private final IdentitySecurityProperties properties;
    private final IdentityOperations identityOperations;
    private final TenantOperations tenantOperations;

    DemoIdentityDataInitializer(
            IdentitySecurityProperties properties,
            IdentityOperations identityOperations,
            TenantOperations tenantOperations
    ) {
        this.properties = properties;
        this.identityOperations = identityOperations;
        this.tenantOperations = tenantOperations;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!properties.demoDataEnabled()) {
            return;
        }

        tenantOperations.ensureTenant(ALPHA_TENANT_ID, "alpha-lab", "Alpha IoT Lab");
        tenantOperations.ensureTenant(BETA_TENANT_ID, "beta-lab", "Beta IoT Lab");

        identityOperations.ensureDemoUser(ADMIN_USER_ID, "admin@alpha.test", "Admin-Pass-2026!");
        identityOperations.ensureDemoUser(VIEWER_USER_ID, "viewer@alpha.test", "Viewer-Pass-2026!");

        tenantOperations.ensureMembership(
                UUID.fromString("50000000-0000-0000-0000-000000000005"),
                ALPHA_TENANT_ID,
                ADMIN_USER_ID,
                TenantRole.TENANT_ADMIN
        );
        tenantOperations.ensureMembership(
                UUID.fromString("60000000-0000-0000-0000-000000000006"),
                ALPHA_TENANT_ID,
                VIEWER_USER_ID,
                TenantRole.VIEWER
        );

        // 只提示账号，不把密码写入日志；密码仅记录在学习手册和 Postman 本地示例中。
        log.info("Demo identity data ready: tenants=[alpha-lab,beta-lab], users=[admin@alpha.test,viewer@alpha.test]");
    }
}
