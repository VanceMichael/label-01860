package com.mcserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mcserver.entity.Feedback;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface FeedbackMapper extends BaseMapper<Feedback> {
    
    @Select("<script>" +
            "SELECT f.*, u.username, u.avatar, a.username AS replyAdminName " +
            "FROM feedback f " +
            "LEFT JOIN `user` u ON f.user_id = u.id " +
            "LEFT JOIN `user` a ON f.reply_admin_id = a.id " +
            "<where>" +
            "   <if test='status != null'> AND f.status = #{status} </if>" +
            "   <if test='keyword != null and keyword != \"\"'> AND (u.username LIKE CONCAT('%', #{keyword}, '%') OR f.content LIKE CONCAT('%', #{keyword}, '%')) </if>" +
            "</where>" +
            " ORDER BY f.created_at DESC" +
            "</script>")
    IPage<Feedback> selectFeedbackPage(Page<Feedback> page, @Param("status") Integer status, @Param("keyword") String keyword);
    
    @Select("SELECT f.*, u.username, u.avatar, a.username AS replyAdminName " +
            "FROM feedback f " +
            "LEFT JOIN `user` u ON f.user_id = u.id " +
            "LEFT JOIN `user` a ON f.reply_admin_id = a.id " +
            "ORDER BY f.created_at DESC " +
            "LIMIT #{limit}")
    java.util.List<Feedback> selectPublicFeedbacks(@Param("limit") int limit);
    
    @Select("SELECT f.*, u.username, u.avatar " +
            "FROM feedback f " +
            "LEFT JOIN `user` u ON f.user_id = u.id " +
            "WHERE f.user_id = #{userId} " +
            "ORDER BY f.created_at DESC")
    IPage<Feedback> selectUserFeedbacks(Page<Feedback> page, @Param("userId") Long userId);
}
