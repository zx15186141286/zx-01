-- =====================================================
-- 电商数据管理系统 - 示例数据初始化脚本
-- 文件: 02_init_data.sql
-- 描述: 插入测试用的商品分类和商品数据
-- =====================================================

USE ecommerce;

-- =====================================================
-- 插入商品分类数据
-- =====================================================
INSERT INTO category (id, name, parent_id, level, sort_order, icon, status) VALUES
-- 一级分类
(1, '数码电子', 0, 1, 1, '/images/categories/electronics.png', 1),
(2, '服装服饰', 0, 1, 2, '/images/categories/clothing.png', 1),
(3, '家居生活', 0, 1, 3, '/images/categories/home.png', 1),
(4, '美妆个护', 0, 1, 4, '/images/categories/beauty.png', 1),
(5, '食品饮料', 0, 1, 5, '/images/categories/food.png', 1),
-- 二级分类 - 数码电子
(11, '手机通讯', 1, 2, 1, NULL, 1),
(12, '电脑办公', 1, 2, 2, NULL, 1),
(13, '智能穿戴', 1, 2, 3, NULL, 1),
(14, '影音设备', 1, 2, 4, NULL, 1),
-- 二级分类 - 服装服饰
(21, '男装', 2, 2, 1, NULL, 1),
(22, '女装', 2, 2, 2, NULL, 1),
(23, '童装', 2, 2, 3, NULL, 1),
(24, '运动户外', 2, 2, 4, NULL, 1),
-- 二级分类 - 家居生活
(31, '家具', 3, 2, 1, NULL, 1),
(32, '家纺', 3, 2, 2, NULL, 1),
(33, '厨具', 3, 2, 3, NULL, 1),
(34, '收纳整理', 3, 2, 4, NULL, 1);

-- =====================================================
-- 插入商品数据
-- =====================================================
INSERT INTO product (id, name, subtitle, category_id, brand, sku, price, original_price, stock, sales, main_image, description, status, is_hot, is_new, is_recommend) VALUES
-- 手机通讯
(1, 'iPhone 15 Pro Max 256GB', '钛金属设计，A17 Pro芯片，超强性能', 11, 'Apple', 'IPHONE15PM-256', 9999.00, 10999.00, 100, 520, 'https://images.unsplash.com/photo-1695048133142-1a20484d2569?w=400&h=400&fit=crop', 'iPhone 15 Pro Max 采用钛金属设计，搭载 A17 Pro 芯片，带来前所未有的性能体验。配备 4800 万像素主摄像头系统，支持 USB-C 接口。', 1, 1, 1, 1),
(2, '华为 Mate 60 Pro 512GB', '麒麟9000S芯片，卫星通话', 11, 'Huawei', 'HUAWEI-M60P-512', 7999.00, 8499.00, 150, 380, 'https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=400&h=400&fit=crop', '华为 Mate 60 Pro 搭载麒麟9000S芯片，支持卫星通话功能，昆仑玻璃面板，超可靠的使用体验。', 1, 1, 1, 1),
(3, '小米14 Ultra 16GB+512GB', '徕卡影像系统，骁龙8Gen3', 11, 'Xiaomi', 'MI14U-16-512', 6499.00, 6999.00, 200, 290, 'https://images.unsplash.com/photo-1598327105666-5b89351aff97?w=400&h=400&fit=crop', '小米14 Ultra 采用徕卡专业影像系统，搭载第三代骁龙8移动平台，带来顶级影像体验。', 1, 0, 1, 1),

-- 电脑办公
(4, 'MacBook Pro 14英寸 M3 Pro', '专业级性能，续航持久', 12, 'Apple', 'MBP14-M3PRO', 16999.00, 17999.00, 50, 150, 'https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=400&h=400&fit=crop', 'MacBook Pro 14英寸搭载 M3 Pro 芯片，提供专业级性能和超长续航，Liquid Retina XDR 显示屏。', 1, 1, 0, 1),
(5, 'ThinkPad X1 Carbon Gen 11', '商务旗舰，轻薄便携', 12, 'Lenovo', 'TPX1C-G11', 12999.00, 14999.00, 80, 120, 'https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=400&h=400&fit=crop', 'ThinkPad X1 Carbon 第11代，采用13代英特尔酷睿处理器，超轻薄设计，顶级商务体验。', 1, 0, 0, 1),
(6, '联想小新Pro 16 2024', '高性能轻薄本，2.5K屏幕', 12, 'Lenovo', 'LEGION-PRO16', 5999.00, 6499.00, 120, 280, 'https://images.unsplash.com/photo-1525547719571-a2d4ac8945e2?w=400&h=400&fit=crop', '联想小新Pro 16 2024款，搭载最新处理器，2.5K高刷屏幕，高颜值设计。', 1, 0, 1, 0),

-- 智能穿戴
(7, 'Apple Watch Series 9', '智能健康监测，全天候显示', 13, 'Apple', 'AW-S9-45', 3299.00, 3499.00, 200, 450, 'https://images.unsplash.com/photo-1546868871-7041f2a55e12?w=400&h=400&fit=crop', 'Apple Watch Series 9 配备全新 S9 芯片，更强大的健康监测功能，全天候显示屏幕。', 1, 1, 1, 1),
(8, '华为 Watch GT 4', '两周超长续航，专业运动监测', 13, 'Huawei', 'HW-GT4-46', 1488.00, 1688.00, 300, 620, 'https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400&h=400&fit=crop', '华为 Watch GT 4 支持两周超长续航，100+运动模式，专业健康监测。', 1, 1, 0, 1),

