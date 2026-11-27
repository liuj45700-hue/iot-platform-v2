package com.jiangshan.iotplatform.identity;

import java.util.UUID;

public interface IdentityOperations {

    TokenPair login(LoginCommand command);

    TokenPair refresh(RefreshCommand command);

    void logout(LogoutCommand command);

    void ensureDemoUser(UUID userId, String email, String rawPassword);
}
