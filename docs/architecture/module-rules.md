# Module Boundary Rules

1. Direct child packages of `com.jiangshan.iotplatform` represent business modules.
2. Public types in a module's root package form its default public API.
3. Subpackages are implementation details. Other modules must not call them directly, even if a Java type is declared `public` for Spring proxying.
4. `common` is a shared module and should contain only stable foundational concepts.
5. Each module declares allowed dependencies in `package-info.java`.
6. Prefer domain events for future cross-module follow-up actions; do not access another module's repositories directly.
7. `ArchitectureTest` must continue to pass.

## Current dependencies

- `system -> common`
- `tenant -> common`
- `audit -> common`
- `identity -> common, tenant, audit`
- `common -> no business modules`

When adding a module, update the design first and then add only the required dependency. Do not open all module dependencies merely to make a test pass.
