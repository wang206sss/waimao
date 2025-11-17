-- 初始化产品数据
INSERT INTO products (name, price, description, category, model, saxophone_key, material, finish, image_url, specifications, in_stock, stock_quantity, brand, created_at, updated_at, featured, rating, review_count, spec_types_data, spec_values_data, price_inventory_data) VALUES
('Professional降E调中音萨克斯风', 12800.00, '专业级萨克斯，采用ACX合金技术，音色醇厚，适合专业演奏', 'Professional', 'RS-2000', '降E调', '黄铜合金', '金色镀金', 'https://picsum.photos/id/129/600/400', '专业级萨克斯，音色醇厚，适合专业演奏', true, 10, 'Rollins', NOW(), NOW(), true, 4.8, 156, '[]', '[]', '[]'),
('Artist签名系列高音萨克斯风', 15800.00, '艺术家签名系列，独特音色设计，限量发售', 'Artist', 'RS-Artist', '降B调', '黄铜合金', '银色镀银', 'https://picsum.photos/id/130/600/400', '艺术家签名系列，独特音色设计', true, 5, 'Rollins', NOW(), NOW(), true, 4.9, 89, '[]', '[]', '[]'),
('Studio工作室系列中音萨克斯风', 8800.00, '适合录音棚使用，音色稳定，性价比极高', 'Studio', 'RS-Studio', '降E调', '黄铜合金', '黑色镀镍', 'https://picsum.photos/id/131/600/400', '适合录音棚使用，音色稳定', true, 15, 'Rollins', NOW(), NOW(), false, 4.6, 234, '[]', '[]', '[]'),
('Student学生系列降B调萨克斯风', 5800.00, '专为学生设计，易于演奏，音色清晰', 'Student', 'RS-Student', '降B调', '黄铜合金', '金色镀金', 'https://picsum.photos/id/132/600/400', '专为学生设计，易于演奏', true, 25, 'Rollins', NOW(), NOW(), false, 4.5, 312, '[]', '[]', '[]'),
('Custom定制系列高音萨克斯风', 25800.00, '完全定制，根据演奏者需求个性化设计', 'Custom', 'RS-Custom', '降E调', '黄铜合金', '金色镀金', 'https://picsum.photos/id/133/600/400', '完全定制，根据演奏者需求个性化设计', true, 3, 'Rollins', NOW(), NOW(), true, 5.0, 45, '[]', '[]', '[]'),
('Vintage复古系列中音萨克斯风', 18800.00, '复古音色设计，重现经典萨克斯音色', 'Vintage', 'RS-Vintage', '降E调', '黄铜合金', '复古铜色', 'https://picsum.photos/id/134/600/400', '复古音色设计，重现经典萨克斯音色', true, 8, 'Rollins', NOW(), NOW(), false, 4.7, 178, '[]', '[]', '[]'),
('测试产品-带规格数据', 9999.00, '这是一个测试产品，包含规格数据', 'Professional', 'TEST-001', '降E调', '黄铜合金', '金色镀金', 'https://picsum.photos/id/135/600/400', '测试产品，包含规格数据', true, 50, 'Rollins', NOW(), NOW(), false, 4.0, 10, '[{"id":1703123456789.123,"name":"颜色","level":0,"parentId":null,"children":[],"values":[]},{"id":1703123456790.456,"name":"尺寸","level":1,"parentId":1703123456789.123,"children":[],"values":[]}]', '[{"id":1703123456791.789,"typeId":1703123456789.123,"value":"金色","image":""},{"id":1703123456792.012,"typeId":1703123456789.123,"value":"银色","image":""},{"id":1703123456793.345,"typeId":1703123456790.456,"value":"标准尺寸","image":""},{"id":1703123456794.678,"typeId":1703123456790.456,"value":"大尺寸","image":""}]', '[{"id":1703123456795.901,"specs":["颜色:金色","尺寸:标准尺寸"],"price":9999,"stock":20,"availableStock":20,"reservedStock":0},{"id":1703123456796.234,"specs":["颜色:金色","尺寸:大尺寸"],"price":10999,"stock":15,"availableStock":15,"reservedStock":0},{"id":1703123456797.567,"specs":["颜色:银色","尺寸:标准尺寸"],"price":9999,"stock":10,"availableStock":10,"reservedStock":0},{"id":1703123456798.890,"specs":["颜色:银色","尺寸:大尺寸"],"price":10999,"stock":5,"availableStock":5,"reservedStock":0}]');

-- 初始化用户数据（密码为123456的BCrypt加密）
INSERT INTO users (username, password, email, role) VALUES
('admin', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'admin@rollinssax.com', 'ROLE_ADMIN'),
('user1', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'user1@example.com', 'ROLE_USER'),
('user2', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'user2@example.com', 'ROLE_USER');

-- 初始化分类数据
INSERT INTO categories (name, type) VALUES
-- 产品分类
('Professional', 'PRODUCT_CATEGORY'),
('Artist', 'PRODUCT_CATEGORY'),
('Studio', 'PRODUCT_CATEGORY'),
('Student', 'PRODUCT_CATEGORY'),
('Custom', 'PRODUCT_CATEGORY'),
('Vintage', 'PRODUCT_CATEGORY'),
('Beginner', 'PRODUCT_CATEGORY'),
('Intermediate', 'PRODUCT_CATEGORY'),
('Advanced', 'PRODUCT_CATEGORY'),

-- 品牌分类
('Rollins', 'BRAND'),
('Yamaha', 'BRAND'),
('Selmer', 'BRAND'),
('Keilwerth', 'BRAND'),
('P. Mauriat', 'BRAND'),
('Cannonball', 'BRAND'),
('Yanagisawa', 'BRAND'),

-- 调性分类
('降E调', 'TONE'),
('降B调', 'TONE'),
('C调', 'TONE'),
('F调', 'TONE'),
('G调', 'TONE'),
('A调', 'TONE');

-- 插入示例联系表单数据
INSERT INTO contact_messages (name, email, phone, subject, message, privacy_agreed, created_at, processed) 
VALUES 
('张三', 'zhangsan@example.com', '13800138000', '产品咨询', '您好，我想咨询一下贵公司的最新产品信息，特别是关于电子乐器方面的。希望能得到详细的产品介绍和报价。谢谢！', true, NOW(), false),
('李四', 'lisi@example.com', '13900139000', '售后服务', '我的萨克斯需要维修，请问如何预约？', true, NOW() - INTERVAL 1 DAY, true),
('王五', 'wangwu@example.com', '13700137000', '技术支持', '我刚购买的产品有一些操作问题，希望能得到帮助。', true, NOW() - INTERVAL 2 DAY, false),
('赵六', 'zhaoliu@example.com', NULL, '课程咨询', '贵公司是否提供萨克斯培训课程？如果有的话，能否提供详细的课程安排和收费标准？', true, NOW() - INTERVAL 3 DAY, true),
('钱七', 'qianqi@example.com', '13600136000', '活动咨询', '请问近期贵公司有什么产品展示活动吗？我想带孩子来了解一下萨克斯乐器。', true, NOW() - INTERVAL 4 DAY, false);