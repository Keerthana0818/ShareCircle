-- ============================================================================
-- ShareCircle - Seed Data
-- Default Test Credentials:
--   Admin : admin@sharecircle.org / Admin@123
--   Users : ananya@sharecircle.org, rohan@sharecircle.org,
--           meera@sharecircle.org, karthik@sharecircle.org, priya@sharecircle.org
--           (Password for all sample members: Share@123)
-- ============================================================================

USE sharecircle;

-- 1. Categories
INSERT INTO Categories (name, description, icon_key) VALUES
('Books & Educational Materials', 'Textbooks, reference guides, competitive exam books, and novels.', 'book'),
('Stationery', 'Calculators, drafting kits, geometry sets, notebooks, and art supplies.', 'pen'),
('Electronic Accessories', 'Chargers, HDMI cables, USB hubs, webcams, power banks, and adapters.', 'plug'),
('Household Items', 'Kitchen appliances, storage organizers, lamps, and folding furniture.', 'home'),
('Sports Equipment', 'Badminton rackets, yoga mats, cricket kits, footballs, and dumbbells.', 'trophy'),
('Tools & Hardware', 'Cordless drills, multimeter, wrench sets, soldering irons, and ladders.', 'wrench'),
('Other Reusable Resources', 'Backpacks, camping gear, board games, musical accessories, and more.', 'box');

-- 2. Users (1 Admin + 5 Community Members)
INSERT INTO Users (user_id, full_name, email, password_hash, phone, location, community, role, status, trust_score, completed_exchanges) VALUES
(1, 'ShareCircle Admin', 'admin@sharecircle.org', '65536:We2nmJcuQHICzB1lMw0JNg==:tJG8oAqmhPyeiBeWEm/+5eW/3kl3MyysJrcmB5XJf4Y=', '9800000001', 'Central Hub', 'ShareCircle Core', 'ADMIN', 'ACTIVE', 5.00, 0),
(2, 'Ananya Sharma', 'ananya@sharecircle.org', '65536:7Iz/AEpOFYzX3IBcwyLPkg==:GCOl8vdflI1yXYfeEIEAFTnE5CcC2VSBlxINSXlwOIQ=', '9845011223', 'Indiranagar', 'Greenwood Residency', 'USER', 'ACTIVE', 4.90, 4),
(3, 'Rohan Verma', 'rohan@sharecircle.org', '65536:+8lAOMB4df9Mb3+6vVgNeg==:ix/RtBODdip+Bh+gB+Ax8hSlTFTO67DJ17+JsyahHxg=', '9845022334', 'Koramangala', 'Oakridge Enclave', 'USER', 'ACTIVE', 4.75, 3),
(4, 'Meera Nair', 'meera@sharecircle.org', '65536:E8S+MX25rrByMDRy8AqpYw==:NjgVnWJsRAzLXcAxXQMXk62E7xDIVjfhUoiWL/TU4aE=', '9845033445', 'Indiranagar', 'Greenwood Residency', 'USER', 'ACTIVE', 4.85, 3),
(5, 'Karthik Rao', 'karthik@sharecircle.org', '65536:5n7oSKrskyUmaDrs28oi0A==:/K7FCfCENM33ScOWmjpzk8EMuiECEfmJa8FOt/cAfR0=', '9845044556', 'Jayanagar', 'Maple Terrace', 'USER', 'ACTIVE', 4.60, 2),
(6, 'Priya Menon', 'priya@sharecircle.org', '65536:u8JWBcRhjCbOrAzaFP0FWQ==:Dm4Pfhn2u6Qtvstbvf9aygPk2DIuSVhP3xUQLZxlZGg=', '9845055667', 'Koramangala', 'Oakridge Enclave', 'USER', 'ACTIVE', 5.00, 2);

