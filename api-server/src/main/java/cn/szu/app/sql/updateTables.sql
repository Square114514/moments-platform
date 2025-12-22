USE `moments_app`;

SET @OLD_SQL_MODE=@@SQL_MODE;
SET SQL_MODE='STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- =====================================================
-- 1. user 表
-- =====================================================

ALTER TABLE `user`
MODIFY `user_id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
MODIFY `avatar` VARCHAR(512) NULL DEFAULT NULL;

-- gender
SET @col := (
  SELECT COUNT(*)
  FROM information_schema.columns
  WHERE table_schema = DATABASE()
    AND table_name = 'user'
    AND column_name = 'gender'
);
SET @sql := IF(@col = 0,
  'ALTER TABLE user ADD COLUMN gender TINYINT UNSIGNED NULL DEFAULT 0 COMMENT ''性别（0-未知，1-男，2-女）'' AFTER avatar',
  'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- birthday
SET @col := (
  SELECT COUNT(*)
  FROM information_schema.columns
  WHERE table_schema = DATABASE()
    AND table_name = 'user'
    AND column_name = 'birthday'
);
SET @sql := IF(@col = 0,
  'ALTER TABLE user ADD COLUMN birthday DATE NULL DEFAULT NULL COMMENT ''生日'' AFTER gender',
  'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- bio
SET @col := (
  SELECT COUNT(*)
  FROM information_schema.columns
  WHERE table_schema = DATABASE()
    AND table_name = 'user'
    AND column_name = 'bio'
);
SET @sql := IF(@col = 0,
  'ALTER TABLE user ADD COLUMN bio VARCHAR(100) NULL DEFAULT NULL COMMENT ''简洁'' AFTER birthday',
  'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- =====================================================
-- 2. blog 表
-- =====================================================

ALTER TABLE `blog`
MODIFY `blog_id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
MODIFY `user_id` BIGINT UNSIGNED NOT NULL;

SET @col := (
  SELECT COUNT(*)
  FROM information_schema.columns
  WHERE table_schema = DATABASE()
    AND table_name = 'blog'
    AND column_name = 'is_edited'
);
SET @sql := IF(@col = 0,
  'ALTER TABLE blog ADD COLUMN is_edited TINYINT NULL DEFAULT 0 COMMENT ''发布后是否被编辑'' AFTER status',
  'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- =====================================================
-- 3. comment 表
-- =====================================================

ALTER TABLE `comment`
MODIFY `comment_id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
MODIFY `blog_id` BIGINT UNSIGNED NOT NULL,
MODIFY `user_id` BIGINT UNSIGNED NOT NULL;

-- =====================================================
-- 4. blog_stats 表
-- =====================================================

ALTER TABLE `blog_stats`
MODIFY `blog_id` BIGINT UNSIGNED NOT NULL;

-- =====================================================
-- 5. media 表
-- =====================================================

ALTER TABLE `media`
MODIFY `media_id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
MODIFY `uploader_id` BIGINT UNSIGNED NOT NULL,
MODIFY `file_size` BIGINT NOT NULL,
MODIFY `width` INT UNSIGNED NOT NULL,
MODIFY `height` INT UNSIGNED NOT NULL,
MODIFY `duration` INT UNSIGNED NULL DEFAULT NULL,
MODIFY `file_format` VARCHAR(10) NOT NULL;

-- 字段重命名（只执行一次）
SET @col := (
  SELECT COUNT(*)
  FROM information_schema.columns
  WHERE table_schema = DATABASE()
    AND table_name = 'media'
    AND column_name = 'media_path'
);
SET @sql := IF(@col = 0,
  'ALTER TABLE media CHANGE media_url media_path VARCHAR(512) NOT NULL COMMENT ''媒体资源路径''',
  'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col := (
  SELECT COUNT(*)
  FROM information_schema.columns
  WHERE table_schema = DATABASE()
    AND table_name = 'media'
    AND column_name = 'preview_path'
);
SET @sql := IF(@col = 0,
  'ALTER TABLE media CHANGE thumbnail_url preview_path VARCHAR(512) NULL DEFAULT NULL COMMENT ''预览图路径''',
  'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- file_name
SET @col := (
  SELECT COUNT(*)
  FROM information_schema.columns
  WHERE table_schema = DATABASE()
    AND table_name = 'media'
    AND column_name = 'file_name'
);
SET @sql := IF(@col = 0,
  'ALTER TABLE media ADD COLUMN file_name VARCHAR(512) NULL COMMENT ''文件名称'' AFTER uploader_id',
  'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- =====================================================
-- 6. admin
-- =====================================================

ALTER TABLE `admin`
MODIFY `admin_id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT;

-- =====================================================
-- 7. blog_media
-- =====================================================

ALTER TABLE `blog_media`
MODIFY `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
MODIFY `blog_id` BIGINT UNSIGNED NOT NULL,
MODIFY `media_id` BIGINT UNSIGNED NOT NULL;

SET SQL_MODE=@OLD_SQL_MODE;
