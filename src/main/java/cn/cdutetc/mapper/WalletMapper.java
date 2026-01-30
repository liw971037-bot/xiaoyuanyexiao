package cn.cdutetc.mapper;

import cn.cdutetc.entity.Wallet;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 钱包Mapper
 * 优化说明：统一使用userId查询
 */
@Mapper
public interface WalletMapper extends BaseMapper<Wallet> {
    
    /**
     * 根据用户ID查询钱包
     */
    @Select("SELECT * FROM wallet WHERE user_id = #{userId} AND deleted = 0")
    Wallet selectByUserId(@Param("userId") Long userId);
}