-- 3. Resources (14 diverse listings across categories, types, and availability)
INSERT INTO Resources (resource_id, owner_id, category_id, title, description, item_condition, resource_type, availability, location, return_period_days, is_removed, view_count) VALUES
(1, 2, 1, 'Java: The Complete Reference (12th Ed)', 'Well-kept hardcover edition covering Java 17+, collections, concurrency, and streams. Ideal for semester prep.', 'LIKE_NEW', 'LENDING', 'AVAILABLE', 'Indiranagar', 21, FALSE, 42),
(2, 3, 6, 'Bosch Cordless Power Drill Kit', '12V rechargeable drill with 20 screwdriver and masonry bits in a carrying case. Great for weekend home repairs.', 'GOOD', 'LENDING', 'AVAILABLE', 'Koramangala', 5, FALSE, 56),
(3, 4, 3, 'USB-C 7-in-1 Multiport Hub & HDMI Adapter', 'Supports 4K HDMI, Ethernet, SD card, and 100W PD passthrough. Works cleanly with laptops and tablets.', 'LIKE_NEW', 'LENDING', 'AVAILABLE', 'Indiranagar', 14, FALSE, 39),
(4, 5, 2, 'Casio fx-991EX Scientific Calculator', 'Original solar + battery scientific calculator for engineering and mathematics exams.', 'GOOD', 'LENDING', 'RESERVED', 'Jayanagar', 10, FALSE, 64),
(5, 6, 5, 'Yonex Carbonex Badminton Racket Pair', 'Pair of lightweight graphite rackets with fresh grip tape and carry cover.', 'GOOD', 'LENDING', 'AVAILABLE', 'Koramangala', 7, FALSE, 28),
(6, 2, 4, 'Compact Study Desk LED Lamp', 'Dimmable warm/cool LED desk lamp with flexible neck and USB power cable. Giving away after upgrade.', 'GOOD', 'DONATION', 'UNAVAILABLE', 'Indiranagar', NULL, FALSE, 31),
(7, 3, 1, 'GATE Computer Science Question Bank Set', 'Complete 3-volume solved past papers and topic notes from 2010-2024. Free for any student preparing.', 'FAIR', 'DONATION', 'AVAILABLE', 'Koramangala', NULL, FALSE, 47),
(8, 4, 3, 'Logitech C270 HD Webcam', '720p USB webcam with built-in noise-reducing mic for online interviews and lectures.', 'LIKE_NEW', 'LENDING', 'UNAVAILABLE', 'Indiranagar', 14, FALSE, 35),
(9, 5, 6, 'Digital Multimeter & Soldering Iron Kit', 'Useful for electronics hobbyists, sensor calibration, and small board repairs.', 'GOOD', 'LENDING', 'AVAILABLE', 'Jayanagar', 7, FALSE, 49),
(10, 6, 2, 'Engineering Drawing Mini-Drafter & Compass Set', 'Complete drafting board clip, scale, and precision compass box for first-year engineering students.', 'LIKE_NEW', 'DONATION', 'AVAILABLE', 'Koramangala', NULL, FALSE, 22),
(11, 2, 5, '6mm Anti-Slip Yoga & Pilates Mat', 'Clean, sanitized TPE yoga mat with carrying strap.', 'LIKE_NEW', 'LENDING', 'AVAILABLE', 'Indiranagar', 14, FALSE, 19),
(12, 4, 4, 'Electric Kettle (1.5L Stainless Steel)', 'Fast-boil stainless steel kettle in great working condition.', 'GOOD', 'LENDING', 'AVAILABLE', 'Indiranagar', 30, FALSE, 25),
(13, 3, 7, '2-Person Waterproof Camping Tent', 'Pop-up lightweight weekend camping tent with pegs and rainfly.', 'GOOD', 'LENDING', 'AVAILABLE', 'Koramangala', 5, FALSE, 33),
(14, 5, 1, 'Clean Code by Robert C. Martin', 'Paperback copy with clean pages, no highlights. Available to borrow for 3 weeks.', 'GOOD', 'LENDING', 'AVAILABLE', 'Jayanagar', 21, FALSE, 44);

