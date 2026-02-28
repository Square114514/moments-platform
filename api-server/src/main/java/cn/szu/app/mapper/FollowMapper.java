package cn.szu.app.mapper;

import cn.szu.app.model.entity.FollowEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface FollowMapper extends BaseMapper<FollowEntity> {
  @Select("SELECT follower_id, following_id, create_time FROM follow WHERE follower_id = #{followerId} AND following_id = #{followingId}")
  FollowEntity selectByFollowerAndFollowing(Long followerId, Long followingId);

  // 自定义删除方法
  @Delete("DELETE FROM follow WHERE follower_id = #{followerId} AND following_id = #{followingId}")
  int deleteByFollowerAndFollowing(@Param("followerId") Long followerId, @Param("followingId") Long followingId);

}
