package org.apache.ibatis.zlearn.interceptor;

import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Invocation;

import java.util.Properties;

/**
 * mybatis拦截器场景:乐观锁
 *
 * 具体功能:
 * 1. 将udpate xxx 修改为 update xxx set version=version+1 xxx
 */
public class OptimisticLockInterceptor implements Interceptor {
  @Override
  public Object intercept(Invocation invocation) throws Throwable {
    return null;
  }

  @Override
  public Object plugin(Object target) {
    return Interceptor.super.plugin(target);
  }

  @Override
  public void setProperties(Properties properties) {
    Interceptor.super.setProperties(properties);
  }
}
