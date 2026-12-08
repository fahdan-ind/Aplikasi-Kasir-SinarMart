-- MariaDB dump 10.19  Distrib 10.4.32-MariaDB, for Win64 (AMD64)
--
-- Host: localhost    Database: sinar_mart
-- ------------------------------------------------------
-- Server version	10.4.32-MariaDB-log

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Current Database: `sinar_mart`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `sinar_mart` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */;

USE `sinar_mart`;

--
-- Table structure for table `barang`
--

DROP TABLE IF EXISTS `barang`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `barang` (
  `kode` varchar(20) NOT NULL,
  `nama` varchar(100) NOT NULL,
  `kategori` varchar(50) NOT NULL,
  `satuan` varchar(30) NOT NULL,
  `harga_beli` decimal(12,2) NOT NULL,
  `harga_jual` decimal(12,2) NOT NULL,
  `stok` int(11) NOT NULL DEFAULT 0,
  `stok_minimum` int(11) NOT NULL DEFAULT 0,
  `aktif` tinyint(1) NOT NULL DEFAULT 1,
  `stok_rusak` int(11) NOT NULL DEFAULT 0,
  PRIMARY KEY (`kode`),
  UNIQUE KEY `uq_barang_kode` (`kode`),
  CONSTRAINT `chk_barang_harga_nonneg` CHECK (`harga_beli` >= 0 and `harga_jual` >= 0),
  CONSTRAINT `chk_barang_harga_jual` CHECK (`harga_jual` >= `harga_beli`),
  CONSTRAINT `chk_barang_stok` CHECK (`stok` >= 0 and `stok_minimum` >= 0),
  CONSTRAINT `chk_barang_aktif` CHECK (`aktif` in (0,1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `barang`
--

LOCK TABLES `barang` WRITE;
/*!40000 ALTER TABLE `barang` DISABLE KEYS */;
INSERT INTO `barang` VALUES ('B001','Beras 5 kg','Sembako','kantong',62000.00,68000.00,35,10,1,0),('B002','Minyak 1 L','Sembako','botol',16000.00,18000.00,60,15,1,0),('B003','Teh Botol','Minuman','botol',3800.00,5000.00,112,24,1,0),('B004','Air Mineral 600 ml','Minuman','botol',2000.00,3000.00,32,24,1,2),('B005','Gula 1 kg','Sembako','kantong',14000.00,16000.00,8,12,1,0),('B006','Telur 1 kg','Sembako','kg',25000.00,29000.00,23,8,1,0),('B007','Mie Instan','Makanan','bungkus',2800.00,3500.00,94,20,1,0),('B008','Kopi Sachet','Minuman','sachet',1200.00,2000.00,80,20,1,0),('B009','Sabun Mandi','Perlengkapan Mandi','pcs',3500.00,5000.00,40,10,1,0),('B010','Shampo Sachet','Perlengkapan Mandi','sachet',800.00,1500.00,60,15,1,0),('B011','Roti Tawar','Makanan','bungkus',12000.00,15000.00,15,5,1,0),('B012','Susu UHT 1 L','Minuman','kotak',16000.00,20000.00,1,6,1,0),('B013','Detergen 800 g','Rumah Tangga','bungkus',18000.00,23000.00,12,5,1,0),('B014','Tisu Gulung','Rumah Tangga','pcs',4000.00,6000.00,9,4,1,0),('B015','Beras 1 kg','Sembako','kg',13000.00,15000.00,7,10,1,0),('B016','Minyak 2 L','Sembako','botol',29000.00,35000.00,25,8,1,0);
/*!40000 ALTER TABLE `barang` ENABLE KEYS */;
UNLOCK TABLES;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_unicode_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_AUTO_VALUE_ON_ZERO' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER trg_t4_catat_perubahan_harga
AFTER UPDATE ON barang
FOR EACH ROW
BEGIN
    IF OLD.harga_beli <> NEW.harga_beli OR OLD.harga_jual <> NEW.harga_jual THEN
        INSERT INTO jejak_perubahan (
            waktu,
            pengguna_id,
            tabel,
            aksi,
            nilai_lama,
            nilai_baru,
            alasan
        ) VALUES (
            NOW(),
            COALESCE(@pengguna_id, 1),
            'barang',
            'UBAH_HARGA',
            CONCAT('kode=', OLD.kode, '; harga_beli=', OLD.harga_beli, '; harga_jual=', OLD.harga_jual),
            CONCAT('kode=', NEW.kode, '; harga_beli=', NEW.harga_beli, '; harga_jual=', NEW.harga_jual),
            COALESCE(@alasan_perubahan, 'Perubahan harga barang')
        );
    END IF;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = cp850 */ ;
/*!50003 SET character_set_results = cp850 */ ;
/*!50003 SET collation_connection  = cp850_general_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_ZERO_IN_DATE,NO_ZERO_DATE,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER trg_barang_reset_harga_khusus
AFTER UPDATE ON barang
FOR EACH ROW
BEGIN
  IF NEW.harga_jual <> OLD.harga_jual THEN
    UPDATE harga_khusus SET aktif = 0
    WHERE kode_barang = NEW.kode AND aktif = 1;
  END IF;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `detail_penerimaan`
--

DROP TABLE IF EXISTS `detail_penerimaan`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `detail_penerimaan` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `penerimaan_id` int(11) NOT NULL,
  `kode_barang` varchar(20) NOT NULL,
  `jumlah_faktur` int(11) NOT NULL,
  `jumlah_baik` int(11) NOT NULL,
  `jumlah_rusak` int(11) NOT NULL DEFAULT 0,
  `catatan` varchar(255) DEFAULT NULL,
  `keputusan_rusak` enum('belum','dikembalikan','dibuang','dijual_murah') NOT NULL DEFAULT 'belum',
  `harga_beli` decimal(12,2) NOT NULL DEFAULT 0.00,
  PRIMARY KEY (`id`),
  KEY `fk_dp_penerimaan` (`penerimaan_id`),
  KEY `fk_dp_barang` (`kode_barang`),
  CONSTRAINT `fk_dp_barang` FOREIGN KEY (`kode_barang`) REFERENCES `barang` (`kode`),
  CONSTRAINT `fk_dp_penerimaan` FOREIGN KEY (`penerimaan_id`) REFERENCES `penerimaan` (`id`),
  CONSTRAINT `chk_dp_jumlah` CHECK (`jumlah_faktur` > 0 and `jumlah_baik` >= 0 and `jumlah_rusak` >= 0 and `jumlah_baik` + `jumlah_rusak` = `jumlah_faktur`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `detail_penerimaan`
--

LOCK TABLES `detail_penerimaan` WRITE;
/*!40000 ALTER TABLE `detail_penerimaan` DISABLE KEYS */;
INSERT INTO `detail_penerimaan` VALUES (1,1,'B004',24,22,2,'2 botol penyok','belum',2000.00),(2,2,'B004',48,46,2,'Dua dus penyok saat pengiriman.','belum',2000.00),(3,2,'B002',24,24,0,NULL,'belum',16000.00);
/*!40000 ALTER TABLE `detail_penerimaan` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `detail_pesanan`
--

DROP TABLE IF EXISTS `detail_pesanan`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `detail_pesanan` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `pesanan_id` int(11) NOT NULL,
  `kode_barang` varchar(20) NOT NULL,
  `jumlah` int(11) NOT NULL,
  `harga_beli` decimal(12,2) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_dp2_pesanan` (`pesanan_id`),
  KEY `fk_dp2_barang` (`kode_barang`),
  CONSTRAINT `fk_dp2_barang` FOREIGN KEY (`kode_barang`) REFERENCES `barang` (`kode`),
  CONSTRAINT `fk_dp2_pesanan` FOREIGN KEY (`pesanan_id`) REFERENCES `pesanan` (`id`) ON DELETE CASCADE,
  CONSTRAINT `chk_dp2_jumlah` CHECK (`jumlah` > 0),
  CONSTRAINT `chk_dp2_harga` CHECK (`harga_beli` >= 0)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `detail_pesanan`
--

LOCK TABLES `detail_pesanan` WRITE;
/*!40000 ALTER TABLE `detail_pesanan` DISABLE KEYS */;
INSERT INTO `detail_pesanan` VALUES (1,1,'B004',48,2000.00),(2,1,'B002',24,16000.00);
/*!40000 ALTER TABLE `detail_pesanan` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `detail_transaksi`
--

DROP TABLE IF EXISTS `detail_transaksi`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `detail_transaksi` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `transaksi_id` int(11) NOT NULL,
  `kode_barang` varchar(20) NOT NULL,
  `jumlah` int(11) NOT NULL,
  `harga_satuan` decimal(12,2) NOT NULL,
  `harga_beli` decimal(12,2) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_dt_transaksi` (`transaksi_id`),
  KEY `fk_dt_barang` (`kode_barang`),
  CONSTRAINT `fk_dt_barang` FOREIGN KEY (`kode_barang`) REFERENCES `barang` (`kode`),
  CONSTRAINT `fk_dt_transaksi` FOREIGN KEY (`transaksi_id`) REFERENCES `transaksi` (`id`),
  CONSTRAINT `chk_dt_jumlah` CHECK (`jumlah` > 0),
  CONSTRAINT `chk_dt_harga` CHECK (`harga_satuan` >= 0 and `harga_beli` >= 0)
) ENGINE=InnoDB AUTO_INCREMENT=22 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `detail_transaksi`
--

LOCK TABLES `detail_transaksi` WRITE;
/*!40000 ALTER TABLE `detail_transaksi` DISABLE KEYS */;
INSERT INTO `detail_transaksi` VALUES (1,1,'B001',1,68000.00,62000.00),(2,1,'B002',2,18000.00,16000.00),(3,1,'B003',3,5000.00,3800.00),(4,2,'B001',1,68000.00,62000.00),(5,2,'B002',2,18000.00,16000.00),(6,2,'B003',3,5000.00,3800.00),(7,3,'B001',2,68000.00,62000.00),(8,5,'B003',4,5000.00,3800.00),(14,9,'B001',1,68000.00,62000.00),(15,10,'B003',4,5000.00,3800.00),(16,10,'B007',6,3500.00,2800.00),(18,11,'B006',2,29000.00,25000.00),(19,11,'B012',1,20000.00,16000.00),(21,12,'B001',2,68000.00,62000.00);
/*!40000 ALTER TABLE `detail_transaksi` ENABLE KEYS */;
UNLOCK TABLES;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_unicode_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_AUTO_VALUE_ON_ZERO' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER trg_t1_cek_stok_detail_transaksi
BEFORE INSERT ON detail_transaksi
FOR EACH ROW
BEGIN
    DECLARE v_stok INT DEFAULT NULL;

    SELECT stok INTO v_stok
    FROM barang
    WHERE kode = NEW.kode_barang
    FOR UPDATE;

    IF v_stok IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Ditolak (T1): Kode barang tidak ditemukan.';
    END IF;

    IF v_stok < NEW.jumlah THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Ditolak (T1): Stok barang tidak mencukupi untuk transaksi.';
    END IF;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_unicode_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_AUTO_VALUE_ON_ZERO' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER trg_t2_kurangi_stok_detail_transaksi
AFTER INSERT ON detail_transaksi
FOR EACH ROW
BEGIN
    UPDATE barang
    SET stok = stok - NEW.jumlah
    WHERE kode = NEW.kode_barang;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `harga_khusus`
--

DROP TABLE IF EXISTS `harga_khusus`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `harga_khusus` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `kode_barang` varchar(20) NOT NULL,
  `harga_jual` decimal(12,2) NOT NULL,
  `disetujui_oleh` int(11) NOT NULL,
  `waktu` datetime NOT NULL DEFAULT current_timestamp(),
  `alasan` varchar(255) NOT NULL,
  `aktif` tinyint(1) NOT NULL DEFAULT 1,
  PRIMARY KEY (`id`),
  KEY `idx_hk_barang_aktif` (`kode_barang`,`aktif`,`waktu`),
  KEY `fk_hk_pengguna` (`disetujui_oleh`),
  CONSTRAINT `fk_hk_barang` FOREIGN KEY (`kode_barang`) REFERENCES `barang` (`kode`),
  CONSTRAINT `fk_hk_pengguna` FOREIGN KEY (`disetujui_oleh`) REFERENCES `pengguna` (`id`),
  CONSTRAINT `chk_hk_harga` CHECK (`harga_jual` >= 0),
  CONSTRAINT `chk_hk_aktif` CHECK (`aktif` in (0,1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `harga_khusus`
--

LOCK TABLES `harga_khusus` WRITE;
/*!40000 ALTER TABLE `harga_khusus` DISABLE KEYS */;
/*!40000 ALTER TABLE `harga_khusus` ENABLE KEYS */;
UNLOCK TABLES;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = cp850 */ ;
/*!50003 SET character_set_results = cp850 */ ;
/*!50003 SET collation_connection  = cp850_general_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_ZERO_IN_DATE,NO_ZERO_DATE,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER trg_harga_khusus_pemilik
BEFORE INSERT ON harga_khusus
FOR EACH ROW
BEGIN
  DECLARE v_peran VARCHAR(20);
  DECLARE v_aktif TINYINT(1);

  SELECT peran, aktif INTO v_peran, v_aktif
  FROM pengguna WHERE id = NEW.disetujui_oleh;

  IF v_peran IS NULL OR v_aktif = 0 OR v_peran <> 'pemilik' THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'Harga khusus hanya boleh disetujui pemilik aktif.';
  END IF;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `jejak_perubahan`
--

DROP TABLE IF EXISTS `jejak_perubahan`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `jejak_perubahan` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `waktu` datetime NOT NULL DEFAULT current_timestamp(),
  `pengguna_id` int(11) NOT NULL,
  `tabel` varchar(50) NOT NULL,
  `aksi` varchar(50) NOT NULL,
  `nilai_lama` text DEFAULT NULL,
  `nilai_baru` text DEFAULT NULL,
  `alasan` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_jejak_pengguna` (`pengguna_id`),
  CONSTRAINT `fk_jejak_pengguna` FOREIGN KEY (`pengguna_id`) REFERENCES `pengguna` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `jejak_perubahan`
--

LOCK TABLES `jejak_perubahan` WRITE;
/*!40000 ALTER TABLE `jejak_perubahan` DISABLE KEYS */;
INSERT INTO `jejak_perubahan` VALUES (1,'2026-12-03 08:05:03',1,'transaksi','TANDAI_DUPLIKAT','no_transaksi=TRX-20261205-0008; status=lunas','no_transaksi=TRX-20261205-0008; status=diduga_duplikat','Shift sama, total sama, rincian identik, selisih 60 detik, tanpa kunci_idempoten'),(2,'2026-12-03 08:07:04',1,'barang','VERIFIKASI_PENERIMAAN','kode=B004; stok=10','kode=B004; stok=32','Penerimaan ID 1 disetujui (+22 baik)'),(3,'2026-12-04 14:55:18',3,'pesanan','BUAT_PESANAN',NULL,'pemasok_id=1; item=2','Pesanan restok dibuat admin gudang'),(4,'2026-12-04 14:55:22',3,'pesanan','KIRIM_PESANAN','status=draft','status=dikirim','Pesanan dikirim ke pemasok'),(5,'2026-12-04 14:55:32',12,'pesanan','KONFIRMASI_PENGIRIMAN_PEMASOK','status=dikirim','status=dikonfirmasi; no_pesanan=PO-20261204-0001','Pemasok mengonfirmasi pengiriman barang'),(6,'2026-12-04 14:55:41',3,'penerimaan','CATAT_PENERIMAAN',NULL,'no_faktur=FKT-20261204-002; pemasok_id=1; status=menunggu; item=2','Penerimaan dicatat admin gudang, menunggu verifikasi pemilik'),(7,'2026-12-04 14:56:11',3,'penerimaan','BAYAR_PEMASOK','sisa_utang_sebelum=48000','dibayar=20000; sisa_utang_setelah=28000; status=BELUM LUNAS','Transfer BCA sebagian, bukti TF-20261204-020.'),(8,'2026-12-04 14:56:39',2,'transaksi','SIMPAN_TRANSAKSI',NULL,'no_transaksi=TRX-20261204-0001; total=68000.00; metode=tunai; shift_id=11','Transaksi penjualan dibuat kasir melalui POS'),(9,'2026-12-04 14:57:11',2,'transaksi','SIMPAN_TRANSAKSI',NULL,'no_transaksi=TRX-20261204-0002; total=41000.00; metode=qris; shift_id=11','Transaksi penjualan dibuat kasir melalui POS'),(10,'2026-12-04 14:57:14',2,'transaksi','SIMPAN_TRANSAKSI',NULL,'no_transaksi=TRX-20261204-0003; total=78000.00; metode=transfer; shift_id=11','Transaksi penjualan dibuat kasir melalui POS'),(11,'2026-12-04 14:57:17',2,'transaksi','SIMPAN_TRANSAKSI',NULL,'no_transaksi=TRX-20261204-0004; total=129200.00; metode=tunai; shift_id=11','Transaksi penjualan dibuat kasir melalui POS'),(12,'2026-12-04 14:57:21',2,'retur','AJUKAN_RETUR',NULL,'no_transaksi=TRX-20261204-0002; kode=B003; jumlah=1','Pelanggan menukar satu botol karena salah ambil rasa.');
/*!40000 ALTER TABLE `jejak_perubahan` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `outbox_transaksi`
--

DROP TABLE IF EXISTS `outbox_transaksi`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `outbox_transaksi` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `transaksi_id` int(11) NOT NULL,
  `kunci_idempoten` varchar(100) NOT NULL,
  `payload` longtext DEFAULT NULL,
  `status` enum('pending','terkirim','gagal') NOT NULL DEFAULT 'pending',
  `percobaan` int(11) NOT NULL DEFAULT 0,
  `dibuat_pada` datetime NOT NULL DEFAULT current_timestamp(),
  `dikirim_pada` datetime DEFAULT NULL,
  `pesan_error` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_outbox_kunci` (`kunci_idempoten`),
  KEY `idx_outbox_status` (`status`),
  KEY `fk_outbox_transaksi` (`transaksi_id`),
  CONSTRAINT `fk_outbox_transaksi` FOREIGN KEY (`transaksi_id`) REFERENCES `transaksi` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `outbox_transaksi`
--

LOCK TABLES `outbox_transaksi` WRITE;
/*!40000 ALTER TABLE `outbox_transaksi` DISABLE KEYS */;
/*!40000 ALTER TABLE `outbox_transaksi` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pemasok`
--

DROP TABLE IF EXISTS `pemasok`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `pemasok` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `nama` varchar(100) NOT NULL,
  `kontak` varchar(50) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pemasok`
--

LOCK TABLES `pemasok` WRITE;
/*!40000 ALTER TABLE `pemasok` DISABLE KEYS */;
INSERT INTO `pemasok` VALUES (1,'CV Tirta Makmur','0812-0000-0001');
/*!40000 ALTER TABLE `pemasok` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pembayaran_pemasok`
--

DROP TABLE IF EXISTS `pembayaran_pemasok`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `pembayaran_pemasok` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `penerimaan_id` int(11) NOT NULL,
  `tanggal` date NOT NULL,
  `jumlah` decimal(12,2) NOT NULL,
  `metode` enum('tunai','transfer') NOT NULL,
  `catatan` varchar(255) DEFAULT NULL,
  `dibuat_oleh` int(11) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_bp_penerimaan` (`penerimaan_id`),
  KEY `fk_bp_dibuat` (`dibuat_oleh`),
  CONSTRAINT `fk_bp_dibuat` FOREIGN KEY (`dibuat_oleh`) REFERENCES `pengguna` (`id`),
  CONSTRAINT `fk_bp_penerimaan` FOREIGN KEY (`penerimaan_id`) REFERENCES `penerimaan` (`id`),
  CONSTRAINT `chk_bp_jumlah` CHECK (`jumlah` > 0)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pembayaran_pemasok`
--

LOCK TABLES `pembayaran_pemasok` WRITE;
/*!40000 ALTER TABLE `pembayaran_pemasok` DISABLE KEYS */;
INSERT INTO `pembayaran_pemasok` VALUES (1,1,'2026-12-04',20000.00,'transfer','Transfer BCA sebagian, bukti TF-20261204-020.',3);
/*!40000 ALTER TABLE `pembayaran_pemasok` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `penerimaan`
--

DROP TABLE IF EXISTS `penerimaan`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `penerimaan` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `no_faktur` varchar(50) NOT NULL,
  `pemasok_id` int(11) NOT NULL,
  `tanggal` date NOT NULL,
  `status_verifikasi` enum('menunggu','disetujui','ditolak') NOT NULL DEFAULT 'menunggu',
  `status_bayar` enum('tunai','utang') NOT NULL,
  `jatuh_tempo` date DEFAULT NULL,
  `dibuat_oleh` int(11) NOT NULL,
  `diverifikasi_oleh` int(11) DEFAULT NULL,
  `pesanan_id` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_penerimaan_no_faktur` (`no_faktur`),
  KEY `fk_penerimaan_pemasok` (`pemasok_id`),
  KEY `fk_penerimaan_dibuat` (`dibuat_oleh`),
  KEY `fk_penerimaan_verif` (`diverifikasi_oleh`),
  KEY `fk_penerimaan_pesanan` (`pesanan_id`),
  CONSTRAINT `fk_penerimaan_dibuat` FOREIGN KEY (`dibuat_oleh`) REFERENCES `pengguna` (`id`),
  CONSTRAINT `fk_penerimaan_pemasok` FOREIGN KEY (`pemasok_id`) REFERENCES `pemasok` (`id`),
  CONSTRAINT `fk_penerimaan_pesanan` FOREIGN KEY (`pesanan_id`) REFERENCES `pesanan` (`id`),
  CONSTRAINT `fk_penerimaan_verif` FOREIGN KEY (`diverifikasi_oleh`) REFERENCES `pengguna` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `penerimaan`
--

LOCK TABLES `penerimaan` WRITE;
/*!40000 ALTER TABLE `penerimaan` DISABLE KEYS */;
INSERT INTO `penerimaan` VALUES (1,'FKT-20261205-001',1,'2026-12-05','disetujui','utang','2026-12-19',3,1,NULL),(2,'FKT-20261204-002',1,'2026-12-04','menunggu','utang','2026-12-18',3,NULL,1);
/*!40000 ALTER TABLE `penerimaan` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pengguna`
--

DROP TABLE IF EXISTS `pengguna`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `pengguna` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `nama` varchar(100) NOT NULL,
  `username` varchar(50) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `peran` enum('pemilik','kasir','admin_gudang','pemasok') NOT NULL,
  `pemasok_id` int(11) DEFAULT NULL,
  `aktif` tinyint(1) NOT NULL DEFAULT 1,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_pengguna_username` (`username`),
  KEY `fk_pengguna_pemasok` (`pemasok_id`),
  CONSTRAINT `fk_pengguna_pemasok` FOREIGN KEY (`pemasok_id`) REFERENCES `pemasok` (`id`),
  CONSTRAINT `chk_pengguna_aktif` CHECK (`aktif` in (0,1))
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pengguna`
--

LOCK TABLES `pengguna` WRITE;
/*!40000 ALTER TABLE `pengguna` DISABLE KEYS */;
INSERT INTO `pengguna` VALUES (1,'Pemilik','pemilik','$2y$12$GN/3asKLeXyjKUyPSpey1epD1RrJkKANXdJfdJZxzim6xVJelCOES','pemilik',NULL,1),(2,'Rina','rina','$2y$12$0hjYFz0l3wF/I.jFNDizJu44ZbTEmSu/7ZqU5CT7dxAhAwr14Ne4e','kasir',NULL,1),(3,'Admin Gudang','gudang','$2y$12$WKBavCIRJY/OjHA.rPe4d.ti6HpnDoyQ79pL2YwSA3SqhuERwJfmC','admin_gudang',NULL,1),(12,'CV Tirta Makmur','pemasok','$2y$12$Kxr6x5L7WU1Iyz3QOsPYaO9q8tjQcmGJEW5R8Ru.5RQ7s9WepTasG','pemasok',1,1);
/*!40000 ALTER TABLE `pengguna` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pesanan`
--

DROP TABLE IF EXISTS `pesanan`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `pesanan` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `no_pesanan` varchar(50) NOT NULL,
  `pemasok_id` int(11) NOT NULL,
  `tanggal` date NOT NULL,
  `status` enum('draft','dikirim','dikonfirmasi','diterima','dibatalkan') NOT NULL DEFAULT 'draft',
  `dikonfirmasi_pada` datetime DEFAULT NULL,
  `dibuat_oleh` int(11) NOT NULL,
  `catatan` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_pesanan_no` (`no_pesanan`),
  KEY `fk_pesanan_pemasok` (`pemasok_id`),
  KEY `fk_pesanan_dibuat` (`dibuat_oleh`),
  CONSTRAINT `fk_pesanan_dibuat` FOREIGN KEY (`dibuat_oleh`) REFERENCES `pengguna` (`id`),
  CONSTRAINT `fk_pesanan_pemasok` FOREIGN KEY (`pemasok_id`) REFERENCES `pemasok` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pesanan`
--

LOCK TABLES `pesanan` WRITE;
/*!40000 ALTER TABLE `pesanan` DISABLE KEYS */;
INSERT INTO `pesanan` VALUES (1,'PO-20261204-0001',1,'2026-12-04','dikonfirmasi','2026-12-04 14:55:32',3,'Restok awal Desember. Mohon dikirim sebelum akhir minggu.');
/*!40000 ALTER TABLE `pesanan` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `retur`
--

DROP TABLE IF EXISTS `retur`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `retur` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `no_retur` varchar(50) NOT NULL,
  `transaksi_id` int(11) NOT NULL,
  `kode_barang` varchar(20) NOT NULL,
  `jumlah` int(11) NOT NULL,
  `alasan` varchar(255) NOT NULL,
  `tindakan` enum('uang_kembali','tukar_barang') NOT NULL,
  `layak_jual` tinyint(1) NOT NULL DEFAULT 0,
  `status` enum('menunggu','disetujui','ditolak') NOT NULL DEFAULT 'menunggu',
  `disetujui_oleh` int(11) DEFAULT NULL,
  `waktu` datetime NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_retur_no` (`no_retur`),
  KEY `fk_retur_transaksi` (`transaksi_id`),
  KEY `fk_retur_barang` (`kode_barang`),
  KEY `fk_retur_disetujui` (`disetujui_oleh`),
  KEY `idx_retur_transaksi_barang` (`transaksi_id`,`kode_barang`,`status`),
  CONSTRAINT `fk_retur_barang` FOREIGN KEY (`kode_barang`) REFERENCES `barang` (`kode`),
  CONSTRAINT `fk_retur_disetujui` FOREIGN KEY (`disetujui_oleh`) REFERENCES `pengguna` (`id`),
  CONSTRAINT `fk_retur_transaksi` FOREIGN KEY (`transaksi_id`) REFERENCES `transaksi` (`id`),
  CONSTRAINT `chk_retur_jumlah` CHECK (`jumlah` > 0),
  CONSTRAINT `chk_retur_layak` CHECK (`layak_jual` in (0,1))
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `retur`
--

LOCK TABLES `retur` WRITE;
/*!40000 ALTER TABLE `retur` DISABLE KEYS */;
INSERT INTO `retur` VALUES (1,'RTR-20261206-0001',1,'B003',1,'Botol bocor','uang_kembali',0,'menunggu',NULL,'2026-12-05 09:41:00'),(2,'RTR-20261204-0001',10,'B003',1,'Pelanggan menukar satu botol karena salah ambil rasa.','tukar_barang',1,'menunggu',NULL,'2026-12-04 14:57:21');
/*!40000 ALTER TABLE `retur` ENABLE KEYS */;
UNLOCK TABLES;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = cp850 */ ;
/*!50003 SET character_set_results = cp850 */ ;
/*!50003 SET collation_connection  = cp850_general_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_ZERO_IN_DATE,NO_ZERO_DATE,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER trg_retur_stok
AFTER UPDATE ON retur
FOR EACH ROW
BEGIN
  IF NEW.status = 'disetujui' AND OLD.status <> 'disetujui' THEN
    IF NEW.layak_jual = 1 THEN
      UPDATE barang SET stok = stok + NEW.jumlah
      WHERE kode = NEW.kode_barang;
    ELSE
      UPDATE barang SET stok_rusak = stok_rusak + NEW.jumlah
      WHERE kode = NEW.kode_barang;
    END IF;

    INSERT INTO jejak_perubahan (
      waktu, pengguna_id, tabel, aksi, nilai_lama, nilai_baru, alasan
    ) VALUES (
      NOW(),
      COALESCE(NEW.disetujui_oleh, 1),
      'retur',
      'SETUJU_RETUR',
      CONCAT('no_retur=', NEW.no_retur, '; jumlah=', NEW.jumlah, '; layak_jual=', NEW.layak_jual),
      CONCAT('stok diperbarui untuk ', NEW.kode_barang),
      COALESCE(NEW.alasan, 'Retur disetujui')
    );
  END IF;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `shift`
--

DROP TABLE IF EXISTS `shift`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `shift` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `kasir_id` int(11) NOT NULL,
  `waktu_buka` datetime NOT NULL,
  `waktu_tutup` datetime DEFAULT NULL,
  `modal_awal` decimal(12,2) NOT NULL,
  `uang_fisik` decimal(12,2) DEFAULT NULL,
  `selisih` decimal(12,2) DEFAULT NULL,
  `terkunci` tinyint(1) NOT NULL DEFAULT 0,
  `catatan_klarifikasi` text DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_shift_kasir` (`kasir_id`),
  CONSTRAINT `fk_shift_kasir` FOREIGN KEY (`kasir_id`) REFERENCES `pengguna` (`id`),
  CONSTRAINT `chk_shift_modal` CHECK (`modal_awal` >= 0),
  CONSTRAINT `chk_shift_uang_fisik` CHECK (`uang_fisik` is null or `uang_fisik` >= 0),
  CONSTRAINT `chk_shift_terkunci` CHECK (`terkunci` in (0,1))
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `shift`
--

LOCK TABLES `shift` WRITE;
/*!40000 ALTER TABLE `shift` DISABLE KEYS */;
INSERT INTO `shift` VALUES (1,2,'2026-12-05 07:00:00','2026-12-05 14:00:00',200000.00,308050.00,-5000.00,1,'Catatan laci: ambil Rp5.000 tanpa waktu, tujuan, dan persetujuan pemilik'),(2,2,'2026-12-06 07:00:00','2026-12-06 14:00:00',150000.00,299200.00,0.00,1,'Rekap harian sesuai prosedur; tidak ada selisih kas.'),(11,2,'2026-12-03 14:42:18',NULL,200000.00,NULL,NULL,0,NULL);
/*!40000 ALTER TABLE `shift` ENABLE KEYS */;
UNLOCK TABLES;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_unicode_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_AUTO_VALUE_ON_ZERO' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER trg_cek_satu_shift_terbuka
BEFORE INSERT ON shift
FOR EACH ROW
BEGIN
    DECLARE v_jumlah_aktif INT DEFAULT 0;
    SELECT COUNT(*) INTO v_jumlah_aktif
    FROM shift
    WHERE kasir_id = NEW.kasir_id
      AND waktu_tutup IS NULL
      AND terkunci = 0;

    IF v_jumlah_aktif > 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Kasir masih memiliki shift terbuka yang belum ditutup.';
    END IF;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `transaksi`
--

DROP TABLE IF EXISTS `transaksi`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `transaksi` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `no_transaksi` varchar(50) NOT NULL,
  `kunci_idempoten` varchar(100) DEFAULT NULL,
  `shift_id` int(11) NOT NULL,
  `waktu` datetime NOT NULL,
  `subtotal` decimal(12,2) NOT NULL,
  `diskon` decimal(12,2) NOT NULL DEFAULT 0.00,
  `total` decimal(12,2) NOT NULL,
  `metode` enum('tunai','qris','transfer') NOT NULL,
  `nominal_bayar` decimal(12,2) NOT NULL,
  `kembalian` decimal(12,2) NOT NULL DEFAULT 0.00,
  `status` enum('lunas','diduga_duplikat') NOT NULL DEFAULT 'lunas',
  `bukti_bayar` varchar(255) DEFAULT NULL,
  `diskon_manual` decimal(12,2) NOT NULL DEFAULT 0.00,
  `diskon_oleh` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_transaksi_no` (`no_transaksi`),
  UNIQUE KEY `uq_transaksi_kunci` (`kunci_idempoten`),
  KEY `fk_transaksi_shift` (`shift_id`),
  KEY `fk_transaksi_diskon_oleh` (`diskon_oleh`),
  KEY `idx_trx_shift_metode` (`shift_id`,`metode`,`status`),
  CONSTRAINT `fk_transaksi_diskon_oleh` FOREIGN KEY (`diskon_oleh`) REFERENCES `pengguna` (`id`),
  CONSTRAINT `fk_transaksi_shift` FOREIGN KEY (`shift_id`) REFERENCES `shift` (`id`),
  CONSTRAINT `chk_trx_nominal` CHECK (`nominal_bayar` >= `total`),
  CONSTRAINT `chk_trx_nilai` CHECK (`subtotal` >= 0 and `diskon` >= 0 and `total` >= 0 and `kembalian` >= 0)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `transaksi`
--

LOCK TABLES `transaksi` WRITE;
/*!40000 ALTER TABLE `transaksi` DISABLE KEYS */;
INSERT INTO `transaksi` VALUES (1,'TRX-20261205-0007','KUNCI-RINA-0007',1,'2026-12-05 09:41:00',119000.00,5950.00,113050.00,'tunai',120000.00,6950.00,'lunas',NULL,0.00,NULL),(2,'TRX-20261205-0008',NULL,1,'2026-12-05 09:42:00',119000.00,5950.00,113050.00,'tunai',120000.00,6950.00,'diduga_duplikat',NULL,0.00,NULL),(3,'TRX-20261206-0001','KUNCI-UJI-001',2,'2026-12-06 08:15:00',136000.00,6800.00,129200.00,'tunai',130000.00,800.00,'lunas',NULL,0.00,NULL),(5,'TRX-20261206-0002','KUNCI-UJI-004',2,'2026-12-06 09:10:00',20000.00,0.00,20000.00,'tunai',25000.00,5000.00,'lunas',NULL,0.00,NULL),(9,'TRX-20261204-0001','faf66ea6-942b-4f0b-ab60-8169a568d0ee',11,'2026-12-04 14:56:39',68000.00,0.00,68000.00,'tunai',100000.00,32000.00,'lunas',NULL,0.00,NULL),(10,'TRX-20261204-0002','4eea8a8b-1ecd-47cf-b6c0-6dad28cb8d98',11,'2026-12-04 14:57:11',41000.00,0.00,41000.00,'qris',41000.00,0.00,'lunas','QR-20261204-001',0.00,NULL),(11,'TRX-20261204-0003','3cd2a2ab-1f1e-44c4-b5d5-8879a97df4fd',11,'2026-12-04 14:57:14',78000.00,0.00,78000.00,'transfer',78000.00,0.00,'lunas','TF-20261204-014',0.00,NULL),(12,'TRX-20261204-0004','4e4cf8f5-7431-4ea1-be59-5a5c98043c04',11,'2026-12-04 14:57:17',136000.00,6800.00,129200.00,'tunai',150000.00,20800.00,'lunas',NULL,0.00,NULL);
/*!40000 ALTER TABLE `transaksi` ENABLE KEYS */;
UNLOCK TABLES;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_unicode_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_AUTO_VALUE_ON_ZERO' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER trg_t3_cegah_ubah_transaksi_lunas
BEFORE UPDATE ON transaksi
FOR EACH ROW
BEGIN
    IF OLD.status = 'lunas' THEN
        IF NOT (
            NEW.status = 'diduga_duplikat'
            AND NEW.no_transaksi = OLD.no_transaksi
            AND COALESCE(NEW.kunci_idempoten, '') = COALESCE(OLD.kunci_idempoten, '')
            AND NEW.shift_id = OLD.shift_id
            AND NEW.waktu = OLD.waktu
            AND NEW.subtotal = OLD.subtotal
            AND NEW.diskon = OLD.diskon
            AND NEW.total = OLD.total
            AND NEW.metode = OLD.metode
            AND NEW.nominal_bayar = OLD.nominal_bayar
            AND NEW.kembalian = OLD.kembalian
        ) THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'Ditolak (T3): Transaksi lunas tidak boleh diubah, kecuali ditandai diduga_duplikat.';
        END IF;
    ELSEIF OLD.status = 'diduga_duplikat' THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Ditolak (T3): Transaksi berstatus diduga_duplikat tidak boleh diubah lagi.';
    END IF;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_unicode_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_AUTO_VALUE_ON_ZERO' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER trg_t3_cegah_hapus_transaksi_lunas
BEFORE DELETE ON transaksi
FOR EACH ROW
BEGIN
    IF OLD.status = 'lunas' THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Ditolak (T3): Transaksi berstatus lunas tidak boleh dihapus.';
    END IF;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Temporary table structure for view `v_barang_terlaris`
--

DROP TABLE IF EXISTS `v_barang_terlaris`;
/*!50001 DROP VIEW IF EXISTS `v_barang_terlaris`*/;
SET @saved_cs_client     = @@character_set_client;
SET character_set_client = utf8;
/*!50001 CREATE VIEW `v_barang_terlaris` AS SELECT
 1 AS `kode_barang`,
  1 AS `nama`,
  1 AS `jumlah_terjual`,
  1 AS `omzet` */;
SET character_set_client = @saved_cs_client;

--
-- Temporary table structure for view `v_laba_kotor`
--

DROP TABLE IF EXISTS `v_laba_kotor`;
/*!50001 DROP VIEW IF EXISTS `v_laba_kotor`*/;
SET @saved_cs_client     = @@character_set_client;
SET character_set_client = utf8;
/*!50001 CREATE VIEW `v_laba_kotor` AS SELECT
 1 AS `tanggal`,
  1 AS `jumlah_transaksi`,
  1 AS `subtotal`,
  1 AS `diskon`,
  1 AS `total_penjualan`,
  1 AS `hpp`,
  1 AS `laba_kotor` */;
SET character_set_client = @saved_cs_client;

--
-- Temporary table structure for view `v_laporan_penjualan_bulanan`
--

DROP TABLE IF EXISTS `v_laporan_penjualan_bulanan`;
/*!50001 DROP VIEW IF EXISTS `v_laporan_penjualan_bulanan`*/;
SET @saved_cs_client     = @@character_set_client;
SET character_set_client = utf8;
/*!50001 CREATE VIEW `v_laporan_penjualan_bulanan` AS SELECT
 1 AS `bulan`,
  1 AS `metode`,
  1 AS `jumlah_transaksi`,
  1 AS `total_penjualan` */;
SET character_set_client = @saved_cs_client;

--
-- Temporary table structure for view `v_laporan_penjualan_harian`
--

DROP TABLE IF EXISTS `v_laporan_penjualan_harian`;
/*!50001 DROP VIEW IF EXISTS `v_laporan_penjualan_harian`*/;
SET @saved_cs_client     = @@character_set_client;
SET character_set_client = utf8;
/*!50001 CREATE VIEW `v_laporan_penjualan_harian` AS SELECT
 1 AS `tanggal`,
  1 AS `metode`,
  1 AS `jumlah_transaksi`,
  1 AS `total_penjualan` */;
SET character_set_client = @saved_cs_client;

--
-- Temporary table structure for view `v_laporan_penjualan_mingguan`
--

DROP TABLE IF EXISTS `v_laporan_penjualan_mingguan`;
/*!50001 DROP VIEW IF EXISTS `v_laporan_penjualan_mingguan`*/;
SET @saved_cs_client     = @@character_set_client;
SET character_set_client = utf8;
/*!50001 CREATE VIEW `v_laporan_penjualan_mingguan` AS SELECT
 1 AS `tahun_minggu`,
  1 AS `awal_minggu`,
  1 AS `metode`,
  1 AS `jumlah_transaksi`,
  1 AS `total_penjualan` */;
SET character_set_client = @saved_cs_client;

--
-- Temporary table structure for view `v_stok_menipis`
--

DROP TABLE IF EXISTS `v_stok_menipis`;
/*!50001 DROP VIEW IF EXISTS `v_stok_menipis`*/;
SET @saved_cs_client     = @@character_set_client;
SET character_set_client = utf8;
/*!50001 CREATE VIEW `v_stok_menipis` AS SELECT
 1 AS `kode`,
  1 AS `nama`,
  1 AS `kategori`,
  1 AS `satuan`,
  1 AS `stok`,
  1 AS `stok_minimum`,
  1 AS `stok_rusak`,
  1 AS `kekurangan` */;
SET character_set_client = @saved_cs_client;

--
-- Temporary table structure for view `v_utang_pemasok`
--

DROP TABLE IF EXISTS `v_utang_pemasok`;
/*!50001 DROP VIEW IF EXISTS `v_utang_pemasok`*/;
SET @saved_cs_client     = @@character_set_client;
SET character_set_client = utf8;
/*!50001 CREATE VIEW `v_utang_pemasok` AS SELECT
 1 AS `penerimaan_id`,
  1 AS `no_faktur`,
  1 AS `pemasok_id`,
  1 AS `pemasok`,
  1 AS `tanggal`,
  1 AS `jatuh_tempo`,
  1 AS `status_bayar`,
  1 AS `total_pembelian`,
  1 AS `total_dibayar`,
  1 AS `sisa_utang` */;
SET character_set_client = @saved_cs_client;

--
-- Dumping events for database 'sinar_mart'
--

--
-- Dumping routines for database 'sinar_mart'
--
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_AUTO_VALUE_ON_ZERO' */ ;
/*!50003 DROP FUNCTION IF EXISTS `fn_hitung_diskon` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_unicode_ci */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` FUNCTION `fn_hitung_diskon`(p_subtotal DECIMAL(12,2)) RETURNS decimal(12,2)
    DETERMINISTIC
BEGIN
    IF p_subtotal > 100000 THEN
        RETURN ROUND(p_subtotal * 0.05, 2);
    END IF;
    RETURN 0.00;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_ZERO_IN_DATE,NO_ZERO_DATE,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_ajukan_retur` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = cp850 */ ;
/*!50003 SET character_set_results = cp850 */ ;
/*!50003 SET collation_connection  = cp850_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_ajukan_retur`(
  IN p_no_transaksi VARCHAR(50),
  IN p_kode VARCHAR(20),
  IN p_jumlah INT,
  IN p_alasan VARCHAR(255),
  IN p_tindakan ENUM('uang_kembali','tukar_barang'),
  IN p_layak_jual TINYINT(1),
  IN p_pengguna_id INT
)
BEGIN
  DECLARE v_trx_id INT DEFAULT NULL;
  DECLARE v_waktu DATETIME DEFAULT NULL;
  DECLARE v_sold INT DEFAULT 0;
  DECLARE v_returned INT DEFAULT 0;
  DECLARE v_prefix VARCHAR(20);
  DECLARE v_urut INT DEFAULT 0;
  DECLARE v_no VARCHAR(50);
  DECLARE v_peran VARCHAR(20);
  DECLARE v_aktif TINYINT(1);

  DECLARE EXIT HANDLER FOR SQLEXCEPTION
  BEGIN
    ROLLBACK;
    RESIGNAL;
  END;

  IF p_jumlah IS NULL OR p_jumlah <= 0 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Jumlah retur harus lebih dari 0.';
  END IF;
  IF p_alasan IS NULL OR TRIM(p_alasan) = '' THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Alasan retur wajib diisi.';
  END IF;
  IF p_tindakan IS NULL THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Tindakan retur wajib diisi.';
  END IF;

  SELECT peran, aktif INTO v_peran, v_aktif
  FROM pengguna WHERE id = p_pengguna_id;
  IF v_peran IS NULL OR v_aktif = 0 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Pengguna tidak valid atau tidak aktif.';
  END IF;

  SELECT id, waktu INTO v_trx_id, v_waktu
  FROM transaksi
  WHERE no_transaksi = p_no_transaksi AND status = 'lunas'
  LIMIT 1;

  IF v_trx_id IS NULL THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Transaksi tidak ditemukan atau tidak lunas.';
  END IF;

  IF DATEDIFF(CURDATE(), DATE(v_waktu)) > 2 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Retur melebihi batas 2 hari.';
  END IF;

  SELECT COALESCE(SUM(jumlah), 0) INTO v_sold
  FROM detail_transaksi
  WHERE transaksi_id = v_trx_id AND kode_barang = p_kode;

  IF v_sold = 0 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Barang tidak ada pada transaksi tersebut.';
  END IF;

  SELECT COALESCE(SUM(jumlah), 0) INTO v_returned
  FROM retur
  WHERE transaksi_id = v_trx_id AND kode_barang = p_kode AND status <> 'ditolak';

  IF p_jumlah > (v_sold - v_returned) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Jumlah retur melebihi sisa pembelian.';
  END IF;

  START TRANSACTION;

  SET v_prefix = CONCAT('RTR-', DATE_FORMAT(NOW(), '%Y%m%d'), '-');
  SELECT COALESCE(MAX(CAST(SUBSTRING_INDEX(no_retur, '-', -1) AS UNSIGNED)), 0) + 1
  INTO v_urut
  FROM retur
  WHERE no_retur LIKE CONCAT(v_prefix, '%')
  FOR UPDATE;

  SET v_no = CONCAT(v_prefix, LPAD(v_urut, 4, '0'));

  INSERT INTO retur (
    no_retur, transaksi_id, kode_barang, jumlah, alasan, tindakan,
    layak_jual, status, disetujui_oleh, waktu
  ) VALUES (
    v_no, v_trx_id, p_kode, p_jumlah, p_alasan, p_tindakan,
    COALESCE(p_layak_jual, 0), 'menunggu', NULL, NOW()
  );

  COMMIT;

  SELECT * FROM retur WHERE id = LAST_INSERT_ID();
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_ZERO_IN_DATE,NO_ZERO_DATE,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_ambil_outbox_belum_terkirim` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = cp850 */ ;
/*!50003 SET character_set_results = cp850 */ ;
/*!50003 SET collation_connection  = cp850_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_ambil_outbox_belum_terkirim`()
BEGIN
  SELECT o.*, t.no_transaksi, t.total
  FROM outbox_transaksi o
  JOIN transaksi t ON t.id = o.transaksi_id
  WHERE o.status IN ('pending','gagal')
  ORDER BY o.dibuat_pada, o.id;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_ZERO_IN_DATE,NO_ZERO_DATE,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_buat_pesanan` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = cp850 */ ;
/*!50003 SET character_set_results = cp850 */ ;
/*!50003 SET collation_connection  = cp850_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_buat_pesanan`(
  IN p_pemasok_id INT,
  IN p_items JSON,
  IN p_dibuat_oleh INT,
  IN p_catatan VARCHAR(255)
)
BEGIN
  DECLARE v_peran VARCHAR(20);
  DECLARE v_aktif TINYINT(1);
  DECLARE v_pemasok INT DEFAULT NULL;
  DECLARE v_n INT DEFAULT 0;
  DECLARE v_i INT DEFAULT 0;
  DECLARE v_kode VARCHAR(20);
  DECLARE v_jumlah INT;
  DECLARE v_harga DECIMAL(12,2);
  DECLARE v_prefix VARCHAR(20);
  DECLARE v_urut INT DEFAULT 0;
  DECLARE v_no VARCHAR(50);
  DECLARE v_id INT;

  DECLARE EXIT HANDLER FOR SQLEXCEPTION
  BEGIN
    ROLLBACK;
    RESIGNAL;
  END;

  SELECT peran, aktif INTO v_peran, v_aktif
  FROM pengguna WHERE id = p_dibuat_oleh;

  IF v_peran IS NULL OR v_aktif = 0 OR v_peran NOT IN ('admin_gudang','pemilik') THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'Hanya admin gudang/pemilik aktif yang dapat membuat pesanan.';
  END IF;

  SELECT id INTO v_pemasok FROM pemasok WHERE id = p_pemasok_id;
  IF v_pemasok IS NULL THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Pemasok tidak ditemukan.';
  END IF;

  IF p_items IS NULL OR JSON_LENGTH(p_items) = 0 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Daftar item pesanan tidak boleh kosong.';
  END IF;

  START TRANSACTION;

  SET v_prefix = CONCAT('PO-', DATE_FORMAT(NOW(), '%Y%m%d'), '-');
  SELECT COALESCE(MAX(CAST(SUBSTRING_INDEX(no_pesanan, '-', -1) AS UNSIGNED)), 0) + 1
  INTO v_urut
  FROM pesanan
  WHERE no_pesanan LIKE CONCAT(v_prefix, '%')
  FOR UPDATE;

  SET v_no = CONCAT(v_prefix, LPAD(v_urut, 4, '0'));

  INSERT INTO pesanan (no_pesanan, pemasok_id, tanggal, status, dibuat_oleh, catatan)
  VALUES (v_no, p_pemasok_id, CURDATE(), 'draft', p_dibuat_oleh, p_catatan);

  SET v_id = LAST_INSERT_ID();
  SET v_n = JSON_LENGTH(p_items);

  WHILE v_i < v_n DO
    SET v_kode = JSON_UNQUOTE(JSON_EXTRACT(p_items, CONCAT('$[', v_i, '].kode')));
    SET v_jumlah = CAST(JSON_UNQUOTE(JSON_EXTRACT(p_items, CONCAT('$[', v_i, '].jumlah'))) AS UNSIGNED);
    SET v_harga = CAST(JSON_UNQUOTE(JSON_EXTRACT(p_items, CONCAT('$[', v_i, '].harga_beli'))) AS DECIMAL(12,2));

    IF v_kode IS NULL OR v_kode = '' OR v_jumlah IS NULL OR v_jumlah <= 0 THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Item pesanan tidak valid.';
    END IF;

    IF v_harga IS NULL THEN
      SELECT harga_beli INTO v_harga FROM barang WHERE kode = v_kode;
    END IF;

    IF v_harga IS NULL THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Barang tidak ditemukan.';
    END IF;

    INSERT INTO detail_pesanan (pesanan_id, kode_barang, jumlah, harga_beli)
    VALUES (v_id, v_kode, v_jumlah, v_harga);

    SET v_i = v_i + 1;
  END WHILE;

  COMMIT;

  SELECT * FROM pesanan WHERE id = v_id;
  SELECT * FROM detail_pesanan WHERE pesanan_id = v_id;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_ZERO_IN_DATE,NO_ZERO_DATE,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_catat_pembayaran_pemasok` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = cp850 */ ;
/*!50003 SET character_set_results = cp850 */ ;
/*!50003 SET collation_connection  = cp850_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_catat_pembayaran_pemasok`(
  IN p_penerimaan_id INT,
  IN p_tanggal DATE,
  IN p_jumlah DECIMAL(12,2),
  IN p_metode ENUM('tunai','transfer'),
  IN p_pengguna_id INT,
  IN p_catatan VARCHAR(255)
)
BEGIN
  DECLARE v_peran VARCHAR(20);
  DECLARE v_aktif TINYINT(1);
  DECLARE v_penerimaan INT DEFAULT NULL;

  SELECT peran, aktif INTO v_peran, v_aktif
  FROM pengguna WHERE id = p_pengguna_id;

  IF v_peran IS NULL OR v_aktif = 0 OR v_peran NOT IN ('admin_gudang','pemilik') THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'Hanya admin gudang/pemilik aktif yang dapat mencatat pembayaran.';
  END IF;

  SELECT id INTO v_penerimaan FROM penerimaan WHERE id = p_penerimaan_id;
  IF v_penerimaan IS NULL THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Penerimaan tidak ditemukan.';
  END IF;

  IF p_jumlah IS NULL OR p_jumlah <= 0 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Jumlah pembayaran harus lebih dari 0.';
  END IF;
  IF p_metode IS NULL THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Metode pembayaran wajib diisi.';
  END IF;

  INSERT INTO pembayaran_pemasok (
    penerimaan_id, tanggal, jumlah, metode, catatan, dibuat_oleh
  ) VALUES (
    p_penerimaan_id, COALESCE(p_tanggal, CURDATE()), p_jumlah, p_metode, p_catatan, p_pengguna_id
  );

  SELECT * FROM pembayaran_pemasok WHERE id = LAST_INSERT_ID();
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_ZERO_IN_DATE,NO_ZERO_DATE,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_catat_penerimaan` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = cp850 */ ;
/*!50003 SET character_set_results = cp850 */ ;
/*!50003 SET collation_connection  = cp850_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_catat_penerimaan`(
  IN p_no_faktur VARCHAR(50),
  IN p_pemasok_id INT,
  IN p_items JSON,
  IN p_status_bayar ENUM('tunai','utang'),
  IN p_jatuh_tempo DATE,
  IN p_dibuat_oleh INT,
  IN p_pesanan_id INT
)
proc: BEGIN
  DECLARE v_peran VARCHAR(20);
  DECLARE v_aktif TINYINT(1);
  DECLARE v_pemasok INT DEFAULT NULL;
  DECLARE v_pesanan INT DEFAULT NULL;
  DECLARE v_n INT DEFAULT 0;
  DECLARE v_i INT DEFAULT 0;
  DECLARE v_kode VARCHAR(20);
  DECLARE v_faktur INT;
  DECLARE v_baik INT;
  DECLARE v_rusak INT;
  DECLARE v_harga DECIMAL(12,2);
  DECLARE v_catatan VARCHAR(255);
  DECLARE v_id INT;

  DECLARE EXIT HANDLER FOR SQLEXCEPTION
  BEGIN
    ROLLBACK;
    RESIGNAL;
  END;

  SELECT peran, aktif INTO v_peran, v_aktif
  FROM pengguna WHERE id = p_dibuat_oleh;

  IF v_peran IS NULL OR v_aktif = 0 OR v_peran NOT IN ('admin_gudang','pemilik') THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'Hanya admin gudang/pemilik aktif yang dapat mencatat penerimaan.';
  END IF;

  SELECT id INTO v_pemasok FROM pemasok WHERE id = p_pemasok_id;
  IF v_pemasok IS NULL THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Pemasok tidak ditemukan.';
  END IF;

  IF p_no_faktur IS NULL OR TRIM(p_no_faktur) = '' THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Nomor faktur wajib diisi.';
  END IF;
  IF p_status_bayar IS NULL THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Status bayar wajib diisi.';
  END IF;
  IF p_status_bayar = 'utang' AND p_jatuh_tempo IS NULL THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Jatuh tempo wajib diisi untuk pembelian utang.';
  END IF;
  IF p_items IS NULL OR JSON_LENGTH(p_items) = 0 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Rincian penerimaan tidak boleh kosong.';
  END IF;

  IF p_pesanan_id IS NOT NULL THEN
    SELECT id INTO v_pesanan FROM pesanan
    WHERE id = p_pesanan_id AND pemasok_id = p_pemasok_id;
    IF v_pesanan IS NULL THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Pesanan tidak ditemukan untuk pemasok tersebut.';
    END IF;
  END IF;

  START TRANSACTION;

  INSERT INTO penerimaan (
    no_faktur, pemasok_id, tanggal, status_verifikasi, status_bayar,
    jatuh_tempo, dibuat_oleh, pesanan_id
  ) VALUES (
    p_no_faktur, p_pemasok_id, CURDATE(), 'menunggu', p_status_bayar,
    p_jatuh_tempo, p_dibuat_oleh, p_pesanan_id
  );

  SET v_id = LAST_INSERT_ID();
  SET v_n = JSON_LENGTH(p_items);
  SET v_i = 0;

  WHILE v_i < v_n DO
    SET v_kode = JSON_UNQUOTE(JSON_EXTRACT(p_items, CONCAT('$[', v_i, '].kode')));
    SET v_faktur = CAST(JSON_UNQUOTE(JSON_EXTRACT(p_items, CONCAT('$[', v_i, '].jumlah_faktur'))) AS UNSIGNED);
    SET v_baik = CAST(JSON_UNQUOTE(JSON_EXTRACT(p_items, CONCAT('$[', v_i, '].jumlah_baik'))) AS UNSIGNED);
    SET v_rusak = CAST(COALESCE(JSON_UNQUOTE(JSON_EXTRACT(p_items, CONCAT('$[', v_i, '].jumlah_rusak'))), '0') AS UNSIGNED);
    SET v_harga = CAST(JSON_UNQUOTE(JSON_EXTRACT(p_items, CONCAT('$[', v_i, '].harga_beli'))) AS DECIMAL(12,2));
    SET v_catatan = JSON_UNQUOTE(JSON_EXTRACT(p_items, CONCAT('$[', v_i, '].catatan')));

    IF v_kode IS NULL OR v_kode = '' OR v_faktur IS NULL OR v_faktur <= 0
       OR v_baik IS NULL OR v_rusak IS NULL OR v_baik + v_rusak <> v_faktur THEN
      SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Item penerimaan tidak valid: jumlah baik + rusak harus sama dengan jumlah faktur.';
    END IF;

    IF NOT EXISTS (SELECT 1 FROM barang WHERE kode = v_kode) THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Barang pada rincian penerimaan tidak ditemukan.';
    END IF;

    
    IF v_harga IS NULL OR v_harga <= 0 THEN
      SELECT harga_beli INTO v_harga FROM barang WHERE kode = v_kode;
    END IF;
    IF v_harga IS NULL OR v_harga < 0 THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Harga beli rincian penerimaan tidak valid.';
    END IF;

    INSERT INTO detail_penerimaan (
      penerimaan_id, kode_barang, jumlah_faktur, jumlah_baik, jumlah_rusak, catatan, harga_beli
    ) VALUES (
      v_id, v_kode, v_faktur, v_baik, v_rusak, NULLIF(TRIM(v_catatan), ''), v_harga
    );

    SET v_i = v_i + 1;
  END WHILE;

  COMMIT;

  SELECT * FROM penerimaan WHERE id = v_id;
  SELECT * FROM detail_penerimaan WHERE penerimaan_id = v_id;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_ZERO_IN_DATE,NO_ZERO_DATE,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_kirim_pesanan` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = cp850 */ ;
/*!50003 SET character_set_results = cp850 */ ;
/*!50003 SET collation_connection  = cp850_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_kirim_pesanan`(
  IN p_pesanan_id INT,
  IN p_pengguna_id INT
)
BEGIN
  DECLARE v_peran VARCHAR(20);
  DECLARE v_aktif TINYINT(1);

  SELECT peran, aktif INTO v_peran, v_aktif
  FROM pengguna WHERE id = p_pengguna_id;

  IF v_peran IS NULL OR v_aktif = 0 OR v_peran NOT IN ('admin_gudang','pemilik') THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'Hanya admin gudang/pemilik aktif yang dapat mengirim pesanan.';
  END IF;

  UPDATE pesanan SET status = 'dikirim'
  WHERE id = p_pesanan_id AND status = 'draft';

  IF ROW_COUNT() = 0 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Pesanan tidak ditemukan atau sudah dikirim.';
  END IF;

  SELECT * FROM pesanan WHERE id = p_pesanan_id;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_ZERO_IN_DATE,NO_ZERO_DATE,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_putuskan_barang_rusak` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = cp850 */ ;
/*!50003 SET character_set_results = cp850 */ ;
/*!50003 SET collation_connection  = cp850_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_putuskan_barang_rusak`(
  IN p_detail_id INT,
  IN p_pengguna_id INT,
  IN p_keputusan ENUM('dikembalikan','dibuang','dijual_murah')
)
BEGIN
  DECLARE v_peran VARCHAR(20);
  DECLARE v_aktif TINYINT(1);
  DECLARE v_kode VARCHAR(20);
  DECLARE v_rusak INT;
  DECLARE v_keputusan_lama VARCHAR(20);
  DECLARE v_status_verif VARCHAR(20);

  DECLARE EXIT HANDLER FOR SQLEXCEPTION
  BEGIN
    ROLLBACK;
    RESIGNAL;
  END;

  SELECT peran, aktif INTO v_peran, v_aktif
  FROM pengguna WHERE id = p_pengguna_id;

  IF v_peran IS NULL OR v_aktif = 0 OR v_peran <> 'pemilik' THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'Akses ditolak: hanya pemilik aktif yang dapat memutuskan nasib barang rusak.';
  END IF;

  IF p_keputusan IS NULL THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Keputusan wajib diisi.';
  END IF;

  START TRANSACTION;

  SELECT dp.kode_barang, dp.jumlah_rusak, dp.keputusan_rusak, p.status_verifikasi
  INTO v_kode, v_rusak, v_keputusan_lama, v_status_verif
  FROM detail_penerimaan dp
  JOIN penerimaan p ON p.id = dp.penerimaan_id
  WHERE dp.id = p_detail_id
  FOR UPDATE;

  IF v_kode IS NULL THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Rincian penerimaan tidak ditemukan.';
  END IF;
  IF v_status_verif <> 'disetujui' THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Penerimaan belum disetujui.';
  END IF;
  IF v_keputusan_lama <> 'belum' THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Keputusan barang rusak sudah ditetapkan.';
  END IF;

  
  IF p_keputusan IN ('dikembalikan','dibuang') THEN
    UPDATE barang
    SET stok_rusak = GREATEST(stok_rusak - v_rusak, 0)
    WHERE kode = v_kode;
  END IF;

  UPDATE detail_penerimaan
  SET keputusan_rusak = p_keputusan
  WHERE id = p_detail_id;

  INSERT INTO jejak_perubahan (
    waktu, pengguna_id, tabel, aksi, nilai_lama, nilai_baru, alasan
  ) VALUES (
    NOW(), p_pengguna_id, 'detail_penerimaan', 'PUTUSKAN_BARANG_RUSAK',
    CONCAT('detail_id=', p_detail_id, '; kode=', v_kode, '; jumlah_rusak=', v_rusak, '; keputusan=belum'),
    CONCAT('detail_id=', p_detail_id, '; kode=', v_kode, '; keputusan=', p_keputusan),
    'Keputusan pemilik atas barang rusak'
  );

  COMMIT;

  SELECT dp.*, b.stok, b.stok_rusak
  FROM detail_penerimaan dp
  JOIN barang b ON b.kode = dp.kode_barang
  WHERE dp.id = p_detail_id;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_ZERO_IN_DATE,NO_ZERO_DATE,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_setujui_harga_khusus` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = cp850 */ ;
/*!50003 SET character_set_results = cp850 */ ;
/*!50003 SET collation_connection  = cp850_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_setujui_harga_khusus`(
  IN p_kode VARCHAR(20),
  IN p_harga DECIMAL(12,2),
  IN p_pengguna_id INT,
  IN p_alasan VARCHAR(255)
)
BEGIN
  DECLARE v_peran VARCHAR(20);
  DECLARE v_aktif TINYINT(1);
  DECLARE v_harga_beli DECIMAL(12,2);

  SELECT peran, aktif INTO v_peran, v_aktif
  FROM pengguna WHERE id = p_pengguna_id;

  IF v_peran IS NULL OR v_aktif = 0 OR v_peran <> 'pemilik' THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'Akses ditolak: hanya pemilik aktif yang dapat menyetujui harga khusus.';
  END IF;

  SELECT harga_beli INTO v_harga_beli FROM barang WHERE kode = p_kode;
  IF v_harga_beli IS NULL THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Barang tidak ditemukan.';
  END IF;

  IF p_harga IS NULL OR p_harga < 0 OR p_harga >= v_harga_beli THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'Harga khusus harus lebih rendah dari harga beli.';
  END IF;

  IF p_alasan IS NULL OR TRIM(p_alasan) = '' THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Alasan persetujuan wajib diisi.';
  END IF;

  START TRANSACTION;
  UPDATE harga_khusus SET aktif = 0 WHERE kode_barang = p_kode AND aktif = 1;
  INSERT INTO harga_khusus (kode_barang, harga_jual, disetujui_oleh, alasan, aktif)
  VALUES (p_kode, p_harga, p_pengguna_id, p_alasan, 1);
  COMMIT;

  SELECT * FROM harga_khusus WHERE id = LAST_INSERT_ID();
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_ZERO_IN_DATE,NO_ZERO_DATE,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_setujui_retur` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = cp850 */ ;
/*!50003 SET character_set_results = cp850 */ ;
/*!50003 SET collation_connection  = cp850_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_setujui_retur`(
  IN p_retur_id INT,
  IN p_pengguna_id INT,
  IN p_setuju TINYINT(1)
)
BEGIN
  DECLARE v_peran VARCHAR(20);
  DECLARE v_aktif TINYINT(1);
  DECLARE v_status ENUM('menunggu','disetujui','ditolak');

  DECLARE EXIT HANDLER FOR SQLEXCEPTION
  BEGIN
    ROLLBACK;
    RESIGNAL;
  END;

  IF p_setuju IS NULL OR p_setuju NOT IN (0,1) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Nilai persetujuan harus 0 atau 1.';
  END IF;

  SELECT peran, aktif INTO v_peran, v_aktif
  FROM pengguna WHERE id = p_pengguna_id;

  IF v_peran IS NULL OR v_aktif = 0 OR v_peran <> 'pemilik' THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'Akses ditolak: hanya pemilik aktif yang dapat menyetujui retur.';
  END IF;

  START TRANSACTION;

  SELECT status INTO v_status FROM retur WHERE id = p_retur_id FOR UPDATE;
  IF v_status IS NULL THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Retur tidak ditemukan.';
  END IF;
  IF v_status <> 'menunggu' THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Retur sudah diproses sebelumnya.';
  END IF;

  UPDATE retur
  SET status = IF(p_setuju = 1, 'disetujui', 'ditolak'),
      disetujui_oleh = p_pengguna_id
  WHERE id = p_retur_id;

  COMMIT;

  SELECT * FROM retur WHERE id = p_retur_id;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_ZERO_IN_DATE,NO_ZERO_DATE,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_set_status_barang` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = cp850 */ ;
/*!50003 SET character_set_results = cp850 */ ;
/*!50003 SET collation_connection  = cp850_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_set_status_barang`(
  IN p_kode VARCHAR(20),
  IN p_aktif TINYINT(1),
  IN p_pengguna_id INT
)
BEGIN
  DECLARE v_peran VARCHAR(20);
  DECLARE v_pengguna_aktif TINYINT(1);
  DECLARE v_lama TINYINT(1);

  SELECT peran, aktif INTO v_peran, v_pengguna_aktif
  FROM pengguna WHERE id = p_pengguna_id;

  IF v_peran IS NULL OR v_pengguna_aktif = 0 OR v_peran NOT IN ('admin_gudang','pemilik') THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'Hanya admin gudang/pemilik aktif yang dapat mengubah status barang.';
  END IF;

  IF p_aktif IS NULL OR p_aktif NOT IN (0,1) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Status aktif harus 0 atau 1.';
  END IF;

  SELECT aktif INTO v_lama FROM barang WHERE kode = p_kode;
  IF v_lama IS NULL THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Barang tidak ditemukan.';
  END IF;

  UPDATE barang SET aktif = p_aktif WHERE kode = p_kode;

  INSERT INTO jejak_perubahan (
    waktu, pengguna_id, tabel, aksi, nilai_lama, nilai_baru, alasan
  ) VALUES (
    NOW(), p_pengguna_id, 'barang',
    IF(p_aktif = 1, 'AKTIFKAN_BARANG', 'NONAKTIFKAN_BARANG'),
    CONCAT('kode=', p_kode, '; aktif=', v_lama),
    CONCAT('kode=', p_kode, '; aktif=', p_aktif),
    IF(p_aktif = 1, 'Barang diaktifkan kembali', 'Barang dinonaktifkan')
  );

  SELECT kode, nama, aktif FROM barang WHERE kode = p_kode;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_AUTO_VALUE_ON_ZERO' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_simpan_transaksi` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_unicode_ci */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_simpan_transaksi`(
    IN p_kunci VARCHAR(100),
    IN p_shift_id INT,
    IN p_kode_barang VARCHAR(20),
    IN p_jumlah INT,
    IN p_nominal_bayar DECIMAL(12,2),
    IN p_waktu DATETIME
)
proc_main: BEGIN
    DECLARE v_existing_id INT DEFAULT NULL;
    DECLARE v_shift_ada INT DEFAULT 0;
    DECLARE v_waktu_tutup DATETIME DEFAULT NULL;
    DECLARE v_terkunci TINYINT(1) DEFAULT 0;
    DECLARE v_harga_jual DECIMAL(12,2) DEFAULT NULL;
    DECLARE v_harga_beli DECIMAL(12,2) DEFAULT NULL;
    DECLARE v_aktif TINYINT(1) DEFAULT 0;
    DECLARE v_subtotal DECIMAL(12,2);
    DECLARE v_diskon DECIMAL(12,2);
    DECLARE v_total DECIMAL(12,2);
    DECLARE v_kembalian DECIMAL(12,2);
    DECLARE v_prefix VARCHAR(20);
    DECLARE v_urut INT DEFAULT 0;
    DECLARE v_no_transaksi VARCHAR(50);
    DECLARE v_transaksi_id INT;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    
    IF p_kunci IS NOT NULL AND TRIM(p_kunci) <> '' THEN
        SELECT id INTO v_existing_id
        FROM transaksi
        WHERE kunci_idempoten = p_kunci
        LIMIT 1;

        IF v_existing_id IS NOT NULL THEN
            SELECT * FROM transaksi WHERE id = v_existing_id;
            LEAVE proc_main;
        END IF;
    END IF;

    IF p_jumlah IS NULL OR p_jumlah <= 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Jumlah barang harus lebih dari 0.';
    END IF;

    START TRANSACTION;

    
    SELECT COUNT(*), MAX(waktu_tutup), MAX(terkunci)
    INTO v_shift_ada, v_waktu_tutup, v_terkunci
    FROM shift
    WHERE id = p_shift_id
    FOR UPDATE;

    IF v_shift_ada = 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Shift tidak ditemukan.';
    END IF;

    IF v_waktu_tutup IS NOT NULL OR v_terkunci = 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Transaksi ditolak: shift sudah ditutup/terkunci.';
    END IF;

    
    SELECT harga_jual, harga_beli, aktif
    INTO v_harga_jual, v_harga_beli, v_aktif
    FROM barang
    WHERE kode = p_kode_barang
    FOR UPDATE;

    IF v_harga_jual IS NULL OR v_aktif = 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Barang tidak ditemukan atau tidak aktif.';
    END IF;

    
    SET v_subtotal = v_harga_jual * p_jumlah;
    SET v_diskon = fn_hitung_diskon(v_subtotal);
    SET v_total = v_subtotal - v_diskon;

    IF p_nominal_bayar < v_total THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Transaksi ditolak: pembayaran tunai kurang dari total belanja.';
    END IF;

    SET v_kembalian = p_nominal_bayar - v_total;

    
    SET v_prefix = CONCAT('TRX-', DATE_FORMAT(p_waktu, '%Y%m%d'), '-');
    SELECT COALESCE(MAX(CAST(SUBSTRING_INDEX(no_transaksi, '-', -1) AS UNSIGNED)), 0) + 1
    INTO v_urut
    FROM transaksi
    WHERE no_transaksi LIKE CONCAT(v_prefix, '%')
    FOR UPDATE;

    SET v_no_transaksi = CONCAT(v_prefix, LPAD(v_urut, 4, '0'));

    
    INSERT INTO transaksi (
        no_transaksi,
        kunci_idempoten,
        shift_id,
        waktu,
        subtotal,
        diskon,
        total,
        metode,
        nominal_bayar,
        kembalian,
        status
    ) VALUES (
        v_no_transaksi,
        NULLIF(TRIM(p_kunci), ''),
        p_shift_id,
        p_waktu,
        v_subtotal,
        v_diskon,
        v_total,
        'tunai',
        p_nominal_bayar,
        v_kembalian,
        'lunas'
    );

    SET v_transaksi_id = LAST_INSERT_ID();

    
    INSERT INTO detail_transaksi (
        transaksi_id,
        kode_barang,
        jumlah,
        harga_satuan,
        harga_beli
    ) VALUES (
        v_transaksi_id,
        p_kode_barang,
        p_jumlah,
        v_harga_jual,
        v_harga_beli
    );

    COMMIT;

    SELECT * FROM transaksi WHERE id = v_transaksi_id;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_ZERO_IN_DATE,NO_ZERO_DATE,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_simpan_transaksi_multi` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = cp850 */ ;
/*!50003 SET character_set_results = cp850 */ ;
/*!50003 SET collation_connection  = cp850_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_simpan_transaksi_multi`(
  IN p_kunci VARCHAR(100),
  IN p_shift_id INT,
  IN p_items JSON,
  IN p_nominal_bayar DECIMAL(12,2),
  IN p_metode ENUM('tunai','qris','transfer'),
  IN p_bukti_bayar VARCHAR(255),
  IN p_diskon_manual DECIMAL(12,2),
  IN p_diskon_oleh INT,
  IN p_offline TINYINT(1),
  IN p_waktu DATETIME
)
proc: BEGIN
  DECLARE v_existing_id INT DEFAULT NULL;
  DECLARE v_shift_ada INT DEFAULT 0;
  DECLARE v_waktu_tutup DATETIME DEFAULT NULL;
  DECLARE v_terkunci TINYINT(1) DEFAULT 0;
  DECLARE v_n INT DEFAULT 0;
  DECLARE v_i INT DEFAULT 0;
  DECLARE v_kode VARCHAR(20);
  DECLARE v_jumlah INT;
  DECLARE v_harga_jual DECIMAL(12,2);
  DECLARE v_harga_khusus DECIMAL(12,2);
  DECLARE v_harga_beli DECIMAL(12,2);
  DECLARE v_aktif TINYINT(1);
  DECLARE v_subtotal DECIMAL(12,2) DEFAULT 0;
  DECLARE v_diskon_auto DECIMAL(12,2) DEFAULT 0;
  DECLARE v_diskon_manual DECIMAL(12,2) DEFAULT 0;
  DECLARE v_diskon_total DECIMAL(12,2) DEFAULT 0;
  DECLARE v_total DECIMAL(12,2);
  DECLARE v_kembalian DECIMAL(12,2);
  DECLARE v_prefix VARCHAR(20);
  DECLARE v_urut INT DEFAULT 0;
  DECLARE v_no VARCHAR(50);
  DECLARE v_trx_id INT;
  DECLARE v_peran VARCHAR(20);
  DECLARE v_aktif_pengguna TINYINT(1);
  DECLARE v_payload LONGTEXT;

  DECLARE EXIT HANDLER FOR SQLEXCEPTION
  BEGIN
    ROLLBACK;
    RESIGNAL;
  END;

  IF p_kunci IS NULL OR TRIM(p_kunci) = '' THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Kunci idempoten wajib diisi.';
  END IF;
  IF p_items IS NULL OR JSON_LENGTH(p_items) = 0 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Daftar item tidak boleh kosong.';
  END IF;
  IF p_metode IS NULL THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Metode pembayaran wajib diisi.';
  END IF;
  IF p_nominal_bayar IS NULL THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Nominal pembayaran wajib diisi.';
  END IF;
  IF p_waktu IS NULL THEN SET p_waktu = NOW(); END IF;

  
  SELECT id INTO v_existing_id
  FROM transaksi WHERE kunci_idempoten = p_kunci LIMIT 1;

  IF v_existing_id IS NOT NULL THEN
    SELECT * FROM transaksi WHERE id = v_existing_id;
    SELECT * FROM detail_transaksi WHERE transaksi_id = v_existing_id;
    LEAVE proc;
  END IF;

  START TRANSACTION;

  SELECT COUNT(*), MAX(waktu_tutup), MAX(terkunci)
  INTO v_shift_ada, v_waktu_tutup, v_terkunci
  FROM shift WHERE id = p_shift_id FOR UPDATE;

  IF v_shift_ada = 0 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Shift tidak ditemukan.';
  END IF;
  IF v_waktu_tutup IS NOT NULL OR v_terkunci = 1 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Transaksi ditolak: shift sudah ditutup/terkunci.';
  END IF;

  DROP TEMPORARY TABLE IF EXISTS tmp_items;
  CREATE TEMPORARY TABLE tmp_items (
    kode VARCHAR(20) NOT NULL,
    jumlah INT NOT NULL,
    harga_satuan DECIMAL(12,2) NOT NULL,
    harga_beli DECIMAL(12,2) NOT NULL,
    PRIMARY KEY (kode)
  );

  SET v_n = JSON_LENGTH(p_items);
  SET v_i = 0;

  WHILE v_i < v_n DO
    SET v_kode = JSON_UNQUOTE(JSON_EXTRACT(p_items, CONCAT('$[', v_i, '].kode')));
    SET v_jumlah = CAST(JSON_UNQUOTE(JSON_EXTRACT(p_items, CONCAT('$[', v_i, '].jumlah'))) AS UNSIGNED);

    IF v_kode IS NULL OR v_kode = '' OR v_jumlah IS NULL OR v_jumlah <= 0 THEN
      SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Item tidak valid: kode dan jumlah wajib benar.';
    END IF;

    SELECT harga_jual, harga_beli, aktif
    INTO v_harga_jual, v_harga_beli, v_aktif
    FROM barang WHERE kode = v_kode FOR UPDATE;

    IF v_harga_jual IS NULL OR v_aktif = 0 THEN
      SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Barang tidak ditemukan atau tidak aktif.';
    END IF;

    SET v_harga_khusus = NULL;
    SELECT harga_jual INTO v_harga_khusus
    FROM harga_khusus
    WHERE kode_barang = v_kode AND aktif = 1
    ORDER BY waktu DESC, id DESC LIMIT 1;

    IF v_harga_khusus IS NOT NULL THEN
      SET v_harga_jual = v_harga_khusus;
    END IF;

    INSERT INTO tmp_items (kode, jumlah, harga_satuan, harga_beli)
    VALUES (v_kode, v_jumlah, v_harga_jual, v_harga_beli)
    ON DUPLICATE KEY UPDATE
      jumlah = jumlah + VALUES(jumlah),
      harga_satuan = VALUES(harga_satuan),
      harga_beli = VALUES(harga_beli);

    SET v_subtotal = v_subtotal + (v_harga_jual * v_jumlah);
    SET v_i = v_i + 1;
  END WHILE;

  SET v_diskon_auto = fn_hitung_diskon(v_subtotal);
  SET v_diskon_manual = COALESCE(p_diskon_manual, 0);

  IF v_diskon_manual < 0 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Diskon manual tidak boleh negatif.';
  END IF;

  IF v_diskon_manual > 0 THEN
    SELECT peran, aktif INTO v_peran, v_aktif_pengguna
    FROM pengguna WHERE id = p_diskon_oleh;

    IF v_peran IS NULL OR v_aktif_pengguna = 0 OR v_peran <> 'pemilik' THEN
      SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Diskon manual hanya boleh disetujui pemilik aktif.';
    END IF;
  END IF;

  SET v_diskon_total = v_diskon_auto + v_diskon_manual;
  IF v_diskon_total > v_subtotal THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Diskon melebihi subtotal.';
  END IF;

  SET v_total = v_subtotal - v_diskon_total;

  IF p_metode <> 'tunai' THEN
    IF p_bukti_bayar IS NULL OR TRIM(p_bukti_bayar) = '' THEN
      SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Bukti pembayaran wajib diisi untuk QRIS/transfer.';
    END IF;
    IF p_nominal_bayar < v_total THEN
      SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Nominal pembayaran kurang dari total.';
    END IF;
    SET v_kembalian = 0;
  ELSE
    IF p_nominal_bayar < v_total THEN
      SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Pembayaran tunai kurang dari total belanja.';
    END IF;
    SET v_kembalian = p_nominal_bayar - v_total;
  END IF;

  SET v_prefix = CONCAT('TRX-', DATE_FORMAT(p_waktu, '%Y%m%d'), '-');
  SELECT COALESCE(MAX(CAST(SUBSTRING_INDEX(no_transaksi, '-', -1) AS UNSIGNED)), 0) + 1
  INTO v_urut
  FROM transaksi
  WHERE no_transaksi LIKE CONCAT(v_prefix, '%')
  FOR UPDATE;

  SET v_no = CONCAT(v_prefix, LPAD(v_urut, 4, '0'));

  INSERT INTO transaksi (
    no_transaksi, kunci_idempoten, shift_id, waktu, subtotal, diskon, total,
    metode, nominal_bayar, kembalian, status, bukti_bayar, diskon_manual, diskon_oleh
  ) VALUES (
    v_no, p_kunci, p_shift_id, p_waktu, v_subtotal, v_diskon_total, v_total,
    p_metode, p_nominal_bayar, v_kembalian, 'lunas',
    NULLIF(TRIM(p_bukti_bayar), ''), v_diskon_manual, NULLIF(p_diskon_oleh, 0)
  );

  SET v_trx_id = LAST_INSERT_ID();

  INSERT INTO detail_transaksi (transaksi_id, kode_barang, jumlah, harga_satuan, harga_beli)
  SELECT v_trx_id, kode, jumlah, harga_satuan, harga_beli FROM tmp_items;

  IF COALESCE(p_offline, 0) = 1 THEN
    SET v_payload = JSON_OBJECT(
      'kunci', p_kunci,
      'shift_id', p_shift_id,
      'metode', p_metode,
      'nominal_bayar', p_nominal_bayar,
      'items', p_items,
      'waktu', p_waktu
    );
    INSERT INTO outbox_transaksi (transaksi_id, kunci_idempoten, payload, status)
    VALUES (v_trx_id, p_kunci, v_payload, 'pending');
  END IF;

  COMMIT;

  SELECT * FROM transaksi WHERE id = v_trx_id;
  SELECT * FROM detail_transaksi WHERE transaksi_id = v_trx_id;
  DROP TEMPORARY TABLE IF EXISTS tmp_items;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_ZERO_IN_DATE,NO_ZERO_DATE,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_tandai_outbox_gagal` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = cp850 */ ;
/*!50003 SET character_set_results = cp850 */ ;
/*!50003 SET collation_connection  = cp850_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_tandai_outbox_gagal`(
  IN p_kunci VARCHAR(100),
  IN p_pesan VARCHAR(255)
)
BEGIN
  UPDATE outbox_transaksi
  SET status = 'gagal',
      percobaan = percobaan + 1,
      pesan_error = p_pesan
  WHERE kunci_idempoten = p_kunci;

  SELECT ROW_COUNT() AS jumlah_diperbarui;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_ZERO_IN_DATE,NO_ZERO_DATE,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_tandai_outbox_terkirim` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = cp850 */ ;
/*!50003 SET character_set_results = cp850 */ ;
/*!50003 SET collation_connection  = cp850_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_tandai_outbox_terkirim`(
  IN p_kunci VARCHAR(100)
)
BEGIN
  
  DELETE FROM outbox_transaksi WHERE kunci_idempoten = p_kunci;
  SELECT ROW_COUNT() AS jumlah_dihapus;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_AUTO_VALUE_ON_ZERO' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_tutup_shift` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_unicode_ci */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_tutup_shift`(
    IN p_shift_id INT,
    IN p_uang_fisik DECIMAL(12,2),
    IN p_waktu_tutup DATETIME
)
BEGIN
    DECLARE v_modal_awal DECIMAL(12,2);
    DECLARE v_waktu_tutup DATETIME;
    DECLARE v_terkunci TINYINT(1);
    DECLARE v_total_tunai DECIMAL(12,2) DEFAULT 0.00;
    DECLARE v_uang_seharusnya DECIMAL(12,2);
    DECLARE v_selisih DECIMAL(12,2);

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    IF p_uang_fisik IS NULL OR p_uang_fisik < 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Uang fisik tidak valid.';
    END IF;

    START TRANSACTION;

    SELECT modal_awal, waktu_tutup, terkunci
    INTO v_modal_awal, v_waktu_tutup, v_terkunci
    FROM shift
    WHERE id = p_shift_id
    FOR UPDATE;

    IF v_modal_awal IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Shift tidak ditemukan.';
    END IF;

    IF v_waktu_tutup IS NOT NULL OR v_terkunci = 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Shift sudah ditutup sebelumnya.';
    END IF;

    SELECT COALESCE(SUM(total), 0.00)
    INTO v_total_tunai
    FROM transaksi
    WHERE shift_id = p_shift_id
      AND status = 'lunas'
      AND metode = 'tunai';

    SET v_uang_seharusnya = v_modal_awal + v_total_tunai;
    SET v_selisih = p_uang_fisik - v_uang_seharusnya;

    UPDATE shift
    SET waktu_tutup = COALESCE(p_waktu_tutup, NOW()),
        uang_fisik = p_uang_fisik,
        selisih = v_selisih,
        terkunci = 1
    WHERE id = p_shift_id;

    COMMIT;

    SELECT
        id AS shift_id,
        kasir_id,
        waktu_buka,
        waktu_tutup,
        modal_awal,
        v_total_tunai AS penjualan_tunai_lunas,
        v_uang_seharusnya AS uang_seharusnya,
        uang_fisik,
        selisih,
        terkunci,
        catatan_klarifikasi
    FROM shift
    WHERE id = p_shift_id;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_ZERO_IN_DATE,NO_ZERO_DATE,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_tutup_shift_v2` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = cp850 */ ;
/*!50003 SET character_set_results = cp850 */ ;
/*!50003 SET collation_connection  = cp850_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_tutup_shift_v2`(
  IN p_shift_id INT,
  IN p_uang_fisik DECIMAL(12,2),
  IN p_waktu_tutup DATETIME,
  IN p_catatan TEXT
)
BEGIN
  DECLARE v_modal_awal DECIMAL(12,2);
  DECLARE v_waktu_tutup DATETIME;
  DECLARE v_terkunci TINYINT(1);
  DECLARE v_total_tunai DECIMAL(12,2) DEFAULT 0;
  DECLARE v_total_qris DECIMAL(12,2) DEFAULT 0;
  DECLARE v_total_transfer DECIMAL(12,2) DEFAULT 0;
  DECLARE v_jumlah_trx INT DEFAULT 0;
  DECLARE v_pending INT DEFAULT 0;
  DECLARE v_uang_seharusnya DECIMAL(12,2);
  DECLARE v_selisih DECIMAL(12,2);

  DECLARE EXIT HANDLER FOR SQLEXCEPTION
  BEGIN
    ROLLBACK;
    RESIGNAL;
  END;

  IF p_uang_fisik IS NULL OR p_uang_fisik < 0 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Uang fisik tidak valid.';
  END IF;

  START TRANSACTION;

  SELECT modal_awal, waktu_tutup, terkunci
  INTO v_modal_awal, v_waktu_tutup, v_terkunci
  FROM shift WHERE id = p_shift_id FOR UPDATE;

  IF v_modal_awal IS NULL THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Shift tidak ditemukan.';
  END IF;
  IF v_waktu_tutup IS NOT NULL OR v_terkunci = 1 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Shift sudah ditutup sebelumnya.';
  END IF;

  SELECT
    COALESCE(SUM(CASE WHEN metode = 'tunai' THEN total ELSE 0 END), 0),
    COALESCE(SUM(CASE WHEN metode = 'qris' THEN total ELSE 0 END), 0),
    COALESCE(SUM(CASE WHEN metode = 'transfer' THEN total ELSE 0 END), 0),
    COUNT(*)
  INTO v_total_tunai, v_total_qris, v_total_transfer, v_jumlah_trx
  FROM transaksi
  WHERE shift_id = p_shift_id AND status = 'lunas';

  SELECT COUNT(*) INTO v_pending
  FROM outbox_transaksi o
  JOIN transaksi t ON t.id = o.transaksi_id
  WHERE t.shift_id = p_shift_id AND o.status IN ('pending','gagal');

  IF v_pending > 0 THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'Masih ada transaksi pending sync. Sinkronkan dulu sebelum tutup shift.';
  END IF;

  SET v_uang_seharusnya = v_modal_awal + v_total_tunai;
  SET v_selisih = p_uang_fisik - v_uang_seharusnya;

  IF v_selisih <> 0 AND (p_catatan IS NULL OR TRIM(p_catatan) = '') THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'Catatan klarifikasi wajib diisi jika selisih tidak nol.';
  END IF;

  UPDATE shift
  SET waktu_tutup = COALESCE(p_waktu_tutup, NOW()),
      uang_fisik = p_uang_fisik,
      selisih = v_selisih,
      terkunci = 1,
      catatan_klarifikasi = p_catatan
  WHERE id = p_shift_id;

  COMMIT;

  SELECT
    id AS shift_id,
    kasir_id,
    waktu_buka,
    waktu_tutup,
    modal_awal,
    v_total_tunai AS penjualan_tunai,
    v_total_qris AS penjualan_qris,
    v_total_transfer AS penjualan_transfer,
    v_jumlah_trx AS jumlah_transaksi,
    v_uang_seharusnya AS uang_seharusnya,
    uang_fisik,
    selisih,
    terkunci,
    catatan_klarifikasi
  FROM shift
  WHERE id = p_shift_id;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_ZERO_IN_DATE,NO_ZERO_DATE,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_verifikasi_penerimaan` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = cp850 */ ;
/*!50003 SET character_set_results = cp850 */ ;
/*!50003 SET collation_connection  = cp850_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_verifikasi_penerimaan`(
  IN p_penerimaan_id INT,
  IN p_pengguna_id INT,
  IN p_setuju TINYINT(1)
)
BEGIN
  DECLARE v_peran ENUM('pemilik','kasir','admin_gudang') DEFAULT NULL;
  DECLARE v_aktif TINYINT(1) DEFAULT 0;
  DECLARE v_status ENUM('menunggu','disetujui','ditolak') DEFAULT NULL;
  DECLARE v_pesanan_id INT DEFAULT NULL;

  DECLARE EXIT HANDLER FOR SQLEXCEPTION
  BEGIN
    ROLLBACK;
    RESIGNAL;
  END;

  IF p_setuju IS NULL OR p_setuju NOT IN (0,1) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Nilai persetujuan harus 0 atau 1.';
  END IF;

  START TRANSACTION;

  SELECT peran, aktif INTO v_peran, v_aktif
  FROM pengguna WHERE id = p_pengguna_id;

  IF v_peran IS NULL OR v_aktif = 0 OR v_peran <> 'pemilik' THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'Akses ditolak: hanya pemilik yang berhak memverifikasi penerimaan.';
  END IF;

  SELECT status_verifikasi, pesanan_id INTO v_status, v_pesanan_id
  FROM penerimaan WHERE id = p_penerimaan_id FOR UPDATE;

  IF v_status IS NULL THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Data penerimaan tidak ditemukan.';
  END IF;
  IF v_status <> 'menunggu' THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Penerimaan sudah diverifikasi sebelumnya.';
  END IF;

  IF p_setuju = 1 THEN
    BEGIN
      DECLARE v_done INT DEFAULT 0;
      DECLARE v_kode VARCHAR(20);
      DECLARE v_baik INT;
      DECLARE v_rusak INT;
      DECLARE v_stok_lama INT;
      DECLARE v_rusak_lama INT;

      DECLARE cur_dp CURSOR FOR
        SELECT kode_barang, jumlah_baik, jumlah_rusak
        FROM detail_penerimaan
        WHERE penerimaan_id = p_penerimaan_id;
      DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_done = 1;

      OPEN cur_dp;
      loop_dp: LOOP
        FETCH cur_dp INTO v_kode, v_baik, v_rusak;
        IF v_done = 1 THEN
          LEAVE loop_dp;
        END IF;

        SELECT stok, stok_rusak INTO v_stok_lama, v_rusak_lama
        FROM barang WHERE kode = v_kode FOR UPDATE;

        UPDATE barang SET stok = stok + v_baik WHERE kode = v_kode;
        UPDATE barang SET stok_rusak = stok_rusak + v_rusak WHERE kode = v_kode;

        INSERT INTO jejak_perubahan (
          waktu, pengguna_id, tabel, aksi, nilai_lama, nilai_baru, alasan
        ) VALUES (
          NOW(),
          p_pengguna_id,
          'barang',
          'VERIFIKASI_PENERIMAAN',
          CONCAT('kode=', v_kode, '; stok=', v_stok_lama, '; stok_rusak=', v_rusak_lama),
          CONCAT('kode=', v_kode, '; stok=', v_stok_lama + v_baik, '; stok_rusak=', v_rusak_lama + v_rusak),
          CONCAT('Penerimaan ID ', p_penerimaan_id, ' disetujui (+', v_baik, ' baik, +', v_rusak, ' rusak)')
        );
      END LOOP;
      CLOSE cur_dp;
    END;

    UPDATE penerimaan
    SET status_verifikasi = 'disetujui',
        diverifikasi_oleh = p_pengguna_id
    WHERE id = p_penerimaan_id;

    IF v_pesanan_id IS NOT NULL THEN
      UPDATE pesanan SET status = 'diterima' WHERE id = v_pesanan_id;
    END IF;
  ELSE
    UPDATE penerimaan
    SET status_verifikasi = 'ditolak',
        diverifikasi_oleh = p_pengguna_id
    WHERE id = p_penerimaan_id;
  END IF;

  COMMIT;

  SELECT id, no_faktur, status_verifikasi, diverifikasi_oleh
  FROM penerimaan WHERE id = p_penerimaan_id;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Current Database: `sinar_mart`
--

USE `sinar_mart`;

--
-- Final view structure for view `v_barang_terlaris`
--

/*!50001 DROP VIEW IF EXISTS `v_barang_terlaris`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = cp850 */;
/*!50001 SET character_set_results     = cp850 */;
/*!50001 SET collation_connection      = cp850_general_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `v_barang_terlaris` AS select `dt`.`kode_barang` AS `kode_barang`,`b`.`nama` AS `nama`,sum(`dt`.`jumlah`) AS `jumlah_terjual`,sum(`dt`.`jumlah` * `dt`.`harga_satuan`) AS `omzet` from ((`detail_transaksi` `dt` join `transaksi` `t` on(`t`.`id` = `dt`.`transaksi_id` and `t`.`status` = 'lunas')) join `barang` `b` on(`b`.`kode` = `dt`.`kode_barang`)) group by `dt`.`kode_barang`,`b`.`nama` */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;

--
-- Final view structure for view `v_laba_kotor`
--

/*!50001 DROP VIEW IF EXISTS `v_laba_kotor`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = cp850 */;
/*!50001 SET character_set_results     = cp850 */;
/*!50001 SET collation_connection      = cp850_general_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `v_laba_kotor` AS select cast(`t`.`waktu` as date) AS `tanggal`,count(0) AS `jumlah_transaksi`,sum(`x`.`subtotal`) AS `subtotal`,sum(`t`.`diskon`) AS `diskon`,sum(`t`.`total`) AS `total_penjualan`,sum(`x`.`hpp`) AS `hpp`,sum(`t`.`total` - `x`.`hpp`) AS `laba_kotor` from (`transaksi` `t` join (select `detail_transaksi`.`transaksi_id` AS `transaksi_id`,sum(`detail_transaksi`.`jumlah` * `detail_transaksi`.`harga_satuan`) AS `subtotal`,sum(`detail_transaksi`.`jumlah` * `detail_transaksi`.`harga_beli`) AS `hpp` from `detail_transaksi` group by `detail_transaksi`.`transaksi_id`) `x` on(`x`.`transaksi_id` = `t`.`id`)) where `t`.`status` = 'lunas' group by cast(`t`.`waktu` as date) */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;

--
-- Final view structure for view `v_laporan_penjualan_bulanan`
--

/*!50001 DROP VIEW IF EXISTS `v_laporan_penjualan_bulanan`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = cp850 */;
/*!50001 SET character_set_results     = cp850 */;
/*!50001 SET collation_connection      = cp850_general_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `v_laporan_penjualan_bulanan` AS select date_format(`transaksi`.`waktu`,'%Y-%m') AS `bulan`,`transaksi`.`metode` AS `metode`,count(0) AS `jumlah_transaksi`,sum(`transaksi`.`total`) AS `total_penjualan` from `transaksi` where `transaksi`.`status` = 'lunas' group by date_format(`transaksi`.`waktu`,'%Y-%m'),`transaksi`.`metode` */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;

--
-- Final view structure for view `v_laporan_penjualan_harian`
--

/*!50001 DROP VIEW IF EXISTS `v_laporan_penjualan_harian`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = cp850 */;
/*!50001 SET character_set_results     = cp850 */;
/*!50001 SET collation_connection      = cp850_general_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `v_laporan_penjualan_harian` AS select cast(`transaksi`.`waktu` as date) AS `tanggal`,`transaksi`.`metode` AS `metode`,count(0) AS `jumlah_transaksi`,sum(`transaksi`.`total`) AS `total_penjualan` from `transaksi` where `transaksi`.`status` = 'lunas' group by cast(`transaksi`.`waktu` as date),`transaksi`.`metode` */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;

--
-- Final view structure for view `v_laporan_penjualan_mingguan`
--

/*!50001 DROP VIEW IF EXISTS `v_laporan_penjualan_mingguan`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = cp850 */;
/*!50001 SET character_set_results     = cp850 */;
/*!50001 SET collation_connection      = cp850_general_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `v_laporan_penjualan_mingguan` AS select yearweek(`transaksi`.`waktu`,1) AS `tahun_minggu`,min(cast(`transaksi`.`waktu` as date)) AS `awal_minggu`,`transaksi`.`metode` AS `metode`,count(0) AS `jumlah_transaksi`,sum(`transaksi`.`total`) AS `total_penjualan` from `transaksi` where `transaksi`.`status` = 'lunas' group by yearweek(`transaksi`.`waktu`,1),`transaksi`.`metode` */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;

--
-- Final view structure for view `v_stok_menipis`
--

/*!50001 DROP VIEW IF EXISTS `v_stok_menipis`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = cp850 */;
/*!50001 SET character_set_results     = cp850 */;
/*!50001 SET collation_connection      = cp850_general_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `v_stok_menipis` AS select `barang`.`kode` AS `kode`,`barang`.`nama` AS `nama`,`barang`.`kategori` AS `kategori`,`barang`.`satuan` AS `satuan`,`barang`.`stok` AS `stok`,`barang`.`stok_minimum` AS `stok_minimum`,`barang`.`stok_rusak` AS `stok_rusak`,`barang`.`stok_minimum` - `barang`.`stok` AS `kekurangan` from `barang` where `barang`.`aktif` = 1 and `barang`.`stok` <= `barang`.`stok_minimum` */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;

--
-- Final view structure for view `v_utang_pemasok`
--

/*!50001 DROP VIEW IF EXISTS `v_utang_pemasok`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = cp850 */;
/*!50001 SET character_set_results     = cp850 */;
/*!50001 SET collation_connection      = cp850_general_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `v_utang_pemasok` AS select `x`.`penerimaan_id` AS `penerimaan_id`,`x`.`no_faktur` AS `no_faktur`,`x`.`pemasok_id` AS `pemasok_id`,`x`.`pemasok` AS `pemasok`,`x`.`tanggal` AS `tanggal`,`x`.`jatuh_tempo` AS `jatuh_tempo`,`x`.`status_bayar` AS `status_bayar`,`x`.`total_pembelian` AS `total_pembelian`,`x`.`total_dibayar` AS `total_dibayar`,`x`.`total_pembelian` - `x`.`total_dibayar` AS `sisa_utang` from (select `p`.`id` AS `penerimaan_id`,`p`.`no_faktur` AS `no_faktur`,`p`.`pemasok_id` AS `pemasok_id`,`ps`.`nama` AS `pemasok`,`p`.`tanggal` AS `tanggal`,`p`.`jatuh_tempo` AS `jatuh_tempo`,`p`.`status_bayar` AS `status_bayar`,coalesce(sum(`dp`.`jumlah_faktur` * `dp`.`harga_beli`),0) AS `total_pembelian`,coalesce((select sum(`bp`.`jumlah`) from `pembayaran_pemasok` `bp` where `bp`.`penerimaan_id` = `p`.`id`),0) AS `total_dibayar` from ((`penerimaan` `p` join `pemasok` `ps` on(`ps`.`id` = `p`.`pemasok_id`)) join `detail_penerimaan` `dp` on(`dp`.`penerimaan_id` = `p`.`id`)) where `p`.`status_verifikasi` = 'disetujui' group by `p`.`id`,`p`.`no_faktur`,`p`.`pemasok_id`,`ps`.`nama`,`p`.`tanggal`,`p`.`jatuh_tempo`,`p`.`status_bayar`) `x` where `x`.`total_pembelian` - `x`.`total_dibayar` > 0 */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-04 15:46:09
