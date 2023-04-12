package org.apache.ibatis.zlearn.interceptor;

import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.ParameterMapping;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Signature;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.util.List;
import java.util.Properties;


/**
 * 减少sql中要传入的参数
 */
@Intercepts(
  @Signature(
    type = StatementHandler.class,
    method = "prepare",
    args = {
      Connection.class,
      Integer.class}
  )
)
@Slf4j
public class Test2Interceptor implements Interceptor {
  @Override
  public Object intercept(Invocation invocation) throws Throwable {
    StatementHandler routingStatementHandler = (StatementHandler) invocation.getTarget();

    BoundSql boundSql = routingStatementHandler.getBoundSql();

    // 预编译前修改整条sql
    String newSql = "select * from student where age = ?";
    log.info("修改前sql:{}", boundSql.getSql());
    Field fieldSql = boundSql.getClass().getDeclaredField("sql");
    fieldSql.setAccessible(true);
    fieldSql.set(boundSql, newSql);
    log.info("修改后sql:{}", boundSql.getSql());

    // 减少入参数量
    List<ParameterMapping> parameterMappingList =  boundSql.getParameterMappings();
    parameterMappingList.remove(1);
    Field fieldParameterMapping = boundSql.getClass().getDeclaredField("parameterMappings");
    fieldParameterMapping.setAccessible(true);
    fieldParameterMapping.set(boundSql,  parameterMappingList);


    // 如果你除了想执行自定义的方法还想执行被拦截方法的原方法的话,
    // 必须显示调用该方法invocation.proceed(),
    // 原因可以看Plugin.invoke方法的源码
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
