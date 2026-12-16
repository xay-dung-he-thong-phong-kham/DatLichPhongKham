-- MySQL dump 10.13  Distrib 8.0.46, for Win64 (x86_64)
--
-- Host: 127.0.0.1    Database: quan_ly_phong_kham
-- ------------------------------------------------------
-- Server version	8.0.46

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
-- Current Database: `quan_ly_phong_kham`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `quan_ly_phong_kham` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `quan_ly_phong_kham`;

--
-- Table structure for table `chi_tiet_don_thuoc`
--

DROP TABLE IF EXISTS `chi_tiet_don_thuoc`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `chi_tiet_don_thuoc` (
  `ma` bigint NOT NULL AUTO_INCREMENT,
  `ma_don_thuoc` bigint NOT NULL,
  `ten_thuoc` varchar(200) NOT NULL,
  `lieu_dung` varchar(100) NOT NULL,
  `tan_suat` varchar(100) NOT NULL,
  `so_ngay` smallint unsigned NOT NULL,
  `huong_dan` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`ma`),
  KEY `ix_chi_tiet_don_thuoc` (`ma_don_thuoc`),
  CONSTRAINT `fk_chi_tiet_don_thuoc` FOREIGN KEY (`ma_don_thuoc`) REFERENCES `don_thuoc` (`ma`),
  CONSTRAINT `ck_chi_tiet_don_thuoc_so_ngay` CHECK ((`so_ngay` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `don_thuoc`
--

DROP TABLE IF EXISTS `don_thuoc`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `don_thuoc` (
  `ma` bigint NOT NULL AUTO_INCREMENT,
  `ma_ho_so_kham` bigint NOT NULL,
  `tao_luc` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`ma`),
  UNIQUE KEY `uq_don_thuoc_ho_so` (`ma_ho_so_kham`),
  CONSTRAINT `fk_don_thuoc_ho_so` FOREIGN KEY (`ma_ho_so_kham`) REFERENCES `ho_so_kham` (`ma`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `ho_so_bac_si`
--

DROP TABLE IF EXISTS `ho_so_bac_si`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ho_so_bac_si` (
  `ma_bac_si` bigint NOT NULL,
  `chuc_vu` varchar(120) NOT NULL,
  `khoa` varchar(120) NOT NULL,
  PRIMARY KEY (`ma_bac_si`),
  CONSTRAINT `fk_ho_so_bac_si_tai_khoan` FOREIGN KEY (`ma_bac_si`) REFERENCES `tai_khoan` (`ma`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `ho_so_kham`
--

DROP TABLE IF EXISTS `ho_so_kham`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ho_so_kham` (
  `ma` bigint NOT NULL AUTO_INCREMENT,
  `ma_lich_kham` bigint NOT NULL,
  `chan_doan` varchar(500) NOT NULL,
  `ghi_chu` text,
  `hoan_thanh_luc` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`ma`),
  UNIQUE KEY `uq_ho_so_kham_lich_kham` (`ma_lich_kham`),
  CONSTRAINT `fk_ho_so_kham_lich_kham` FOREIGN KEY (`ma_lich_kham`) REFERENCES `lich_kham` (`ma`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `khung_gio_bac_si`
--

DROP TABLE IF EXISTS `khung_gio_bac_si`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `khung_gio_bac_si` (
  `ma` bigint NOT NULL AUTO_INCREMENT,
  `ma_bac_si` bigint NOT NULL,
  `bat_dau_luc` datetime NOT NULL,
  `ket_thuc_luc` datetime GENERATED ALWAYS AS ((`bat_dau_luc` + interval 30 minute)) VIRTUAL,
  PRIMARY KEY (`ma`),
  UNIQUE KEY `uq_khung_gio_bac_si_bat_dau` (`ma_bac_si`,`bat_dau_luc`),
  UNIQUE KEY `uq_khung_gio_ma_bat_dau` (`ma`,`bat_dau_luc`),
  CONSTRAINT `fk_khung_gio_bac_si` FOREIGN KEY (`ma_bac_si`) REFERENCES `tai_khoan` (`ma`),
  CONSTRAINT `ck_khung_gio_bat_dau` CHECK (((minute(`bat_dau_luc`) in (0,30)) and (second(`bat_dau_luc`) = 0)))
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `lich_kham`
--

DROP TABLE IF EXISTS `lich_kham`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `lich_kham` (
  `ma` bigint NOT NULL AUTO_INCREMENT,
  `ma_khung_gio` bigint NOT NULL,
  `bat_dau_luc` datetime NOT NULL,
  `ma_benh_nhan` bigint NOT NULL,
  `ly_do_kham` varchar(500) DEFAULT NULL,
  `trang_thai` enum('DA_DAT','DA_HOAN_THANH','DA_HUY') NOT NULL DEFAULT 'DA_DAT',
  `tao_luc` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `ma_khung_gio_hieu_luc` bigint GENERATED ALWAYS AS ((case when (`trang_thai` <> _utf8mb4'DA_HUY') then `ma_khung_gio` end)) VIRTUAL,
  `bat_dau_hieu_luc` datetime GENERATED ALWAYS AS ((case when (`trang_thai` <> _utf8mb4'DA_HUY') then `bat_dau_luc` end)) VIRTUAL,
  PRIMARY KEY (`ma`),
  UNIQUE KEY `uq_lich_kham_khung_gio_hieu_luc` (`ma_khung_gio_hieu_luc`),
  UNIQUE KEY `uq_lich_kham_benh_nhan_bat_dau_hieu_luc` (`ma_benh_nhan`,`bat_dau_hieu_luc`),
  KEY `ix_lich_kham_khung_gio_bat_dau` (`ma_khung_gio`,`bat_dau_luc`),
  KEY `ix_lich_kham_benh_nhan_bat_dau` (`ma_benh_nhan`,`bat_dau_luc`),
  CONSTRAINT `fk_lich_kham_benh_nhan` FOREIGN KEY (`ma_benh_nhan`) REFERENCES `tai_khoan` (`ma`),
  CONSTRAINT `fk_lich_kham_khung_gio` FOREIGN KEY (`ma_khung_gio`, `bat_dau_luc`) REFERENCES `khung_gio_bac_si` (`ma`, `bat_dau_luc`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `tai_khoan`
--

DROP TABLE IF EXISTS `tai_khoan`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tai_khoan` (
  `ma` bigint NOT NULL AUTO_INCREMENT,
  `ho_ten` varchar(120) NOT NULL,
  `email` varchar(254) NOT NULL,
  `mat_khau_bam` varchar(255) DEFAULT NULL,
  `vai_tro` enum('BENH_NHAN','BAC_SI','QUAN_TRI') NOT NULL,
  `tao_luc` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`ma`),
  UNIQUE KEY `uq_tai_khoan_email` (`email`),
  KEY `ix_tai_khoan_vai_tro_ho_ten` (`vai_tro`,`ho_ten`)
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-17  0:20:35
