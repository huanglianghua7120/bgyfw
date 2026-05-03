-- 用户表
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    code VARCHAR(50) UNIQUE NOT NULL,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE,
    phone VARCHAR(20),
    status INTEGER DEFAULT 1, -- 1: 启用, 0: 禁用
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 角色表
CREATE TABLE roles (
    id SERIAL PRIMARY KEY,
    code VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(50) UNIQUE NOT NULL,
    description VARCHAR(200),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 权限表
CREATE TABLE permissions (
    id SERIAL PRIMARY KEY,
    code VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(200),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 菜单表
CREATE TABLE menus (
    id SERIAL PRIMARY KEY,
    code VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(50) NOT NULL,
    path VARCHAR(100) UNIQUE NOT NULL,
    icon VARCHAR(50),
    parent_code VARCHAR(50),
    order_num INTEGER DEFAULT 0,
    status INTEGER DEFAULT 1, -- 1: 显示, 0: 隐藏
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 用户-角色关联表
CREATE TABLE user_roles (
    id SERIAL PRIMARY KEY,
    user_code VARCHAR(50) NOT NULL,
    role_code VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_code, role_code)
);

-- 角色-权限关联表
CREATE TABLE role_permissions (
    id SERIAL PRIMARY KEY,
    role_code VARCHAR(50) NOT NULL,
    permission_code VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(role_code, permission_code)
);

-- 角色-菜单关联表
CREATE TABLE role_menus (
    id SERIAL PRIMARY KEY,
    role_code VARCHAR(50) NOT NULL,
    menu_code VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(role_code, menu_code)
);

-- 模板表
CREATE TABLE templates (
    id SERIAL PRIMARY KEY,
    code VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    file_path VARCHAR(500) NOT NULL,
    file_name VARCHAR(200) NOT NULL,
    file_size BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 菜单-权限关联表
CREATE TABLE menu_permissions (
    id SERIAL PRIMARY KEY,
    menu_code VARCHAR(50) NOT NULL,
    permission_code VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(menu_code, permission_code)
);

-- 预算编制表
CREATE TABLE budget_items (
    id SERIAL PRIMARY KEY,
    code VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    dept_code VARCHAR(50),
    dept_name VARCHAR(100),
    budget_year VARCHAR(4) NOT NULL,
    budget_month VARCHAR(2),
    item_category VARCHAR(100),
    amount DECIMAL(18, 2) DEFAULT 0,
    currency VARCHAR(10) DEFAULT 'CNY',
    description VARCHAR(500),
    status INTEGER DEFAULT 1, -- 1: 草稿, 2: 提交审核, 3: 审核通过, 4: 审核驳回
    template_code VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 功能模板关联表（功能与模板的关联）
CREATE TABLE budget_template_rel (
    id SERIAL PRIMARY KEY,
    function_code VARCHAR(50) NOT NULL,
    function_name VARCHAR(100),
    template_code VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(function_code)
);

-- 插入初始数据
-- 初始角色
INSERT INTO roles (code, name, description) VALUES
('ROLE_ADMIN', '管理员', '系统管理员角色'),
('ROLE_USER', '普通用户', '普通用户角色');

-- 初始权限
INSERT INTO permissions (code, name, description) VALUES
('USER_LIST', '用户列表', '查看用户列表'),
('USER_ADD', '添加用户', '添加新用户'),
('USER_EDIT', '编辑用户', '编辑用户信息'),
('USER_DELETE', '删除用户', '删除用户'),
('ROLE_LIST', '角色列表', '查看角色列表'),
('ROLE_ADD', '添加角色', '添加新角色'),
('ROLE_EDIT', '编辑角色', '编辑角色信息'),
('ROLE_DELETE', '删除角色', '删除角色'),
('PERMISSION_LIST', '权限列表', '查看权限列表'),
('MENU_LIST', '菜单列表', '查看菜单列表'),
('MENU_ADD', '添加菜单', '添加新菜单'),
('MENU_EDIT', '编辑菜单', '编辑菜单信息'),
('MENU_DELETE', '删除菜单', '删除菜单');

-- 初始菜单
INSERT INTO menus (code, name, path, icon, parent_code, order_num) VALUES
('MENU_SYSTEM', '系统管理', '/system', 'settings', NULL, 1),
('MENU_USERS', '用户管理', '/system/users', 'people', 'MENU_SYSTEM', 1),
('MENU_ROLES', '角色管理', '/system/roles', 'supervised_user_circle', 'MENU_SYSTEM', 2),
('MENU_PERMISSIONS', '权限管理', '/system/permissions', 'lock', 'MENU_SYSTEM', 3),
('MENU_MENUS', '菜单管理', '/system/menus', 'menu', 'MENU_SYSTEM', 4),
('MENU_BUDGET', '能源预算管理', '/budget', 'account_balance_wallet', NULL, 2),
('MENU_BUDGET_CREATE', '预算编制', '/budget/create', 'edit', 'MENU_BUDGET', 1),
('MENU_BUDGET_AUDIT', '预算审核', '/budget/audit', 'check_circle', 'MENU_BUDGET', 2),
('MENU_BUDGET_TRACK', '预算执行跟踪', '/budget/track', 'timeline', 'MENU_BUDGET', 3),
('MENU_BUDGET_ADJUST', '预算调整', '/budget/adjust', 'sync', 'MENU_BUDGET', 4),
('MENU_DATA', '数据采集', '/data', 'import_export', NULL, 3),
('MENU_DATA_AUTO', '自动数据采集', '/data/auto', 'sync', 'MENU_DATA', 1),
('MENU_DATA_MANUAL', '手动数据录入', '/data/manual', 'edit', 'MENU_DATA', 2),
('MENU_DATA_TEMPLATE', '模板上传', '/data/template', 'upload', 'MENU_DATA', 3),
('MENU_DATA_VALIDATE', '数据验证', '/data/validate', 'verified', 'MENU_DATA', 4),
('MENU_ANALYSIS', '数据分析', '/analysis', 'analytics', NULL, 4),
('MENU_ANALYSIS_ENERGY', '能耗分析', '/analysis/energy', 'brightness_high', 'MENU_ANALYSIS', 1),
('MENU_ANALYSIS_COST', '成本分析', '/analysis/cost', 'attach_money', 'MENU_ANALYSIS', 2),
('MENU_ANALYSIS_TREND', '趋势分析', '/analysis/trend', 'trending_up', 'MENU_ANALYSIS', 3),
('MENU_ANALYSIS_COMPARE', '对比分析', '/analysis/compare', 'bar_chart', 'MENU_ANALYSIS', 4),
('MENU_REPORT', '报表管理', '/report', 'description', NULL, 5),
('MENU_REPORT_BUDGET', '预算报表', '/report/budget', 'description', 'MENU_REPORT', 1),
('MENU_REPORT_EXECUTE', '执行报表', '/report/execute', 'description', 'MENU_REPORT', 2),
('MENU_REPORT_ANALYSIS', '分析报表', '/report/analysis', 'description', 'MENU_REPORT', 3),
('MENU_REPORT_CUSTOM', '自定义报表', '/report/custom', 'description', 'MENU_REPORT', 4);

-- 初始管理员用户 (密码: admin123)
INSERT INTO users (code, username, password, name, email, status) VALUES
('USER_ADMIN', 'admin', '$2a$10$eG7z6N6YtYj0sX8m9Q7eBu1uX5F1e4a7e8b9c0d1e2f3g4h5i6j7k8l9m0n', '管理员', 'admin@example.com', 1);

-- 关联角色和权限
INSERT INTO role_permissions (role_code, permission_code) VALUES
('ROLE_ADMIN', 'USER_LIST'),
('ROLE_ADMIN', 'USER_ADD'),
('ROLE_ADMIN', 'USER_EDIT'),
('ROLE_ADMIN', 'USER_DELETE'),
('ROLE_ADMIN', 'ROLE_LIST'),
('ROLE_ADMIN', 'ROLE_ADD'),
('ROLE_ADMIN', 'ROLE_EDIT'),
('ROLE_ADMIN', 'ROLE_DELETE'),
('ROLE_ADMIN', 'PERMISSION_LIST'),
('ROLE_ADMIN', 'MENU_LIST'),
('ROLE_ADMIN', 'MENU_ADD'),
('ROLE_ADMIN', 'MENU_EDIT'),
('ROLE_ADMIN', 'MENU_DELETE'),
('ROLE_USER', 'USER_LIST');

-- 关联用户和角色
INSERT INTO user_roles (user_code, role_code) VALUES
('USER_ADMIN', 'ROLE_ADMIN');

-- 关联菜单和权限
INSERT INTO menu_permissions (menu_code, permission_code) VALUES
('MENU_USERS', 'USER_LIST'),
('MENU_ROLES', 'ROLE_LIST'),
('MENU_PERMISSIONS', 'PERMISSION_LIST'),
('MENU_MENUS', 'MENU_LIST');

-- 关联角色和菜单（管理员角色拥有所有菜单权限）
INSERT INTO role_menus (role_code, menu_code) VALUES
('ROLE_ADMIN', 'MENU_SYSTEM'),
('ROLE_ADMIN', 'MENU_USERS'),
('ROLE_ADMIN', 'MENU_ROLES'),
('ROLE_ADMIN', 'MENU_PERMISSIONS'),
('ROLE_ADMIN', 'MENU_MENUS'),
('ROLE_ADMIN', 'MENU_BUDGET'),
('ROLE_ADMIN', 'MENU_BUDGET_CREATE'),
('ROLE_ADMIN', 'MENU_BUDGET_AUDIT'),
('ROLE_ADMIN', 'MENU_BUDGET_TRACK'),
('ROLE_ADMIN', 'MENU_BUDGET_ADJUST'),
('ROLE_ADMIN', 'MENU_DATA'),
('ROLE_ADMIN', 'MENU_DATA_AUTO'),
('ROLE_ADMIN', 'MENU_DATA_MANUAL'),
('ROLE_ADMIN', 'MENU_DATA_VALIDATE'),
('ROLE_ADMIN', 'MENU_ANALYSIS'),
('ROLE_ADMIN', 'MENU_ANALYSIS_ENERGY'),
('ROLE_ADMIN', 'MENU_ANALYSIS_COST'),
('ROLE_ADMIN', 'MENU_ANALYSIS_TREND'),
('ROLE_ADMIN', 'MENU_ANALYSIS_COMPARE'),
('ROLE_ADMIN', 'MENU_REPORT'),
('ROLE_ADMIN', 'MENU_REPORT_BUDGET'),
('ROLE_ADMIN', 'MENU_REPORT_EXECUTE'),
('ROLE_ADMIN', 'MENU_REPORT_ANALYSIS'),
('ROLE_ADMIN', 'MENU_REPORT_CUSTOM');