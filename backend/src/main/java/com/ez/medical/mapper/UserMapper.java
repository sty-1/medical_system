package com.ez.medical.mapper;

import com.ez.medical.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface UserMapper {
    User findByUsername(String username);
    User findById(Integer id);
    List<User> findAll();
    List<User> findByRole(Integer role);
    int insert(User user);
    int update(User user);
    int updatePassword(@Param("id") Integer id, @Param("password") String password);
    int deleteById(Integer id);
    int countByRole(@Param("role") Integer role);
    int countAll();
    int countByRoleAndDate(@Param("role") Integer role, @Param("startDate") String startDate, @Param("endDate") String endDate);
    int countAllByDate(@Param("startDate") String startDate, @Param("endDate") String endDate);
}
