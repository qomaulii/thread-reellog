-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Host: localhost:3306
-- Generation Time: Nov 26, 2026 at 11:16 PM
-- Server version: 8.4.3
-- PHP Version: 8.3.30

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `reellog_db`
--

-- --------------------------------------------------------

--
-- Table structure for table `contents`
--

CREATE TABLE `contents` (
  `id` int NOT NULL,
  `title` varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  `category` enum('DRAMA','MOVIE') COLLATE utf8mb4_unicode_ci NOT NULL,
  `genre` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `release_year` smallint UNSIGNED DEFAULT NULL,
  `total_episodes` int UNSIGNED DEFAULT NULL,
  `duration_seconds` int UNSIGNED DEFAULT NULL,
  `status` enum('PLAN_TO_WATCH','WATCHING','COMPLETED','ON_HOLD','DROPPED') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'PLAN_TO_WATCH',
  `rating` decimal(3,1) DEFAULT NULL,
  `notes` text COLLATE utf8mb4_unicode_ci,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `contents`
--

INSERT INTO `contents` (`id`, `title`, `category`, `genre`, `release_year`, `total_episodes`, `duration_seconds`, `status`, `rating`, `notes`, `created_at`, `updated_at`) VALUES
(1, 'Lovely Runner', 'DRAMA', 'Romance, Fantasy', 2024, 16, NULL, 'WATCHING', 9.0, NULL, '2026-11-26 23:12:05', '2026-11-26 23:12:05'),
(2, 'Queen of Tears', 'DRAMA', 'Romance, Comedy', 2024, 16, NULL, 'COMPLETED', 9.5, NULL, '2026-11-26 23:12:05', '2026-11-26 23:12:05'),
(3, '20th Century Girl', 'MOVIE', 'Romance, Drama', 2022, NULL, 7140, 'WATCHING', 9.0, NULL, '2026-11-26 23:12:05', '2026-11-26 23:12:05'),
(4, 'Soulmate', 'MOVIE', 'Drama', 2023, NULL, 7440, 'PLAN_TO_WATCH', NULL, NULL, '2026-11-26 23:12:05', '2026-11-26 23:12:05'),
(5, '100 Days of Deception', 'DRAMA', 'History and Romance', 2026, 16, NULL, 'WATCHING', 10.0, NULL, '2026-11-26 23:12:05', '2026-11-26 23:12:05'),
(6, 'Doctor X', 'DRAMA', 'Medical', 2026, 12, NULL, 'WATCHING', 9.0, NULL, '2026-11-26 23:12:05', '2026-11-26 23:12:05'),
(7, 'Dead Jobs', 'DRAMA', 'Thriller, Horor, Comedy', 2026, 10, NULL, 'COMPLETED', 10.0, '', '2026-11-26 23:13:24', '2026-11-26 23:13:24');

-- --------------------------------------------------------

--
-- Table structure for table `watch_history`
--

CREATE TABLE `watch_history` (
  `id` int NOT NULL,
  `content_id` int NOT NULL,
  `activity_type` enum('STARTED','PROGRESS_UPDATED','COMPLETED','STATUS_CHANGED') COLLATE utf8mb4_unicode_ci NOT NULL,
  `episode_number` int UNSIGNED DEFAULT NULL,
  `position_seconds` int UNSIGNED DEFAULT NULL,
  `activity_date` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `watch_history`
--

INSERT INTO `watch_history` (`id`, `content_id`, `activity_type`, `episode_number`, `position_seconds`, `activity_date`) VALUES
(1, 7, 'STARTED', NULL, 0, '2026-11-26 23:13:24');

-- --------------------------------------------------------

--
-- Table structure for table `watch_progress`
--

CREATE TABLE `watch_progress` (
  `id` int NOT NULL,
  `content_id` int NOT NULL,
  `current_episode` int UNSIGNED DEFAULT NULL,
  `position_seconds` int UNSIGNED DEFAULT NULL,
  `last_watched` datetime DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `watch_progress`
--

INSERT INTO `watch_progress` (`id`, `content_id`, `current_episode`, `position_seconds`, `last_watched`) VALUES
(1, 1, 8, 0, NULL),
(2, 2, 16, 0, NULL),
(3, 3, 0, 4355, NULL),
(4, 4, 0, 0, NULL),
(5, 5, 0, 0, NULL),
(6, 6, 0, 0, NULL),
(7, 7, 0, 0, NULL);

--
-- Indexes for dumped tables
--

--
-- Indexes for table `contents`
--
ALTER TABLE `contents`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_content_title` (`title`),
  ADD KEY `idx_content_category` (`category`),
  ADD KEY `idx_content_status` (`status`);

--
-- Indexes for table `watch_history`
--
ALTER TABLE `watch_history`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_history_content` (`content_id`);

--
-- Indexes for table `watch_progress`
--
ALTER TABLE `watch_progress`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uq_progress_content` (`content_id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `contents`
--
ALTER TABLE `contents`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- AUTO_INCREMENT for table `watch_history`
--
ALTER TABLE `watch_history`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `watch_progress`
--
ALTER TABLE `watch_progress`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `watch_history`
--
ALTER TABLE `watch_history`
  ADD CONSTRAINT `fk_history_content` FOREIGN KEY (`content_id`) REFERENCES `contents` (`id`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Constraints for table `watch_progress`
--
ALTER TABLE `watch_progress`
  ADD CONSTRAINT `fk_progress_content` FOREIGN KEY (`content_id`) REFERENCES `contents` (`id`) ON DELETE CASCADE ON UPDATE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
