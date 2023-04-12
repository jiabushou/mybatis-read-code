/*
 *    Copyright 2009-2023 the original author or authors.
 *
 *    Licensed under the Apache License, Version 2.0 (the "License");
 *    you may not use this file except in compliance with the License.
 *    You may obtain a copy of the License at
 *
 *       https://www.apache.org/licenses/LICENSE-2.0
 *
 *    Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS,
 *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *    See the License for the specific language governing permissions and
 *    limitations under the License.
 */
package org.apache.ibatis.mapping;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.reflection.property.PropertyTokenizer;
import org.apache.ibatis.session.Configuration;

/**
 * An actual SQL String got from an {@link SqlSource} after having processed any dynamic content. The SQL may have SQL
 * placeholders "?" and a list (ordered) of a parameter mappings with the additional information for each parameter (at
 * least the property name of the input object to read the value from).
 * <p>
 * Can also have additional parameters that are created by the dynamic language (for loops, bind...).
 *
 * @author Clinton Begin
 */
public class BoundSql {

  private final String sql;

  /**
   * 采用#{var}的形式来引用变量时，其中的变量会在解析Mapper.xml文件中的语句时，就被替换成占位符“？”，
   * 同时通过ParameterMapping类记录对应的变量信息。在真正执行对应语句的时候回传递真实的参数。
   * 根据parameterMapping信息给ParameterStatement设置参数。
   *
   * parameterMapping-->ParameterStatement
   *
   * 注:Criteria跟普通对象时parameterMappings似乎不一样,待补充
   */
  private final List<ParameterMapping> parameterMappings;

  /**
   * 当上传不同参数时,该对象的类型不同  (个人理解:下述的结论应该是要看源码中这个属性设置的地方的逻辑总结出来的)
   *
   * 若上传一个参数对象时:为该参数的类型
   * 若上传多个参数对象时:为ParamMap对象,由于我们使用了@Param注解，故可以使用注解的key，也可以使用param1取出变量。
   * 若上传的为Criteria对象时:也是为该对象的类型，但是获取对象的方法又不相同。
   *
   *
   * 有时会发现同个参数，这个类里拷贝了两份,
   * 实现关键代码
   * 1. org.apache.ibatis.reflection.ParamNameResolver#getNamedParams(java.lang.Object[])
   * 2. org.apache.ibatis.binding.MapperMethod#executeForMany(org.apache.ibatis.session.SqlSession, java.lang.Object[])
   * 但这个值其实不影响，因为设置sql中的参数时是以上面的parameterMappings为准进行设置,parameterObject可多但不可少
   *
   * 注意：如果真实传递进来的参数在TypeHandlerRegistry对象中声明的话，则使用真实传递进来的参数作为真实的变量名。(没懂!!!)
   */
  private final Object parameterObject;

  /**
   * 若是使用Criteria对象时的sql，那么在additionalParameters中便有值 没懂(???)
   * 网上的例子:当是Criteria对象时,key:"_frch_criterion_1"
   */
  private final Map<String, Object> additionalParameters;

  /**
   * 相当于一个工具类,Mybatis在 sql参数设置 和 结果集映射 里经常使用到这个对象
   * (没懂???)
   */
  private final MetaObject metaParameters;

  public BoundSql(Configuration configuration, String sql, List<ParameterMapping> parameterMappings,
      Object parameterObject) {
    this.sql = sql;
    this.parameterMappings = parameterMappings;
    this.parameterObject = parameterObject;
    this.additionalParameters = new HashMap<>();
    this.metaParameters = configuration.newMetaObject(additionalParameters);
  }

  public String getSql() {
    return sql;
  }

  public List<ParameterMapping> getParameterMappings() {
    return parameterMappings;
  }

  public Object getParameterObject() {
    return parameterObject;
  }

  public boolean hasAdditionalParameter(String name) {
    String paramName = new PropertyTokenizer(name).getName();
    return additionalParameters.containsKey(paramName);
  }

  public void setAdditionalParameter(String name, Object value) {
    metaParameters.setValue(name, value);
  }

  public Object getAdditionalParameter(String name) {
    return metaParameters.getValue(name);
  }

  public Map<String, Object> getAdditionalParameters() {
    return additionalParameters;
  }
}
