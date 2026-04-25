package com.ez.medical.mapper;

import com.ez.medical.entity.LoginLog;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface LoginLogMapper {
    int insert(LoginLog loginLog);
    List<LoginLog> findByUserId(Integer userId, Integer limit);
}
