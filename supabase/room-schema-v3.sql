-- Thành viên 2 (Phạm Quốc Đạt): Lược đồ SQLite tham khảo tương ứng Room Database phiên bản 3.
-- Lược đồ SQLite v3 để tham khảo. Room tạo và nâng cấp cơ sở dữ liệu khi chạy app.

CREATE TABLE bookings (id TEXT NOT NULL PRIMARY KEY, tableId TEXT NOT NULL, owner TEXT NOT NULL, name TEXT NOT NULL, start INTEGER NOT NULL, guests INTEGER NOT NULL, state TEXT NOT NULL);

CREATE TABLE `cafe_tables` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `zone` TEXT NOT NULL, `capacity` INTEGER NOT NULL, `status` TEXT NOT NULL, `currentOrderTotal` REAL NOT NULL, `occupiedMinutes` INTEGER NOT NULL, PRIMARY KEY(`id`));

CREATE TABLE `ingredients` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `unit` TEXT NOT NULL, `quantity` REAL NOT NULL, `minThreshold` REAL NOT NULL, PRIMARY KEY(`id`));

CREATE TABLE `orders` (`id` TEXT NOT NULL, `customerName` TEXT NOT NULL, `tableId` TEXT, `tableName` TEXT, `orderType` TEXT NOT NULL, `status` TEXT NOT NULL, `itemsSummary` TEXT NOT NULL, `totalAmount` REAL NOT NULL, `paymentMethod` TEXT NOT NULL, `createdAt` TEXT NOT NULL, `waitingMinutes` INTEGER NOT NULL, `customerId` TEXT, `deliveryAddress` TEXT, `contactPhone` TEXT, `linesJson` TEXT, `createdMillis` INTEGER, `paidMillis` INTEGER, PRIMARY KEY(`id`));

CREATE TABLE `products` (`id` TEXT NOT NULL, `categoryId` TEXT NOT NULL, `categoryName` TEXT NOT NULL, `name` TEXT NOT NULL, `description` TEXT NOT NULL, `basePrice` REAL NOT NULL, `imageUrl` TEXT NOT NULL, `isBestSeller` INTEGER NOT NULL, `isRecommended` INTEGER NOT NULL, `isAvailable` INTEGER NOT NULL, `rating` REAL NOT NULL, PRIMARY KEY(`id`));

CREATE TABLE shop_rules (id TEXT NOT NULL PRIMARY KEY, value TEXT NOT NULL);
