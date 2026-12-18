-- ============================================================
--  单词闯关系统 数据库初始化脚本
--  用法：mysql -uroot -p < init.sql
--  或在 Navicat / DataGrip 中整体执行
-- ============================================================

CREATE DATABASE IF NOT EXISTS word_db
    DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE word_db;

DROP TABLE IF EXISTS study_record;
DROP TABLE IF EXISTS error_word;
DROP TABLE IF EXISTS word;
DROP TABLE IF EXISTS `user`;

-- 1. 用户表
CREATE TABLE `user` (
    uid       INT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username  VARCHAR(50)  NOT NULL UNIQUE COMMENT '用户名',
    pwd       VARCHAR(100) NOT NULL COMMENT '密码（课程项目明文，实际项目应加盐哈希）',
    reg_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间'
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- 2. 单词表（四级词库）
CREATE TABLE word (
    wid     INT AUTO_INCREMENT PRIMARY KEY COMMENT '单词ID',
    english VARCHAR(100) NOT NULL COMMENT '英文',
    chinese VARCHAR(200) NOT NULL COMMENT '中文释义',
    level   TINYINT      NOT NULL DEFAULT 1 COMMENT '难度：1基础 2进阶'
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- 3. 错题本（核心：间隔复习）
CREATE TABLE error_word (
    eid        INT AUTO_INCREMENT PRIMARY KEY COMMENT '错题ID',
    uid        INT NOT NULL COMMENT '用户ID',
    wid        INT NOT NULL COMMENT '单词ID',
    err_count  INT     NOT NULL DEFAULT 1 COMMENT '累计答错次数（排序考点）',
    stage      TINYINT NOT NULL DEFAULT 0 COMMENT '复习阶段：0刚错 1第一次答对 2第二次答对',
    last_study DATE    NOT NULL DEFAULT CURDATE() COMMENT '上次复习日期',
    next_study DATE    NOT NULL DEFAULT CURDATE() COMMENT '下次该复习日期',
    UNIQUE KEY uk_user_word (uid, wid),
    CONSTRAINT fk_ew_user FOREIGN KEY (uid) REFERENCES `user`(uid),
    CONSTRAINT fk_ew_word FOREIGN KEY (wid) REFERENCES word(wid)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- 4. 背诵/闯关记录
CREATE TABLE study_record (
    rid        INT AUTO_INCREMENT PRIMARY KEY COMMENT '记录ID',
    uid        INT NOT NULL COMMENT '用户ID',
    study_date DATE NOT NULL DEFAULT CURDATE() COMMENT '背诵日期',
    total_num  INT NOT NULL COMMENT '本轮总题数',
    right_num  INT NOT NULL COMMENT '答对题数',
    max_combo  INT NOT NULL DEFAULT 0 COMMENT '最高连击（闯关计分用）',
    score      INT NOT NULL DEFAULT 0 COMMENT '本轮得分',
    CONSTRAINT fk_sr_user FOREIGN KEY (uid) REFERENCES `user`(uid)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- ============================================================
--  种子数据：四级核心词汇（110 个，level 1=基础 / 2=进阶）
-- ============================================================
INSERT INTO word(english, chinese, level) VALUES
('ability','能力；才能',1),('achieve','实现；达到',2),('adapt','适应；改编',1),
('advantage','优势；有利条件',2),('affect','影响',1),('agreement','协议；同意',1),
('amount','数量；总计',2),('analyze','分析',2),('announce','宣布；通告',1),
('apply','申请；应用',2),('approach','方法；接近',2),('argue','争论；主张',1),
('attitude','态度；看法',2),('avoid','避免；避开',1),('balance','平衡；结余',1),
('benefit','益处；受益',2),('budget','预算',1),('campaign','运动；战役',2),
('capable','有能力的',1),('challenge','挑战',2),('communicate','交流；沟通',1),
('compare','比较；对比',1),('compete','竞争；比赛',2),('complete','完成；完整的',1),
('concern','关心；担忧',2),('condition','条件；状况',1),('confident','自信的',2),
('consider','考虑；认为',1),('constant','不断的；恒定的',2),('contribute','贡献；促成',2),
('culture','文化；教养',1),('decision','决定；决心',1),('develop','发展；开发',1),
('difference','差异；不同',1),('difficult','困难的',1),('discuss','讨论；商议',1),
('education','教育；培养',1),('effort','努力；力气',1),('environment','环境；自然环境',2),
('exercise','锻炼；练习',1),('experience','经验；经历',2),('explain','解释；说明',1),
('express','表达；表示',1),('failure','失败；故障',1),('familiar','熟悉的',2),
('focus','集中；焦点',2),('force','力量；强迫',1),('form','形成；形式',1),
('friendship','友谊；友好',1),('future','未来；前途',1),('general','普遍的；总的',1),
('generate','产生；生成',2),('goal','目标；球门',1),('habit','习惯；习性',1),
('happen','发生；碰巧',1),('health','健康；卫生',1),('improve','改善；提高',2),
('increase','增加；增长',1),('independent','独立的；自主的',2),('influence','影响；作用',2),
('information','信息；资料',1),('interest','兴趣；利益',1),('introduce','介绍；引进',1),
('knowledge','知识；了解',1),('language','语言',1),('level','水平；等级',1),
('limit','限制；界限',2),('manage','管理；设法完成',2),('memory','记忆；回忆',1),
('method','方法；办法',1),('motivate','激励；促进',2),('necessary','必要的；必需的',1),
('notice','注意；通知',1),('opportunity','机会；时机',2),('order','命令；顺序；订单',1),
('organize','组织；安排',2),('perform','表演；执行',2),('period','时期；周期',1),
('personality','性格；个性',2),('plan','计划；打算',1),('practice','练习；实践',1),
('prepare','准备；预备',1),('pressure','压力；压迫',2),('progress','进步；进展',2),
('purpose','目的；意图',1),('quality','质量；品质',2),('question','问题；疑问',1),
('reach','到达；达到',1),('realize','意识到；实现',2),('reason','原因；理由',1),
('remember','记住；记得',1),('repeat','重复；重说',1),('report','报告；报道',1),
('represent','代表；象征',2),('request','请求；要求',2),('require','需要；要求',2),
('research','研究；调查',2),('result','结果；成果',1),('review','复习；回顾；评论',2),
('skill','技能；技巧',1),('society','社会；社团',1),('solve','解决；解答',1),
('special','特别的；专门的',1),('spend','花费；度过',1),('strength','力量；优点',2),
('study','学习；研究',1),('success','成功；成就',1),('suggest','建议；表明',1),
('support','支持；支撑',1),('system','系统；制度',1),('technology','技术；工艺',2),
('think','思考；认为',1),('time','时间；次数',1),('train','训练；培训',1),
('understand','理解；明白',1),('useful','有用的；有益的',1),('value','价值；重视',1),
('variety','多样；种类',2),('view','观点；景色；查看',1),('vocabulary','词汇；词汇量',2),
('word','单词；话语',1),('work','工作；起作用',1);

-- 可选：一个测试账号（密码 123456）
INSERT INTO `user`(username, pwd) VALUES ('demo','123456');

SELECT COUNT(*) AS word_count FROM word;