-- 4. Borrow_Requests (mix of PENDING, ACCEPTED, COMPLETED, REJECTED, CANCELLED for Demand Intelligence)
INSERT INTO Borrow_Requests (request_id, resource_id, requester_id, request_type, message, status) VALUES
-- Completed exchanges
(1, 1, 3, 'BORROW', 'Need Java reference chapters on JDBC and Servlets for my semester project.', 'COMPLETED'),
(2, 2, 2, 'BORROW', 'Installing two bookshelves at home this weekend, will return Monday.', 'COMPLETED'),
(3, 6, 5, 'DONATION', 'Setting up a study corner for my younger brother, would really appreciate the lamp.', 'COMPLETED'),
(4, 3, 6, 'BORROW', 'Giving a workshop presentation and need HDMI output for my laptop.', 'COMPLETED'),
(5, 9, 2, 'BORROW', 'Testing an Arduino water sensor circuit over the weekend.', 'COMPLETED'),
-- Active accepted / handed-over requests
(6, 4, 2, 'BORROW', 'Need a scientific calculator for my probability exam next week.', 'ACCEPTED'),
(7, 8, 5, 'BORROW', 'Have online placement interviews for 10 days; webcam would help a lot.', 'ACCEPTED'),
-- Pending high-demand requests (creates realistic demand vs availability insights)
(8, 2, 4, 'BORROW', 'Need to mount curtain rods in my apartment this Saturday.', 'PENDING'),
(9, 2, 5, 'BORROW', 'Fixing loose balcony rack hinges, need for 2 days.', 'PENDING'),
(10, 4, 3, 'BORROW', 'Preparing for numerical methods test; can pick up anytime.', 'PENDING'),
(11, 4, 6, 'BORROW', 'Need calculator for statistics lab practical.', 'PENDING'),
(12, 9, 3, 'BORROW', 'Replacing a broken laptop fan connector.', 'PENDING'),
(13, 3, 5, 'BORROW', 'Need Ethernet + HDMI hub for hybrid team demo.', 'PENDING'),
(14, 7, 6, 'DONATION', 'Preparing for GATE CS 2027, would love to pick these up.', 'PENDING'),
-- Rejected / Cancelled for realistic workflow history
(15, 1, 5, 'BORROW', 'Could I borrow this for 45 days?', 'REJECTED'),
(16, 14, 4, 'BORROW', 'Want to read over the long weekend.', 'CANCELLED');

-- 5. Exchanges
INSERT INTO Exchanges (exchange_id, request_id, resource_id, owner_id, requester_id, exchange_status, handed_over_at, due_date, returned_at, completed_at) VALUES
(1, 1, 1, 2, 3, 'COMPLETED', DATE_SUB(NOW(), INTERVAL 28 DAY), DATE_SUB(NOW(), INTERVAL 7 DAY), DATE_SUB(NOW(), INTERVAL 9 DAY), DATE_SUB(NOW(), INTERVAL 9 DAY)),
(2, 2, 2, 3, 2, 'COMPLETED', DATE_SUB(NOW(), INTERVAL 20 DAY), DATE_SUB(NOW(), INTERVAL 15 DAY), DATE_SUB(NOW(), INTERVAL 16 DAY), DATE_SUB(NOW(), INTERVAL 16 DAY)),
(3, 3, 6, 2, 5, 'COMPLETED', DATE_SUB(NOW(), INTERVAL 14 DAY), NULL, NULL, DATE_SUB(NOW(), INTERVAL 14 DAY)),
(4, 4, 3, 4, 6, 'COMPLETED', DATE_SUB(NOW(), INTERVAL 12 DAY), DATE_ADD(DATE_SUB(NOW(), INTERVAL 12 DAY), INTERVAL 14 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY)),
(5, 5, 9, 5, 2, 'COMPLETED', DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY)),
(6, 6, 4, 5, 2, 'AWAITING_HANDOVER', NULL, NULL, NULL, NULL),
(7, 7, 8, 4, 5, 'IN_PROGRESS', DATE_SUB(NOW(), INTERVAL 13 DAY), DATE_ADD(NOW(), INTERVAL 1 DAY), NULL, NULL);

