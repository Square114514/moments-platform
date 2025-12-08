package cn.szu.app.mapper;


import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import cn.szu.app.model.entity.UserEntity;

@Mapper
public interface UserMapper extends BaseMapper<UserEntity> {
    
}
