package cn.cdutetc.mapper;

import cn.cdutetc.entity.User;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface UserMapper extends BaseMapper<User> {
    
    /**
     * 恢复已删除的用户（忽略逻辑删除）
     */
    @Update("UPDATE user SET deleted = 0, nickname = #{nickname}, avatar = #{avatar}, update_time = NOW() WHERE openid = #{openid}")
    int restoreUserByOpenid(@Param("openid") String openid, 
                           @Param("nickname") String nickname, 
                           @Param("avatar") String avatar);
}
