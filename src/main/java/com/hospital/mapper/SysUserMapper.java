package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hospital.domain.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;

import java.util.Optional;

/**
 * 数据访问：SysUserMapper（MyBatis-Plus Mapper，复杂 SQL 见同名 XML）。
 */

@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    /** 保存用户（ID 为空插入，否则更新）。 */
    default SysUser save(SysUser entity) {
        if (entity.getId() == null) {
            insert(entity);
        } else {
            updateById(entity);
        }
        return entity;
    }

    /** 按用户名查询。 */
    default Optional<SysUser> findByUsername(String username) {
        return Optional.ofNullable(selectOne(Wrappers.<SysUser>lambdaQuery().eq(SysUser::getUsername, username)));
    }

    /** 按用户名+状态查询（登录场景常用）。 */
    default Optional<SysUser> findByUsernameAndStatus(String username, Integer status) {
        return Optional.ofNullable(selectOne(Wrappers.<SysUser>lambdaQuery()
                .eq(SysUser::getUsername, username)
                .eq(SysUser::getStatus, status)));
    }
}
