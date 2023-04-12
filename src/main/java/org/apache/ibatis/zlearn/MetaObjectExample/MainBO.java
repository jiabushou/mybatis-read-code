package org.apache.ibatis.zlearn.MetaObjectExample;

import java.util.HashMap;
import java.util.List;

public class MainBO {

  // 属性为基本类型/String
  private String mainBOPro1;

  // 属性为对象
  private AppendBO appendBO;

  // 属性为List
  private List<AppendListBO> appendListBOList;

  // 属性为Map
  private HashMap<String, String> appendMapBO;
}
