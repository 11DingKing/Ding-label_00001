package com.menu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.menu.entity.Message;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface MessageMapper extends BaseMapper<Message> {
    
    List<Message> selectByPage(@Param("offset") int offset, @Param("limit") int limit);
    
    int countUnread();
    
    @Update("UPDATE message SET is_read = 1 WHERE id = #{id}")
    int markAsRead(@Param("id") Long id);
    
    @Update("UPDATE message SET is_read = 1")
    int markAllAsRead();
}
