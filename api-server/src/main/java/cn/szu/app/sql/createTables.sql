-- MySQL Script updated for Social Features
-- Model: Moments App Version: 1.1

SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- -----------------------------------------------------
-- Schema moments_app
-- -----------------------------------------------------
CREATE SCHEMA IF NOT EXISTS `moments_app` DEFAULT CHARACTER SET utf8mb4 ;
USE `moments_app` ;

-- -----------------------------------------------------
-- Table `moments_app`.`user`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `moments_app`.`user` (
  `user_id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '用户id',
  `account` VARCHAR(32) NOT NULL COMMENT '账号',
  `nickname` VARCHAR(16) NOT NULL COMMENT '昵称',
  `password_hash` VARCHAR(100) NOT NULL COMMENT '密码哈希值',
  `phone_number` VARCHAR(20) NOT NULL COMMENT '电话号码',
  `avatar` VARCHAR(512) NULL DEFAULT NULL COMMENT '头像',
  `gender` TINYINT UNSIGNED NULL DEFAULT 0 COMMENT '性别（0-未知，1-男，2-女）',
  `birthday` DATE NULL DEFAULT NULL COMMENT '生日',
  `bio` VARCHAR(100) NULL DEFAULT NULL COMMENT '简介',
  `user_state` SMALLINT NOT NULL DEFAULT 1 COMMENT '用户状态 1-启用，0-禁用',
  `registration_date` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  `update_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '是否已删除（软删除标记）',
  PRIMARY KEY (`user_id`),
  UNIQUE INDEX `account_UNIQUE` (`account` ASC),
  UNIQUE INDEX `phone_number_UNIQUE` (`phone_number` ASC))
ENGINE = InnoDB;

-- -----------------------------------------------------
-- Table `moments_app`.`user_stats` (新增：用户社交数据统计)
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `moments_app`.`user_stats` (
  `user_id` BIGINT UNSIGNED NOT NULL COMMENT '关联用户id',
  `blog_count` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '发帖总数',
  `like_received_count` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '累计获赞总数',
  `following_count` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '关注人数',
  `fans_count` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '粉丝总数',
  PRIMARY KEY (`user_id`))
ENGINE = InnoDB;

-- -----------------------------------------------------
-- Table `moments_app`.`follow` (新增：单向关注关系)
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `moments_app`.`follow` (
  `follower_id` BIGINT UNSIGNED NOT NULL COMMENT '关注者ID',
  `following_id` BIGINT UNSIGNED NOT NULL COMMENT '被关注者ID',
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '关注时间',
  PRIMARY KEY (`follower_id`, `following_id`),
  INDEX `idx_following` (`following_id` ASC))
ENGINE = InnoDB;

-- -----------------------------------------------------
-- Table `moments_app`.`blog`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `moments_app`.`blog` (
  `blog_id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '动态id',
  `user_id` BIGINT UNSIGNED NOT NULL COMMENT '发布者id',
  `content` TEXT NOT NULL COMMENT '文本内容',
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `publish_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `status` SMALLINT NOT NULL DEFAULT 1 COMMENT '1-已发布, 2-禁用, 3-软删除',
  `is_edited` TINYINT NULL DEFAULT 0,
  `update_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`blog_id`))
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `moments_app`.`comment`
-- -----------------------------------------------------
DROP TABLE IF EXISTS `moments_app`.`comment` ;

CREATE TABLE IF NOT EXISTS `moments_app`.`comment` (
  `comment_id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '评论id',
  `blog_id` BIGINT UNSIGNED NOT NULL COMMENT '所属动态id',
  `user_id` BIGINT UNSIGNED NOT NULL COMMENT '发布用户id',
  `status` INT NOT NULL DEFAULT 1 COMMENT '评论状态（1-启用，0-禁用）',
  `root_comment_id` BIGINT NULL DEFAULT NULL COMMENT '根评论id，指向顶级评论即第一层评论，默认为NULL，即本身为根评论时',
  `parent_comment_id` BIGINT NULL DEFAULT NULL COMMENT '父评论id，默认为NULL',
  `content` VARCHAR(1000) NOT NULL COMMENT '评论内容',
  `reply_to_user_id` BIGINT NULL DEFAULT NULL COMMENT '被回复的用户id',
  `comment_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
  `update_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '是否已删除（软删除标记），默认为0，即未删除',
  PRIMARY KEY (`comment_id`))
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `moments_app`.`blog_stats`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `moments_app`.`blog_stats` (
  `blog_id` BIGINT UNSIGNED NOT NULL COMMENT '动态id',
  `comment_count` INT NOT NULL DEFAULT 0,
  `like_count` INT NOT NULL DEFAULT 0,
  PRIMARY KEY (`blog_id`))
ENGINE = InnoDB;

-- -----------------------------------------------------
-- Table `moments_app`.`like_record` (新增：点赞明细)
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `moments_app`.`like_record` (
  `blog_id` BIGINT UNSIGNED NOT NULL COMMENT '动态id',
  `user_id` BIGINT UNSIGNED NOT NULL COMMENT '点赞用户id',
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`blog_id`, `user_id`))
ENGINE = InnoDB;

-- -----------------------------------------------------
-- Table `moments_app`.`comment` (增强：回复他人功能)
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `moments_app`.`comment` (
  `comment_id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `blog_id` BIGINT UNSIGNED NOT NULL,
  `user_id` BIGINT UNSIGNED NOT NULL COMMENT '评论发布者',
  `reply_to_user_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '回复目标用户id (新增)',
  `root_comment_id` BIGINT UNSIGNED NULL DEFAULT NULL,
  `parent_comment_id` BIGINT UNSIGNED NULL DEFAULT NULL,
  `content` VARCHAR(1000) NOT NULL,
  `status` TINYINT NOT NULL DEFAULT 1,
  `comment_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`comment_id`))
ENGINE = InnoDB;

-- -----------------------------------------------------
-- Table `moments_app`.`media`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `moments_app`.`media` (
  `media_id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `uploader_id` BIGINT UNSIGNED NOT NULL,
  `file_name` VARCHAR(255) NULL,
  `media_type` INT NOT NULL COMMENT '1-图片, 2-视频',
  `media_path` VARCHAR(512) NOT NULL,
  `preview_path` VARCHAR(512) NULL,
  `file_size` BIGINT NOT NULL,
  `file_format` VARCHAR(10) NOT NULL,
  `width` INT UNSIGNED NOT NULL,
  `height` INT UNSIGNED NOT NULL,
  `duration` INT UNSIGNED NULL,
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`media_id`))
ENGINE = InnoDB;

-- -----------------------------------------------------
-- Table `moments_app`.`blog_media`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `moments_app`.`blog_media` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `blog_id` BIGINT UNSIGNED NOT NULL,
  `media_id` BIGINT UNSIGNED NOT NULL,
  `sort_order` INT NOT NULL,
  PRIMARY KEY (`id`))
ENGINE = InnoDB;

-- -----------------------------------------------------
-- Table `moments_app`.`admin`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `moments_app`.`admin` (
  `admin_id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `account` VARCHAR(32) NOT NULL,
  `password_hash` VARCHAR(100) NOT NULL,
  `role` SMALLINT NOT NULL DEFAULT 0,
  `status` SMALLINT NOT NULL DEFAULT 1,
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`admin_id`),
  UNIQUE INDEX `account_UNIQUE` (`account` ASC))
ENGINE = InnoDB;

SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;
