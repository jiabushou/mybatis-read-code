package org.apache.ibatis.zlearn.dao;


import org.apache.ibatis.plugin.Interceptor;

public class Student {
  private Integer id;

  private Integer age;

  private Integer sex;

  private String specificClass;

  public Integer getId() {
    return id;
  }

  public void setId(Integer id) {
    this.id = id;
  }

  public Integer getAge() {
    return age;
  }

  public void setAge(Integer age) {
    this.age = age;
  }

  public String getSpecificClass() {
    return specificClass;
  }

  public void setSpecificClass(String specificClass) {
    this.specificClass = specificClass == null ? null : specificClass.trim();
  }


  public Integer getSex() {
    return sex;
  }

  public void setSex(Integer sex) {
    this.sex = sex;
  }

  @Override
  public String toString() {
    return "Student{" +
      "id=" + id +
      ", age=" + age +
      ", sex=" + sex +
      ", specificClass='" + specificClass + '\'' +
      '}';
  }
}
