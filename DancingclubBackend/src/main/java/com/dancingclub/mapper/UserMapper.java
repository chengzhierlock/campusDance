package com.dancingclub.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dancingclub.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 用户Mapper接口
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 根据用户名查询用户
     *
     * @param username 用户名
     * @return 用户信息
     */
    @Select("SELECT * FROM users WHERE username = #{username} AND deleted = 0")
    User selectByUsername(@Param("username") String username);

    /**
     * 根据openid查询用户
     *
     * @param openid 微信openid
     * @return 用户信息
     */
    @Select("SELECT * FROM users WHERE openid = #{openid} AND deleted = 0")
    User selectByOpenid(@Param("openid") String openid);
}
