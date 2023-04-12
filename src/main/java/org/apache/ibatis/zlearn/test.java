package org.apache.ibatis.zlearn;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import net.minidev.json.JSONObject;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;
import org.apache.ibatis.zlearn.dao.Student;
import org.apache.ibatis.zlearn.dao.StudentMapper;
import org.apache.ibatis.zlearn.dto.StudentSearchParam;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 学习mybatis源码原理所编写的测试代码
 */
@Slf4j
public class test {

  public static void main(String[] args) throws IOException {
    //// 创建MetaObject对象
    //MetaObject metaObject = new Configuration().newMetaObject(new Teacher());
    //

    System.out.println("finish");
  }

  @Getter
  @Setter
  @Data
  public static class Teacher{
    private String name;

    private Integer age;
  }



  // 标准Mybatis程序
  private static void standardProgramForMybatis() throws IOException {
    // [A.1]
    String resource = "mybatis-config.xml";
    InputStream inputStream = Resources.getResourceAsStream(resource);

    // [A.2]
    SqlSessionFactory sqlSessionFactory = new SqlSessionFactoryBuilder().build(inputStream);
    SqlSession sqlSession = sqlSessionFactory.openSession();

    // [A.3]
    StudentMapper studentMapper = sqlSession.getMapper(StudentMapper.class);
    List<Student> studentList = studentMapper.getSpecificStudentInfo(14, 1);

    // [A.4]
    System.out.println("getStudentInfoByParamsTest方法执行结果" + studentList);
  }

  // 标准JDBC程序
  private static void standardProgramForJDBC() throws SQLException, ClassNotFoundException {
    // [G.1]
    String url = "jdbc:mysql://localhost:3306/learn_for_mybatis";
    String username = "ums";
    String password = "rongji";
    Connection connection = DriverManager.getConnection(url, username, password);

    // [G.2]
    String sql = "select * from student where id = ?";
    PreparedStatement preparedStatement = connection.prepareStatement(sql);

    // [G.3]
    preparedStatement.setInt(1, 102);

    // [G.4]
    ResultSet resultSet = preparedStatement.executeQuery();

    // [G.5]
    List<Student> studentList = new ArrayList<>();
    try{
      while (resultSet.next()){
        Student student = new Student();
        student.setSpecificClass(resultSet.getString(1));
        student.setAge(resultSet.getInt(2));
        studentList.add(student);
      }
    } finally {
      preparedStatement.close();
    }

    // [G.6]
    System.out.println("数据库返回结果" + studentList);
  }

  private static void getSpecificStudentInfoTest(Integer sex) throws IOException {
    String resource = "mybatis-config.xml";
    InputStream inputStream = Resources.getResourceAsStream(resource);
    /**
     * [步骤1] 1. 创建SqlSessionFactory
     *
     * 解析:SqlSessionFactoryBuilder的build方法可以解析配置文件
     */
    SqlSessionFactory sqlSessionFactory = new SqlSessionFactoryBuilder().build(inputStream);


    /**
     * [步骤2] 2. 创建SqlSession
     *
     * 解释:SqlSession是一个接口,有两个主要的实现类
     */
    SqlSession sqlSession = sqlSessionFactory.openSession();

    /**
     * 3. 执行SQL 有2种方式,但殊途同归
     */
    // 实现方式1: 执行SQL语句 (通过StatementId)
    List<Object> list = sqlSession.selectList("org.apache.ibatis.zlearn.dao.StudentMapper.getSpecificStudentInfo", 51);

    // 实现方式2: 执行SQL语句（通过Mapper接口）
    StudentMapper studentMapper = sqlSession.getMapper(StudentMapper.class);
    List<Student> studentList = studentMapper.getSpecificStudentInfo(14, 1);

    System.out.println("getStudentInfoByParamsTest方法执行结果" + studentList);
  }

  private static void getStudentInfoByParamsTest(Integer sex, Integer age) throws IOException {
    String resource = "mybatis-config.xml";
    InputStream inputStream = Resources.getResourceAsStream(resource);
    /**
     * [步骤1] 1. 创建SqlSessionFactory
     *
     * 解析:SqlSessionFactoryBuilder的build方法可以解析配置文件
     */
    SqlSessionFactory sqlSessionFactory = new SqlSessionFactoryBuilder().build(inputStream);


    /**
     * [步骤2] 2. 创建SqlSession
     *
     * 解释:SqlSession是一个接口,有两个主要的实现类
     */
    SqlSession sqlSession = sqlSessionFactory.openSession();

    /**
     * 3. 执行SQL 有2种方式,但殊途同归
     */
    // 实现方式2: 执行SQL语句（通过Mapper接口）
    StudentMapper studentMapper = sqlSession.getMapper(StudentMapper.class);
    List<Student> studentList = studentMapper.getStudentInfoByParams(StudentSearchParam.builder()
      .sex(sex)
      .age(age)
      .build());

    System.out.println("getStudentInfoByParamsTest方法执行结果" + studentList);
    //log.info("getStudentInfoByParamsTest方法执行结果{}", studentList);
  }
}
