-- MySQL dump 10.13  Distrib 8.0.19, for Win64 (x86_64)
--
-- Host: 192.168.150.101    Database: rag
-- ------------------------------------------------------
-- Server version	8.0.29

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `chat_message`
--

DROP TABLE IF EXISTS `chat_message`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `chat_message` (
  `id` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '消息ID（主键）',
  `session_id` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '关联的会话ID',
  `sender` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '发送者：user/bot',
  `content` text COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '消息内容',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '消息发送时间',
  PRIMARY KEY (`id`),
  KEY `idx_session_id` (`session_id`),
  KEY `idx_created_at` (`create_time`),
  CONSTRAINT `chat_message_ibfk_1` FOREIGN KEY (`session_id`) REFERENCES `chat_session` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消息表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `chat_message`
--

LOCK TABLES `chat_message` WRITE;
/*!40000 ALTER TABLE `chat_message` DISABLE KEYS */;
INSERT INTO `chat_message` VALUES ('2011753874729840642','2010622772640231425','user','你有什么功能','2026-01-15 18:54:35'),('2011753896544415745','2010622772640231425','bot','我具备多种实用功能，包括但不限于：  \n- 地理位置查询（通过地址或坐标获取详细信息）  \n- 天气查询（根据城市名称或adcode获取实时天气）  \n- 路径规划（支持驾车、步行、骑行及公交等多种出行方式）  \n- 周边搜索（基于指定坐标和半径查找附近的POI）  \n- 关键词搜索（根据关键词查找相关地点）  \n- 距离测量（计算两点间的驾车、步行或直线距离）  \n- IP定位（根据IP地址定位地理位置）  \n- 任务创建（帮助用户创建待办任务）  \n\n以上功能均可通过调用相应工具实现。如需具体服务，请告诉我您的需求。（信息来自MCP工具）','2026-01-15 18:54:40'),('2011769892231561218','2010622772640231425','user','创建一个后天下午3点到4点的面试有关字节的面试','2026-01-15 19:58:14'),('2011769916910845954','2010622772640231425','bot','已成功创建后天下午3点到4点关于字节的面试任务。（信息来自MCP工具）','2026-01-15 19:58:20'),('2011772407970799617','2010622772640231425','user','创建一个18号下午3点到4点的面试有关华为的面试，这个有点重要','2026-01-15 20:08:14'),('2011772432725581826','2010622772640231425','bot','已成功创建18号下午3点到4点关于华为的面试任务，该任务已标记为重要。（信息来自MCP工具）','2026-01-15 20:08:20'),('2011794740123127809','2010622772640231425','user','最近一周有啥任务','2026-01-15 21:36:58'),('2011794764219404289','2010622772640231425','bot','最近一周的任务包括：  \n- 1月16日上午9点至10点，阿里面试（一面），状态为待开始，优先级为高，类别为工作。  \n- 1月16日下午3点30分至4点30分，美团面试（二面），状态为待开始，优先级为高，类别为个人。  \n- 1月18日下午3点至4点，华为面试（关于华为的面试），状态为待开始，优先级为高，类别为重要。  \n\n（信息来自MCP工具）','2026-01-15 21:37:04'),('2011795154281287681','2010622772640231425','user','你有哪些功能','2026-01-15 21:38:37'),('2011795164582498306','2010622772640231425','bot','我具备多种实用功能，包括但不限于：  \n- 地理位置查询（通过地址或坐标获取详细信息）  \n- 天气查询（根据城市名称或adcode获取实时天气）  \n- 路径规划（支持驾车、步行、骑行及公交等多种出行方式）  \n- 周边搜索（基于指定坐标和半径查找附近的POI）  \n- 关键词搜索（根据关键词查找相关地点）  \n- 距离测量（计算两点间的驾车、步行或直线距离）  \n- IP定位（根据IP地址定位地理位置）  \n- 任务创建（帮助用户创建待办任务）  \n\n以上功能均可通过调用相应工具实现。如需具体服务，请告诉我您的需求。（信息来自MCP工具）','2026-01-15 21:38:39');
/*!40000 ALTER TABLE `chat_message` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `chat_session`
--

DROP TABLE IF EXISTS `chat_session`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `chat_session` (
  `id` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '会话ID（主键）',
  `user_id` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户ID',
  `title` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '新会话' COMMENT '会话标题',
  `status` tinyint DEFAULT '1' COMMENT '状态：0-已关闭，1-活跃',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_updated_at` (`update_time`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会话表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `chat_session`
--

LOCK TABLES `chat_session` WRITE;
/*!40000 ALTER TABLE `chat_session` DISABLE KEYS */;
INSERT INTO `chat_session` VALUES ('2010622772640231425','2010542547017404417','你有什么功能',1,'2026-01-12 15:59:59','2026-01-15 18:54:40');
/*!40000 ALTER TABLE `chat_session` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `documents`
--

DROP TABLE IF EXISTS `documents`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `documents` (
  `id` varchar(32) NOT NULL COMMENT '文件ID',
  `user_id` varchar(36) NOT NULL COMMENT '用户ID',
  `file_name` varchar(255) NOT NULL COMMENT '文件名',
  `file_path` varchar(255) NOT NULL COMMENT '文件存储路径',
  `file_size` bigint NOT NULL COMMENT '文件大小(字节)',
  `file_type` varchar(50) NOT NULL COMMENT '文件类型',
  `vector_chunk_ids` varchar(255) DEFAULT NULL COMMENT '向量库Chunk ID列表',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '状态：0-禁用，1-启用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='文件信息表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `documents`
--

LOCK TABLES `documents` WRITE;
/*!40000 ALTER TABLE `documents` DISABLE KEYS */;
/*!40000 ALTER TABLE `documents` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `task`
--

DROP TABLE IF EXISTS `task`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `task` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '任务ID',
  `user_id` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户ID（关联到用户表）',
  `title` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '任务标题',
  `description` text COLLATE utf8mb4_unicode_ci COMMENT '任务描述',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `status` int NOT NULL DEFAULT '0' COMMENT '任务状态：0-未开始，1-进行中，2-已完成，3-已取消',
  `priority` int NOT NULL DEFAULT '1' COMMENT '优先级：0-低，1-中，2-高',
  `category` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'work' COMMENT '任务分类：work-工作，personal-个人，family-家庭，important-重要',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_update_time` (`update_time`),
  KEY `idx_status` (`status`),
  KEY `idx_priority` (`priority`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户任务表（存储用户的各类任务信息）';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `task`
--

LOCK TABLES `task` WRITE;
/*!40000 ALTER TABLE `task` DISABLE KEYS */;
INSERT INTO `task` VALUES (4,'2010542547017404417','阿里面试','一面','2026-01-16 09:00:00','2026-01-16 10:00:00',1,1,'work','2026-01-15 19:33:52','2026-01-15 19:33:52'),(5,'2010542547017404417','美团面试','二面','2026-01-16 15:30:00','2026-01-16 16:30:00',0,1,'personal','2026-01-15 19:34:41','2026-01-15 19:34:41'),(9,'2010542547017404417','华为面试','关于华为的面试','2026-01-18 15:00:00','2026-01-18 16:00:00',0,1,'important','2026-01-15 20:08:19','2026-01-15 20:08:19');
/*!40000 ALTER TABLE `task` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `upload_chunks`
--

DROP TABLE IF EXISTS `upload_chunks`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `upload_chunks` (
  `id` varchar(32) NOT NULL COMMENT '分片ID',
  `user_id` varchar(36) NOT NULL COMMENT '用户ID',
  `file_id` varchar(32) NOT NULL COMMENT '文件ID',
  `chunk_index` int NOT NULL COMMENT '分片索引',
  `total_chunks` int NOT NULL COMMENT '总分片数',
  `chunk_path` varchar(255) NOT NULL COMMENT '分片存储路径',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '状态：0-未上传，1-已上传',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_file_chunk` (`file_id`,`chunk_index`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='分片上传状态表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `upload_chunks`
--

LOCK TABLES `upload_chunks` WRITE;
/*!40000 ALTER TABLE `upload_chunks` DISABLE KEYS */;
/*!40000 ALTER TABLE `upload_chunks` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user`
--

DROP TABLE IF EXISTS `user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user` (
  `id` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户ID',
  `username` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户名',
  `password` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密码（加密存储）',
  `nickname` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '昵称',
  `email` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '邮箱',
  `status` tinyint DEFAULT '1' COMMENT '状态：0-禁用，1-启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_username` (`username`),
  UNIQUE KEY `idx_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user`
--

LOCK TABLES `user` WRITE;
/*!40000 ALTER TABLE `user` DISABLE KEYS */;
INSERT INTO `user` VALUES ('2010542547017404417','hhh','$2a$10$PIeaLsAPUeR9Zoez2xhbfONOdg.kLTHLmx/NHYmazTRanp6IsSH4e','你好','luxingsheng0503@163.com',1,'2026-01-12 10:41:12','2026-01-12 10:41:12');
/*!40000 ALTER TABLE `user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'rag'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-01-16 14:49:36
