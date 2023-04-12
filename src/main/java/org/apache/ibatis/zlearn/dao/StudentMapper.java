package org.apache.ibatis.zlearn.dao;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.zlearn.dto.StudentSearchParam;

import java.util.List;

public interface StudentMapper {

  List<Student> getSpecificStudentInfo(Integer age, Integer sex);

  List<Student> getStudentInfoByParams(StudentSearchParam studentSearchParam);
}
