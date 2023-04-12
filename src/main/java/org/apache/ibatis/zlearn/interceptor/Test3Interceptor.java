package org.apache.ibatis.zlearn.interceptor;

import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.binding.MapperMethod;
import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.ParameterMapping;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Signature;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.type.JdbcType;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.util.List;
import java.util.Properties;

/**
 * 1. 增加sql中要传入的参数,修改sql语句,添加多一个占位符'?' 此种方式需要了解metaobject的取值原理
 * 2. 直接修改sql语句,将值设置进sql里,不留占位符'?' 此种方式简单直观
 *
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
public class Test3Interceptor implements Interceptor {
  @Override
  public Object intercept(Invocation invocation) throws Throwable {
    StatementHandler routingStatementHandler = (StatementHandler) invocation.getTarget();

    BoundSql boundSql = routingStatementHandler.getBoundSql();

    // 预编译前修改整条sql
    String newSql = "select * from student where age = ? and sex = ? and specific_class = ?";
    log.info("修改前sql:{}", boundSql.getSql());
    Field fieldSql = boundSql.getClass().getDeclaredField("sql");
    fieldSql.setAccessible(true);
    fieldSql.set(boundSql, newSql);
    log.info("修改后sql:{}", boundSql.getSql());


    // 添加入参数量
    List<ParameterMapping> parameterMappingList =  boundSql.getParameterMappings();
    ParameterMapping parameterMappingOriginal = parameterMappingList.get(0);

    Field fieldConfiguration = parameterMappingOriginal.getClass().getDeclaredField("configuration");
    fieldConfiguration.setAccessible(true);
    ParameterMapping parameterMapping1 = new ParameterMapping.Builder(
      (Configuration) fieldConfiguration.get(parameterMappingOriginal),
      "specific_class",
      java.lang.Object.class)
      .jdbcType(JdbcType.VARCHAR)
      .build();
    parameterMappingList.add(parameterMapping1);

    Field fieldParameterMapping = boundSql.getClass().getDeclaredField("parameterMappings");
    fieldParameterMapping.setAccessible(true);
    fieldParameterMapping.set(boundSql,  parameterMappingList);

    // 添加入参的值
    MapperMethod.ParamMap paramMap = (MapperMethod.ParamMap) boundSql.getParameterObject();
    paramMap.put("specific_class", "class3");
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
