package com.menu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.menu.entity.Message;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import java.util.List;

@Mapper
public interface MessageMapper extends BaseMapper<Message> {
    
    @Select("SELECT m.*, u.nickname, u.avatar FROM message m " +
            "LEFT JOIN \"user\" u ON m.user_id = u.id " +
            "WHERE m.status = 1 " +
            "ORDER BY m.created_at DESC " +
            "LIMIT #{offset}, #{limit}")
    List<Message> selectMessageList(@Param("offset") int offset, @Param("limit") int limit);
    
    @Select("SELECT COUNT(*) FROM message WHERE status = 1")
    int selectTotalCount();
    
    @Select("SELECT COUNT(*) FROM message WHERE status = 1 AND is_read = 0 AND user_id != #{userId}")
    int selectUnreadCount(@Param("userId") Long userId);
    
    @Update("UPDATE message SET is_read = 1 WHERE status = 1 AND is_read = 0 AND user_id != #{userId}")
    int markAllAsRead(@Param("userId") Long userId);
}
