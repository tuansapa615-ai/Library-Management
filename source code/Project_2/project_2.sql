-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Máy chủ: 127.0.0.1
-- Thời gian đã tạo: Th3 23, 2024 lúc 03:55 AM
-- Phiên bản máy phục vụ: 10.4.28-MariaDB
-- Phiên bản PHP: 8.0.28

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Cơ sở dữ liệu: `project_2`
--

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `books`
--

CREATE TABLE `books` (
  `BookID` int(11) NOT NULL,
  `Title` varchar(255) NOT NULL,
  `Author` varchar(255) NOT NULL,
  `Publisher` varchar(255) NOT NULL,
  `PublishYear` int(11) DEFAULT NULL,
  `Quantity` int(11) DEFAULT NULL,
  `CategoryID` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

--
-- Đang đổ dữ liệu cho bảng `books`
--

INSERT INTO `books` (`BookID`, `Title`, `Author`, `Publisher`, `PublishYear`, `Quantity`, `CategoryID`) VALUES
(6, 'python algorithms', 'Magnus Lie Hetland', 'Apress', 2011, 10, 1),
(7, 'The Science Book', 'Dorling Kindersley', 'Dorling Kindersley', 2014, 5, 2),
(8, 'The Economics Book', 'Niall Kishtainy', 'Dorling Kindersley', 2012, 10, 3);

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `categories`
--

CREATE TABLE `categories` (
  `CategoryID` int(11) NOT NULL,
  `CategoryName` varchar(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

--
-- Đang đổ dữ liệu cho bảng `categories`
--

INSERT INTO `categories` (`CategoryID`, `CategoryName`) VALUES
(1, 'School books'),
(2, 'science book'),
(3, 'economic book');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `library`
--

CREATE TABLE `library` (
  `name` varchar(100) NOT NULL,
  `phone` int(10) NOT NULL,
  `adress` varchar(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Đang đổ dữ liệu cho bảng `library`
--

INSERT INTO `library` (`name`, `phone`, `adress`) VALUES
('Tuan Library', 123456789, '285 Doi Can Ha Noi city');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `loandetails`
--

CREATE TABLE `loandetails` (
  `LoanDetailID` int(11) NOT NULL,
  `LoanID` int(11) DEFAULT NULL,
  `BookID` int(11) DEFAULT NULL,
  `Returned` bit(1) NOT NULL DEFAULT b'0'
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

--
-- Đang đổ dữ liệu cho bảng `loandetails`
--

INSERT INTO `loandetails` (`LoanDetailID`, `LoanID`, `BookID`, `Returned`) VALUES
(11, 11, 6, b'1'),
(12, 11, 7, b'1'),
(13, 12, 6, b'1'),
(14, 12, 7, b'1'),
(15, 12, 8, b'1'),
(16, 13, 6, b'1'),
(17, 13, 7, b'1'),
(18, 14, 6, b'1');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `loans`
--

CREATE TABLE `loans` (
  `LoanID` int(11) NOT NULL,
  `MemberID` int(11) DEFAULT NULL,
  `LoanDate` date DEFAULT NULL,
  `Return_Date` date DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

--
-- Đang đổ dữ liệu cho bảng `loans`
--

INSERT INTO `loans` (`LoanID`, `MemberID`, `LoanDate`, `Return_Date`) VALUES
(11, 29, '2024-03-13', '2024-03-30'),
(12, 30, '2024-03-22', '2024-03-30'),
(13, 29, '2024-03-22', '2024-03-29'),
(14, 30, '2024-03-22', '2024-03-30');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `members`
--

CREATE TABLE `members` (
  `MemberID` int(11) NOT NULL,
  `FullName` varchar(255) NOT NULL,
  `Address` varchar(255) NOT NULL,
  `Email` varchar(255) DEFAULT NULL,
  `RegistrationDate` date DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

--
-- Đang đổ dữ liệu cho bảng `members`
--

INSERT INTO `members` (`MemberID`, `FullName`, `Address`, `Email`, `RegistrationDate`) VALUES
(29, 'Tuan ', '301, Dien Bien Phu', 'tuan@gmail.com', '2024-03-22'),
(30, 'A', 'SaPa', 'A@gmail.com', '2024-03-14');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `returns`
--

CREATE TABLE `returns` (
  `ReturnID` int(11) NOT NULL,
  `LoanDetailID` int(11) DEFAULT NULL,
  `ReturnDate` date DEFAULT NULL,
  `FineAmount` decimal(10,2) DEFAULT NULL,
  `LateDays` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

--
-- Đang đổ dữ liệu cho bảng `returns`
--

INSERT INTO `returns` (`ReturnID`, `LoanDetailID`, `ReturnDate`, `FineAmount`, `LateDays`) VALUES
(33, 11, '2024-03-21', 0.00, 0),
(34, 12, '2024-04-02', 9000.00, 3),
(35, 15, '2024-03-23', 0.00, 0),
(36, 17, '2024-03-23', 0.00, 0),
(37, 16, '2024-04-06', 24000.00, 8),
(38, 18, '2024-04-05', 18000.00, 6);

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `users`
--

CREATE TABLE `users` (
  `UserID` int(11) NOT NULL,
  `Username` varchar(255) NOT NULL,
  `Password` varchar(255) NOT NULL,
  `FullName` varchar(255) NOT NULL,
  `Email` varchar(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

--
-- Đang đổ dữ liệu cho bảng `users`
--

INSERT INTO `users` (`UserID`, `Username`, `Password`, `FullName`, `Email`) VALUES
(4, 'tuan', 'a8777a960de0e6985063945555b6c8e7598b465d', 'Tran Anh Tuan', 'tuan@gmail.com'),
(5, 'tuan1', 'a8777a960de0e6985063945555b6c8e7598b465d', 'Tuan', 'tuan1@gmail.com');

--
-- Chỉ mục cho các bảng đã đổ
--

--
-- Chỉ mục cho bảng `books`
--
ALTER TABLE `books`
  ADD PRIMARY KEY (`BookID`),
  ADD KEY `CategoryID` (`CategoryID`);

--
-- Chỉ mục cho bảng `categories`
--
ALTER TABLE `categories`
  ADD PRIMARY KEY (`CategoryID`);

--
-- Chỉ mục cho bảng `loandetails`
--
ALTER TABLE `loandetails`
  ADD PRIMARY KEY (`LoanDetailID`),
  ADD KEY `LoanID` (`LoanID`),
  ADD KEY `BookID` (`BookID`);

--
-- Chỉ mục cho bảng `loans`
--
ALTER TABLE `loans`
  ADD PRIMARY KEY (`LoanID`),
  ADD KEY `MemberID` (`MemberID`);

--
-- Chỉ mục cho bảng `members`
--
ALTER TABLE `members`
  ADD PRIMARY KEY (`MemberID`);

--
-- Chỉ mục cho bảng `returns`
--
ALTER TABLE `returns`
  ADD PRIMARY KEY (`ReturnID`),
  ADD KEY `LoanDetailID` (`LoanDetailID`);

--
-- Chỉ mục cho bảng `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`UserID`);

--
-- AUTO_INCREMENT cho các bảng đã đổ
--

--
-- AUTO_INCREMENT cho bảng `books`
--
ALTER TABLE `books`
  MODIFY `BookID` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- AUTO_INCREMENT cho bảng `loandetails`
--
ALTER TABLE `loandetails`
  MODIFY `LoanDetailID` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=19;

--
-- AUTO_INCREMENT cho bảng `loans`
--
ALTER TABLE `loans`
  MODIFY `LoanID` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=15;

--
-- AUTO_INCREMENT cho bảng `members`
--
ALTER TABLE `members`
  MODIFY `MemberID` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=31;

--
-- AUTO_INCREMENT cho bảng `returns`
--
ALTER TABLE `returns`
  MODIFY `ReturnID` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=39;

--
-- AUTO_INCREMENT cho bảng `users`
--
ALTER TABLE `users`
  MODIFY `UserID` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- Các ràng buộc cho các bảng đã đổ
--

--
-- Các ràng buộc cho bảng `books`
--
ALTER TABLE `books`
  ADD CONSTRAINT `books_ibfk_1` FOREIGN KEY (`CategoryID`) REFERENCES `categories` (`CategoryID`);

--
-- Các ràng buộc cho bảng `loandetails`
--
ALTER TABLE `loandetails`
  ADD CONSTRAINT `loandetails_ibfk_1` FOREIGN KEY (`LoanID`) REFERENCES `loans` (`LoanID`),
  ADD CONSTRAINT `loandetails_ibfk_2` FOREIGN KEY (`BookID`) REFERENCES `books` (`BookID`);

--
-- Các ràng buộc cho bảng `loans`
--
ALTER TABLE `loans`
  ADD CONSTRAINT `loans_ibfk_1` FOREIGN KEY (`MemberID`) REFERENCES `members` (`MemberID`);

--
-- Các ràng buộc cho bảng `returns`
--
ALTER TABLE `returns`
  ADD CONSTRAINT `returns_ibfk_1` FOREIGN KEY (`LoanDetailID`) REFERENCES `loandetails` (`LoanDetailID`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
