-- =============================================================
-- 全球自然美景展示站 —— SQLite 建表脚本（离线复现 / 审阅用）
-- 说明：应用实际由 Spring Data JPA（ddl-auto=update）自动建表；
--       本脚本为等价的 DDL 快照，便于在不启动应用时审阅与复现库结构。
-- 字符集：UTF-8；数据库：SQLite 3
-- =============================================================

PRAGMA foreign_keys = ON;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    username    TEXT    NOT NULL UNIQUE,
    password    TEXT    NOT NULL,
    email       TEXT,
    avatar      TEXT,
    role        TEXT    NOT NULL DEFAULT 'USER',
    create_time TEXT    NOT NULL
);

-- 分类表（type: nature 自然类型 / human 人为景观 / region 地区）
CREATE TABLE IF NOT EXISTS categories (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    name        TEXT    NOT NULL,
    type        TEXT    NOT NULL,
    parent_id   INTEGER,
    description TEXT,
    image_url   TEXT
);

-- 标签表
CREATE TABLE IF NOT EXISTS tags (
    id   INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT    NOT NULL UNIQUE
);

-- 图片表
CREATE TABLE IF NOT EXISTS photos (
    id             INTEGER PRIMARY KEY AUTOINCREMENT,
    title          TEXT    NOT NULL,
    description    TEXT,
    original_url   TEXT    NOT NULL,
    thumbnail_url  TEXT,
    category_id    INTEGER,
    region_id      INTEGER,
    uploader_id    INTEGER NOT NULL,
    view_count     INTEGER DEFAULT 0,
    like_count     INTEGER DEFAULT 0,
    is_public      INTEGER DEFAULT 1,
    create_time    TEXT    NOT NULL,
    FOREIGN KEY (category_id) REFERENCES categories(id),
    FOREIGN KEY (region_id)   REFERENCES categories(id),
    FOREIGN KEY (uploader_id) REFERENCES users(id)
);

-- 相册表
CREATE TABLE IF NOT EXISTS albums (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    title       TEXT    NOT NULL,
    description TEXT,
    cover_url   TEXT,
    owner_id    INTEGER NOT NULL,
    is_public   INTEGER DEFAULT 1,
    create_time TEXT    NOT NULL,
    FOREIGN KEY (owner_id) REFERENCES users(id)
);

-- 评论表
CREATE TABLE IF NOT EXISTS comments (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    photo_id    INTEGER NOT NULL,
    user_id     INTEGER NOT NULL,
    content     TEXT    NOT NULL,
    create_time TEXT    NOT NULL,
    FOREIGN KEY (photo_id) REFERENCES photos(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- 收藏表（同一用户同一图片唯一）
CREATE TABLE IF NOT EXISTS favorites (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id     INTEGER NOT NULL,
    photo_id    INTEGER NOT NULL,
    create_time TEXT    NOT NULL,
    UNIQUE (user_id, photo_id),
    FOREIGN KEY (user_id)  REFERENCES users(id),
    FOREIGN KEY (photo_id) REFERENCES photos(id)
);

-- 关注表（follower 关注 following，关系唯一）
CREATE TABLE IF NOT EXISTS follows (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    follower_id INTEGER NOT NULL,
    following_id INTEGER NOT NULL,
    create_time TEXT    NOT NULL,
    UNIQUE (follower_id, following_id),
    FOREIGN KEY (follower_id)  REFERENCES users(id),
    FOREIGN KEY (following_id) REFERENCES users(id)
);

-- 点赞记录表（同一用户同一图片唯一）
CREATE TABLE IF NOT EXISTS likes (
    id      INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    photo_id INTEGER NOT NULL,
    UNIQUE (user_id, photo_id),
    FOREIGN KEY (user_id)  REFERENCES users(id),
    FOREIGN KEY (photo_id) REFERENCES photos(id)
);

-- 图片-标签 多对多关联表
CREATE TABLE IF NOT EXISTS photo_tags (
    photo_id INTEGER NOT NULL,
    tag_id   INTEGER NOT NULL,
    PRIMARY KEY (photo_id, tag_id),
    FOREIGN KEY (photo_id) REFERENCES photos(id),
    FOREIGN KEY (tag_id)   REFERENCES tags(id)
);

-- 相册-图片 多对多关联表
CREATE TABLE IF NOT EXISTS album_photos (
    album_id INTEGER NOT NULL,
    photo_id INTEGER NOT NULL,
    PRIMARY KEY (album_id, photo_id),
    FOREIGN KEY (album_id) REFERENCES albums(id),
    FOREIGN KEY (photo_id) REFERENCES photos(id)
);

-- 常用查询索引
CREATE INDEX IF NOT EXISTS idx_photos_category  ON photos(category_id);
CREATE INDEX IF NOT EXISTS idx_photos_region    ON photos(region_id);
CREATE INDEX IF NOT EXISTS idx_photos_uploader  ON photos(uploader_id);
CREATE INDEX IF NOT EXISTS idx_photos_public    ON photos(is_public);
CREATE INDEX IF NOT EXISTS idx_comments_photo   ON comments(photo_id);
CREATE INDEX IF NOT EXISTS idx_favorites_user   ON favorites(user_id);
CREATE INDEX IF NOT EXISTS idx_follows_follower ON follows(follower_id);
