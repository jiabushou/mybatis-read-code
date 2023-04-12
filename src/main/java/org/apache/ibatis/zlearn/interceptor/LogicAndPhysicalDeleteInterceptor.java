package org.apache.ibatis.zlearn.interceptor;

import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Invocation;

import java.util.Properties;

/**
 * mybatis拦截器场景:物理删除与逻辑删除
 *
 * 具体功能：
 * 1. 将delete xxx 转变为 update xxx set is_delete = 1 xxx
 * 2. 将select xxx 转变为 select xxx where is_delete = 0
 */
public class LogicAndPhysicalDeleteInterceptor implements Interceptor {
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