-- 6. Reviews (only on COMPLETED exchanges)
INSERT INTO Reviews (exchange_id, reviewer_id, reviewee_id, rating, comment) VALUES
(1, 3, 2, 5, 'Book was spotless and Ananya was super flexible with pickup timing.'),
(1, 2, 3, 5, 'Rohan returned the book two days early in pristine condition.'),
(2, 2, 3, 5, 'Drill worked great and battery was fully charged on pickup.'),
(2, 3, 2, 5, 'Smooth exchange and prompt return.'),
(3, 5, 2, 5, 'Generous donation, the lamp works perfectly!'),
(4, 6, 4, 5, 'Lifesaver for my presentation, thank you Meera!'),
(4, 4, 6, 5, 'Priya took great care of the adapter and returned it promptly.'),
(5, 2, 5, 4, 'Multimeter worked well; minor tip wear on soldering iron but totally functional.');

-- 7. Notifications
INSERT INTO Notifications (user_id, type, title, message, link_url, is_read) VALUES
(2, 'EXCHANGE_COMPLETED', 'Exchange Completed', 'Your exchange for Digital Multimeter & Soldering Iron Kit has been marked complete.', '/my-requests', TRUE),
(2, 'REQUEST_ACCEPTED', 'Request Accepted', 'Karthik Rao accepted your borrowing request for Casio fx-991EX Scientific Calculator.', '/my-requests', FALSE),
(3, 'REQUEST_NEW', 'New Borrow Request', 'Meera Nair requested Bosch Cordless Power Drill Kit.', '/my-resources', FALSE),
(3, 'REQUEST_NEW', 'New Borrow Request', 'Karthik Rao requested Bosch Cordless Power Drill Kit.', '/my-resources', FALSE),
(4, 'RETURN_REMINDER', 'Return Due Soon', 'Logitech C270 HD Webcam borrowed by Karthik Rao is due back within 1 day.', '/my-resources', FALSE),
(5, 'RETURN_REMINDER', 'Return Reminder', 'Please remember to return Logitech C270 HD Webcam to Meera Nair by tomorrow.', '/my-requests', FALSE),
(2, 'ANNOUNCEMENT', 'Weekend Community Repair & Book Swap', 'Join neighbors this Sunday at Greenwood Clubhouse to share tools and textbooks!', '/resources', FALSE),
(3, 'ANNOUNCEMENT', 'Weekend Community Repair & Book Swap', 'Join neighbors this Sunday at Greenwood Clubhouse to share tools and textbooks!', '/resources', FALSE),
(4, 'ANNOUNCEMENT', 'Weekend Community Repair & Book Swap', 'Join neighbors this Sunday at Greenwood Clubhouse to share tools and textbooks!', '/resources', FALSE),
(5, 'ANNOUNCEMENT', 'Weekend Community Repair & Book Swap', 'Join neighbors this Sunday at Greenwood Clubhouse to share tools and textbooks!', '/resources', FALSE),
(6, 'ANNOUNCEMENT', 'Weekend Community Repair & Book Swap', 'Join neighbors this Sunday at Greenwood Clubhouse to share tools and textbooks!', '/resources', FALSE);

-- 8. Reports
INSERT INTO Reports (reporter_id, resource_id, reported_user_id, reason, details, status, admin_note) VALUES
(4, 13, 3, 'Duplicate or unclear pickup info', 'Listing mentions Koramangala but description could specify pickup block hours.', 'OPEN', NULL),
(5, 7, 3, 'Condition clarification', 'Checked with owner — cover has minor creases, item itself is completely readable.', 'DISMISSED', 'Verified with owner; condition is accurately marked as FAIR.');
