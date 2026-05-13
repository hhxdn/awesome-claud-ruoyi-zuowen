-- 作文批改系统数据库表

-- 作文记录表
CREATE TABLE mini_composition (
  composition_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '作文ID',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  grade_type VARCHAR(20) NOT NULL COMMENT '学段(小学低年级/小学高年级/初中/高中)',
  mode VARCHAR(20) NOT NULL COMMENT '业务模式(批改打分润色/原创写作)',
  title VARCHAR(200) COMMENT '作文题目',
  original_content TEXT COMMENT '原文内容(OCR识别)',
  requirements TEXT COMMENT '写作要求',
  word_count INT COMMENT '字数要求',
  status CHAR(1) DEFAULT '0' COMMENT '状态(0待处理 1处理中 2已完成 3失败)',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  remark VARCHAR(500) COMMENT '备注',
  INDEX idx_user_id (user_id),
  INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作文记录表';

-- 作文批改结果表
CREATE TABLE mini_composition_result (
  result_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '结果ID',
  composition_id BIGINT NOT NULL COMMENT '作文ID',
  score INT COMMENT '分数(100分制)',
  error_annotations TEXT COMMENT '错误标注JSON',
  polished_content TEXT COMMENT '润色后完整作文',
  suggestions TEXT COMMENT '提分建议',
  ai_model VARCHAR(50) COMMENT 'AI模型',
  tokens_used INT COMMENT '消耗tokens',
  process_time INT COMMENT '处理耗时(毫秒)',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  FOREIGN KEY (composition_id) REFERENCES mini_composition(composition_id) ON DELETE CASCADE,
  INDEX idx_composition_id (composition_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作文批改结果表';

-- 用户表(简化版,如已有用户表可忽略)
CREATE TABLE mini_user (
  user_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
  openid VARCHAR(100) UNIQUE NOT NULL COMMENT '微信openid',
  nickname VARCHAR(100) COMMENT '昵称',
  avatar_url VARCHAR(500) COMMENT '头像',
  phone VARCHAR(20) COMMENT '手机号',
  grade_type VARCHAR(20) COMMENT '默认学段',
  status CHAR(1) DEFAULT '0' COMMENT '状态(0正常 1禁用)',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX idx_openid (openid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='小程序用户表';