-- 影音设备
(9, 'Sony WH-1000XM5 降噪耳机', '行业领先降噪，极致音质', 14, 'Sony', 'SONY-XM5', 2299.00, 2699.00, 150, 380, 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400&h=400&fit=crop', 'Sony WH-1000XM5 无线降噪耳机，行业领先的降噪技术，30小时续航，舒适佩戴。', 1, 1, 0, 1),
(10, 'AirPods Pro 2代', 'H2芯片，自适应降噪', 14, 'Apple', 'APP-2', 1899.00, 1999.00, 250, 820, 'https://images.unsplash.com/photo-1606220588913-b3aacb4d2f46?w=400&h=400&fit=crop', 'AirPods Pro 第二代搭载 H2 芯片，自适应降噪，空间音频，MagSafe 充电盒。', 1, 1, 0, 1),

-- 男装
(11, '商务休闲纯棉衬衫', '免烫抗皱，修身版型', 21, 'Uniqlo', 'SHIRT-M-001', 199.00, 299.00, 500, 1200, 'https://images.unsplash.com/photo-1596755094514-f87e34085b2c?w=400&h=400&fit=crop', '高品质纯棉材质，免烫抗皱处理，商务休闲两相宜，多色可选。', 1, 0, 0, 0),
(12, '男士羽绒服中长款', '90%白鹅绒，防风保暖', 21, 'TheNorthFace', 'DOWN-M-001', 1599.00, 2199.00, 100, 350, 'https://images.unsplash.com/photo-1544923246-77307dd628b5?w=400&h=400&fit=crop', '采用90%白鹅绒填充，防风防水面料，-20℃保暖无压力。', 1, 1, 1, 1),

-- 女装
(13, '法式优雅连衣裙', '复古印花，显瘦版型', 22, 'ZARA', 'DRESS-W-001', 459.00, 599.00, 150, 480, 'https://images.unsplash.com/photo-1595777457583-95e059d581b8?w=400&h=400&fit=crop', '法式复古印花设计，优雅显瘦版型，适合多种场合穿着。', 1, 0, 1, 1),
(14, '羊毛大衣女士', '双面呢设计，高端定制', 22, 'MaxMara', 'COAT-W-001', 3999.00, 5999.00, 30, 85, 'https://images.unsplash.com/photo-1539533018447-63fcce2678e3?w=400&h=400&fit=crop', '采用优质羊毛面料，双面呢工艺，经典版型，高端大气。', 1, 0, 0, 1),

-- 家具
(15, '北欧实木餐桌椅组合', '白橡木材质，简约设计', 31, 'IKEA', 'TABLE-SET-001', 2999.00, 3999.00, 20, 45, 'https://images.unsplash.com/photo-1617806118233-18e1de247200?w=400&h=400&fit=crop', '北欧风格实木餐桌椅组合，采用进口白橡木，环保水性漆，一桌四椅。', 1, 0, 0, 1),
(16, '人体工学办公椅', '可调节腰托，透气网布', 31, 'Herman Miller', 'CHAIR-001', 4599.00, 5999.00, 50, 120, 'https://images.unsplash.com/photo-1580480055273-228ff5388ef8?w=400&h=400&fit=crop', '人体工学设计，多维度调节，透气网布材质，久坐不累。', 1, 1, 0, 1),

-- 厨具
(17, '德国进口不锈钢刀具套装', '一体成型，锋利耐用', 33, 'WMF', 'KNIFE-SET-001', 1299.00, 1699.00, 80, 210, 'https://images.unsplash.com/photo-1593618998160-e34014e67546?w=400&h=400&fit=crop', '德国进口不锈钢材质，一体成型工艺，持久锋利，配套刀架。', 1, 0, 0, 1),
(18, '铸铁珐琅锅3.5L', '法国工艺，均匀导热', 33, 'Le Creuset', 'POT-001', 2399.00, 2999.00, 40, 95, 'https://images.unsplash.com/photo-1585442245468-a88f0f5c75a5?w=400&h=400&fit=crop', '法国进口铸铁珐琅锅，均匀导热，适用于各种炉具，经典圆形设计。', 1, 0, 1, 1),

-- 美妆个护
(19, '精华液30ml', '抗老紧致，深层滋养', 4, 'SK-II', 'SERUM-001', 1590.00, 1890.00, 100, 560, 'https://images.unsplash.com/photo-1620916566398-39f1143ab7be?w=400&h=400&fit=crop', '蕴含高浓度PITERA™精华，深层滋养肌肤，改善细纹，提升肌肤光泽。', 1, 1, 0, 1),
(20, '口红礼盒套装', '六色经典色号，滋润不干', 4, 'Dior', 'LIPSTICK-SET', 2999.00, 3599.00, 60, 280, 'https://images.unsplash.com/photo-1586495777744-4413f21062fa?w=400&h=400&fit=crop', 'Dior经典口红六件套，涵盖日常通勤到晚宴派对所需色号，滋润持久。', 1, 1, 1, 1);

-- =====================================================
-- 插入管理员用户
-- =====================================================
INSERT INTO user (username, password, email, phone, nickname, status, role) VALUES
('admin', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW', 'admin@ecommerce.com', '13800000000', '系统管理员', 1, 'admin');
-- 注：密码为 'password' 的BCrypt加密结果

-- 输出初始化完成信息
SELECT CONCAT('示例数据初始化完成：插入 ', (SELECT COUNT(*) FROM category), ' 个分类，', (SELECT COUNT(*) FROM product), ' 个商品') AS message;
