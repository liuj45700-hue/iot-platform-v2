/**
 * 共享内核模块。
 *
 * <p>这里只有真正跨模块、含义稳定的基础能力。不能把不知放哪里的代码都丢进 common，
 * 否则它最终会重新变成“万能工具包”。</p>
 */
@org.springframework.modulith.ApplicationModule(displayName = "Shared Kernel")
package com.jiangshan.iotplatform.common;
