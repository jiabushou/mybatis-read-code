package org.apache.ibatis.zlearn.interceptor;

import org.apache.ibatis.cache.CacheKey;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.executor.resultset.ResultSetHandler;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlSource;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Signature;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.sql.Statement;
import java.util.Properties;

/**
 * mybatis拦截器原理测试:在预编译前进行拦截,修改sql语句
 * 具体功能:
 */
@Intercepts({
  @Signature(type = ResultSetHandler.class, method = "handleResultSets", args = {Statement.class}),
  @Signature(type = Executor.class, method = "update", args = {MappedStatement.class, Object.class})
})
public class Test1Interceptor implements Interceptor {
  @Override
  public Object intercept(Invocation invocation) throws Throwable {
    // 被拦截的类
    Object target = invocation.getTarget();
    // 被拦截的方法
    Method method = invocation.getMethod();
    // 被拦截的方法中的参数
    Object[] args = invocation.getArgs();

    // 调用被拦截方法本身
    return invocation.proceed();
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
