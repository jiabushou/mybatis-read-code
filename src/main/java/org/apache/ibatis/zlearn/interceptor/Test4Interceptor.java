package org.apache.ibatis.zlearn.interceptor;

import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.executor.resultset.ResultSetHandler;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Signature;
import org.apache.ibatis.zlearn.dao.Student;

import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Objects;
import java.util.Properties;

/**
 * 修改数据库返回的结果 不修改sql
 */
@Intercepts(
  @Signature(
    type = ResultSetHandler.class,
    method = "handleResultSets",
    args = {
      Statement.class
    }
  )
)
@Slf4j
public class Test4Interceptor implements Interceptor {
  @Override
  public Object intercept(Invocation invocation) throws Throwable {

    // 先执行原方法,获取最终结果
    Object resultObject = invocation.proceed();

    // 对最终结果进行处理
    if(resultObject instanceof ArrayList){
      @SuppressWarnings("unchecked")
      ArrayList<Object> resultList = (ArrayList<Object>) resultObject;

      Student student = (Student) resultList.get(0);
      // 修改返回的数据
      student.setAge(10000);
      student.setSpecificClass("class10000");
      student.setSex(0);

      return resultList;
    }

    return resultObject;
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
