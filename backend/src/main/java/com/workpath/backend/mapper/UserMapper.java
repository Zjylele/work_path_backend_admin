package com.workpath.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.workpath.backend.entity.User;
import com.workpath.backend.vo.AdminUserVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface UserMapper extends BaseMapper<User> {

    @org.apache.ibatis.annotations.Update("""
            UPDATE `user` SET admin_request = 'PENDING', update_time = NOW()
            WHERE id = #{id} AND role = 'USER' AND status = 1 AND admin_request IN ('NONE','REJECTED')
            """)
    int requestAdmin(@Param("id") Long id);

    @org.apache.ibatis.annotations.Update("""
            UPDATE `user` SET admin_request = #{decision}, role = #{role}, update_time = NOW()
            WHERE id = #{id} AND role = 'USER' AND status = 1 AND super_admin = 0 AND admin_request = 'PENDING'
            """)
    int reviewAdmin(@Param("id") Long id, @Param("decision") String decision, @Param("role") String role);

    @Select("""
            <script>
            SELECT u.id, u.username, u.nickname, u.role, u.admin_request, u.super_admin, u.status, u.create_time,
                   (SELECT COUNT(*) FROM track t WHERE t.user_id = u.id) AS track_count
            FROM `user` u
            <where>
                <if test="keyword != null and keyword != ''">
                    AND (u.username LIKE CONCAT('%', #{keyword}, '%') OR u.nickname LIKE CONCAT('%', #{keyword}, '%'))
                </if>
            </where>
            ORDER BY (u.admin_request = 'PENDING') DESC, u.create_time DESC, u.id DESC
            </script>
            """)
    IPage<AdminUserVO> selectAdminUsers(Page<AdminUserVO> page, @Param("keyword") String keyword);

}
