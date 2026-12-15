-- 种子数据：10 个角色 + 超管用户 + 完整菜单权限树

-- ==================== 角色 ====================
INSERT INTO `sys_role` (`role_name`, `role_code`, `description`, `status`) VALUES
('系统管理员', 'admin', '系统超级管理员，拥有所有权限', 1),
('实验室主任', 'lab_director', '实验室主任，审核报告、管理实验室资源', 1),
('检测组长', 'test_leader', '检测组长，一级审核报告、管理本组任务', 1),
('检测员', 'tester', '检测员，执行检测任务、补充实验数据', 1),
('收样员', 'receiver', '收样员，样品接收、喷码、入库', 1),
('排配员', 'scheduler', '排配员，设备排配、任务调度', 1),
('报告编制员', 'report_editor', '报告编制员，生成和编辑报告', 1),
('报告审核员', 'report_reviewer', '报告审核员，二级审核报告', 1),
('质量管理员', 'quality_manager', '质量管理员，质控规则管理、异常处理', 1),
('客户', 'customer', '客户，提交报检单、查看报告', 1);

-- ==================== 菜单 ====================
-- 一级目录
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `path`, `component`, `icon`, `sort_order`, `menu_type`, `permission_code`, `hidden`) VALUES
(1, 0, '工作台', '/dashboard', 'dashboard/index', 'Monitor', 1, 1, NULL, 0),
(2, 0, '系统管理', '/sys', NULL, 'Setting', 99, 0, NULL, 0),
-- 系统管理子菜单
(21, 2, '用户管理', '/sys/user', 'user/index', 'User', 1, 1, 'sys:user:list', 0),
(22, 2, '角色管理', '/sys/role', 'role/index', 'UserFilled', 2, 1, 'sys:role:list', 0),
(23, 2, '菜单权限', '/sys/menu', 'menu/index', 'Menu', 3, 1, 'sys:menu:list', 0),
(24, 2, '部门管理', '/sys/dept', 'dept/index', 'OfficeBuilding', 4, 1, 'sys:dept:list', 0),
(25, 2, '审计日志', '/sys/audit-log', 'audit/index', 'Document', 5, 1, 'sys:audit:list', 0),
-- 用户管理按钮权限
(210, 21, '查询用户', NULL, NULL, NULL, 1, 2, 'sys:user:query', 0),
(211, 21, '新增用户', NULL, NULL, NULL, 2, 2, 'sys:user:add', 0),
(212, 21, '编辑用户', NULL, NULL, NULL, 3, 2, 'sys:user:edit', 0),
(213, 21, '删除用户', NULL, NULL, NULL, 4, 2, 'sys:user:delete', 0),
(214, 21, '分配角色', NULL, NULL, NULL, 5, 2, 'sys:user:role', 0),
-- 角色管理按钮权限
(220, 22, '查询角色', NULL, NULL, NULL, 1, 2, 'sys:role:query', 0),
(221, 22, '新增角色', NULL, NULL, NULL, 2, 2, 'sys:role:add', 0),
(222, 22, '编辑角色', NULL, NULL, NULL, 3, 2, 'sys:role:edit', 0),
(223, 22, '删除角色', NULL, NULL, NULL, 4, 2, 'sys:role:delete', 0),
(224, 22, '分配菜单', NULL, NULL, NULL, 5, 2, 'sys:role:menu', 0),
-- 菜单权限按钮权限
(230, 23, '查询菜单', NULL, NULL, NULL, 1, 2, 'sys:menu:query', 0),
(231, 23, '新增菜单', NULL, NULL, NULL, 2, 2, 'sys:menu:add', 0),
(232, 23, '编辑菜单', NULL, NULL, NULL, 3, 2, 'sys:menu:edit', 0),
(233, 23, '删除菜单', NULL, NULL, NULL, 4, 2, 'sys:menu:delete', 0),
-- 部门管理按钮权限
(240, 24, '查询部门', NULL, NULL, NULL, 1, 2, 'sys:dept:query', 0),
(241, 24, '新增部门', NULL, NULL, NULL, 2, 2, 'sys:dept:add', 0),
(242, 24, '编辑部门', NULL, NULL, NULL, 3, 2, 'sys:dept:edit', 0),
(243, 24, '删除部门', NULL, NULL, NULL, 4, 2, 'sys:dept:delete', 0);

-- ==================== 超管用户（密码：admin123） ====================
-- BCrypt($2a$10$...) for "admin123"
INSERT INTO `sys_user` (`username`, `password`, `real_name`, `email`, `status`) VALUES
('admin', '$2a$10$RdB7WdrsjiLyLUhpi.sBVeJhgXn//In98Rl4TbcYkATEEHW3tMxWa', '系统管理员', 'admin@lims.com', 1);

-- ==================== 超管角色分配 ====================
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES
(1, 1);

-- ==================== 超管菜单权限（所有菜单） ====================
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT 1, id FROM sys_menu;

-- ==================== 默认部门 ====================
INSERT INTO `sys_dept` (`id`, `parent_id`, `dept_name`, `dept_code`, `sort_order`) VALUES
(1, 0, '新能源实验室', 'LAB', 1),
(2, 1, '充放电检测组', 'CHARGE_DISCHARGE', 1),
(3, 1, '安全检测组', 'SAFETY', 2),
(4, 1, '综合管理组', 'ADMIN', 3);