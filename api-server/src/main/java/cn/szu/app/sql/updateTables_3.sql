USE `moments_app`;

SET @OLD_SQL_MODE=@@SQL_MODE;
SET SQL_MODE='STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- 1. 创建关注关系表 (follow)
-- 对应接口：/api/follow/operate, /api/follow/following, /api/follow/fans
CREATE TABLE `follow` (
  `follower_id` BIGINT NOT NULL COMMENT '关注者ID (粉丝)',
  `following_id` BIGINT NOT NULL COMMENT '被关注者ID (偶像)',
  `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '关注时间',
  -- 设置复合主键：从物理存储层面保证唯一性，并加速查询
  PRIMARY KEY (`follower_id`, `following_id`),
  -- 索引：优化“查询我的粉丝列表”接口的性能
  INDEX `idx_following_id` (`following_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户关注关系表';

-- 2. 创建用户统计表 (user_stats)
-- 对应接口：/api/user/statistics, /api/user-search
CREATE TABLE `user_stats` (
  `user_id` BIGINT NOT NULL COMMENT '关联的用户ID',
  `blog_count` INT DEFAULT 0 COMMENT '发帖总数',
  `like_count` INT DEFAULT 0 COMMENT '获赞总数',
  `follow_count` INT DEFAULT 0 COMMENT '关注人数',
  `fans_count` INT DEFAULT 0 COMMENT '粉丝总数',
  -- 主键设为用户ID，保证一对一关系
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户关键数据统计表';