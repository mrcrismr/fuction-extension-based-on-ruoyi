-- =============================================================
-- RuoYi-Vue-Plus 设备资产监控模块（ruoyi-asset）初始化脚本
-- 本文件整合自 script/sql/tablechange/ 下的全部 SQL 文件
--
-- 全新数据库执行顺序：
--   1) script/sql/ry_vue.sql       框架基础表与初始数据
--   2) script/sql/ry_workflow.sql  工作流表（告警工单流程需要）
--   3) script/sql/asset.sql        本文件（asset 表 + 演示数据 + 菜单字典 + 工单流程）
--   4) script/sql/ry_job.sql       SnailJob 调度表（可选）
--
-- 说明：
--   1. 本脚本会清空并重建 sys_dept / sys_role / sys_user / sys_menu /
--      sys_dict_type / sys_dict_data 等基础演示数据，请在新库上执行；
--   2. 演示账号 admin / hengyuan_admin / hengyuan_ops / jisu_admin /
--      jisu_viewer 的默认密码均为 admin123；
--   3. asset 相关表统一采用 BIGINT 型 del_flag（@TableLogic）和 version（@Version）；
--   4. 执行本文件后，如使用 SnailJob，还需在控制台创建实时落库/小时聚合/日聚合任务。
-- =============================================================

SET NAMES utf8mb4;

-- -------------------------------------------------------------
-- 一、演示租户 / 角色 / 用户数据
-- -------------------------------------------------------------
DELETE FROM sys_role_menu;
DELETE FROM sys_user_role;
DELETE FROM sys_user_post;
DELETE FROM sys_role_dept;
DELETE FROM sys_menu;
DELETE FROM sys_role;
DELETE FROM sys_user;
DELETE FROM sys_post;
DELETE FROM sys_dept;
DELETE FROM sys_dict_data;
DELETE FROM sys_dict_type;
DELETE FROM sys_notice;

-- 租户 + 部门树

INSERT INTO sys_dept (dept_id, parent_id, ancestors, dept_name, dept_category, order_num, leader, phone, email, status, del_flag, create_dept, create_by, create_time, update_by, update_time)
VALUES(1761000000000000100, 0, '0', 'AssetMonitor 云平台', NULL, 0, NULL, '400-888-0000', 'support@assetmonitor.cn', '0', '0', NULL, NULL, SYSDATE(), NULL, NULL);
INSERT INTO sys_dept VALUES(1761000000000000200, 1761000000000000100, '0,1761000000000000100', '恒远智能制造有限公司', NULL, 1, NULL, '13800000001', 'admin@hengyuan.com', '0', '0', 1761000000000000100, NULL, SYSDATE(), NULL, NULL);
INSERT INTO sys_dept VALUES(1761000000000000201, 1761000000000000200, '0,1761000000000000100,1761000000000000200', '一号工厂', NULL, 1, NULL, '', '', '0', '0', 1761000000000000100, NULL, SYSDATE(), NULL, NULL);
INSERT INTO sys_dept VALUES(1761000000000000202, 1761000000000000200, '0,1761000000000000100,1761000000000000200', '二号工厂', NULL, 2, NULL, '', '', '0', '0', 1761000000000000100, NULL, SYSDATE(), NULL, NULL);
INSERT INTO sys_dept VALUES(1761000000000000300, 1761000000000000100, '0,1761000000000000100', '极速云计算有限公司', NULL, 2, NULL, '13800000002', 'admin@jisucloud.com', '0', '0', 1761000000000000100, NULL, SYSDATE(), NULL, NULL);
INSERT INTO sys_dept VALUES(1761000000000000301, 1761000000000000300, '0,1761000000000000100,1761000000000000300', '北京可用区', NULL, 1, NULL, '', '', '0', '0', 1761000000000000100, NULL, SYSDATE(), NULL, NULL);
INSERT INTO sys_dept VALUES(1761000000000000302, 1761000000000000300, '0,1761000000000000100,1761000000000000300', '上海可用区', NULL, 2, NULL, '', '', '0', '0', 1761000000000000100, NULL, SYSDATE(), NULL, NULL);

-- 角色体系

INSERT INTO sys_role (role_id, role_name, role_key, role_sort, data_scope, menu_check_strictly, dept_check_strictly, status, del_flag, create_dept, create_by, create_time, update_by, update_time, remark)
VALUES(1761300000000000001, '平台超级管理员', 'superadmin', 1, 1, 1, 1, '0', '0', 1761000000000000100, 1761100000000000001, SYSDATE(), NULL, NULL, '云平台运营方超管，可管理所有租户和全局配置');
INSERT INTO sys_role VALUES(1761300000000000002, '租户管理员', 'tenant_admin', 2, 4, 1, 1, '0', '0', 1761000000000000100, 1761100000000000001, SYSDATE(), NULL, NULL, '企业租户管理员，可管理本企业全部设备和人员');
INSERT INTO sys_role VALUES(1761300000000000003, '运维工程师', 'ops_engineer', 3, 3, 1, 1, '0', '0', 1761000000000000100, 1761100000000000001, SYSDATE(), NULL, NULL, '负责设备日常运维和告警处理');
INSERT INTO sys_role VALUES(1761300000000000004, '只读观察员', 'observer', 4, 5, 1, 1, '0', '0', 1761000000000000100, 1761100000000000001, SYSDATE(), NULL, NULL, '只能查看能耗数据，不能修改');

-- 用户账号（默认密码 admin123）

INSERT INTO sys_user (user_id, dept_id, user_name, nick_name, user_type, email, phone_number, gender, avatar, password, status, del_flag, login_ip, login_date, create_dept, create_by, create_time, update_by, update_time, remark)
VALUES(1761100000000000001, 1761000000000000100, 'admin', '平台超级管理员', 'sys_user', 'admin@assetmonitor.cn', '13800000000', '1', NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', NULL, NULL, 1761000000000000100, 1761100000000000001, SYSDATE(), NULL, NULL, '平台超管，可管理所有租户');
INSERT INTO sys_user VALUES(1761100000000000002, 1761000000000000200, 'hengyuan_admin', '恒远租户管理员', 'sys_user', 'admin@hengyuan.com', '13800000001', '0', NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', NULL, NULL, 1761000000000000100, 1761100000000000001, SYSDATE(), NULL, NULL, '恒远智造租户管理员');
INSERT INTO sys_user VALUES(1761100000000000003, 1761000000000000201, 'hengyuan_ops', '恒远运维小张', 'sys_user', 'ops@hengyuan.com', '13800000011', '0', NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', NULL, NULL, 1761000000000000100, 1761100000000000001, SYSDATE(), NULL, NULL, '恒远智造一号工厂运维');
INSERT INTO sys_user VALUES(1761100000000000004, 1761000000000000300, 'jisu_admin', '极速租户管理员', 'sys_user', 'admin@jisucloud.com', '13800000002', '0', NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', NULL, NULL, 1761000000000000100, 1761100000000000001, SYSDATE(), NULL, NULL, '极速云计算租户管理员');
INSERT INTO sys_user VALUES(1761100000000000005, 1761000000000000301, 'jisu_viewer', '极速观察员小李', 'sys_user', 'viewer@jisucloud.com', '13800000022', '1', NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', NULL, NULL, 1761000000000000100, 1761100000000000001, SYSDATE(), NULL, NULL, '极速北京可用区只读观察员');

-- 用户与角色关联
INSERT INTO sys_user_role VALUES (1761100000000000001, 1761300000000000001);
INSERT INTO sys_user_role VALUES (1761100000000000002, 1761300000000000002);
INSERT INTO sys_user_role VALUES (1761100000000000003, 1761300000000000003);
INSERT INTO sys_user_role VALUES (1761100000000000004, 1761300000000000002);
INSERT INTO sys_user_role VALUES (1761100000000000005, 1761300000000000004);

-- -------------------------------------------------------------
-- 二、菜单与按钮权限
-- -------------------------------------------------------------
-- 一级目录
insert into sys_menu values(1761400000000000001, '设备管理', 0, 1, 'asset', null, '', 'N', 'Y', 'M', '0', '0', '', 'cpu', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '设备管理目录');
insert into sys_menu values(1761400000000000002, '能耗监测', 0, 2, 'energy', null, '', 'N', 'Y', 'M', '0', '0', '', 'chart', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '能耗监测目录');
insert into sys_menu values(1761400000000000003, '告警中心', 0, 3, 'alarm', null, '', 'N', 'Y', 'M', '0', '0', '', 'message', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '告警中心目录');
insert into sys_menu values(1761400000000000004, '工单中心', 0, 4, 'workorder', null, '', 'N', 'Y', 'M', '0', '0', '', 'form', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '工单中心目录');
insert into sys_menu values(1761400000000000005, '系统管理', 0, 5, 'system', null, '', 'N', 'Y', 'M', '0', '0', '', 'system', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '系统管理目录');
insert into sys_menu values(1761400000000000006, '系统监控', 0, 6, 'monitor', null, '', 'N', 'Y', 'M', '0', '0', '', 'monitor', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '系统监控目录');
insert into sys_menu values(1761400000000000007, '系统工具', 0, 7, 'tool', null, '', 'N', 'Y', 'M', '0', '0', '', 'tool', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '系统工具目录');

-- 系统管理 / 系统监控 / 系统工具 菜单

insert into sys_menu values(1761400000000000100, '成员管理', 1761400000000000005, 1, 'user', 'system/user/index', '', 'N', 'Y', 'C', '0', '0', 'system:user:list', 'user', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '用户管理菜单');
insert into sys_menu values(1761400000000000101, '角色权限', 1761400000000000005, 2, 'role', 'system/role/index', '', 'N', 'Y', 'C', '0', '0', 'system:role:list', 'peoples', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '角色管理菜单');
insert into sys_menu values(1761400000000000102, '菜单管理', 1761400000000000005, 3, 'menu', 'system/menu/index', '', 'N', 'Y', 'C', '0', '0', 'system:menu:list', 'tree-table', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '菜单管理菜单');
insert into sys_menu values(1761400000000000103, '租户管理', 1761400000000000005, 4, 'dept', 'system/dept/index', '', 'N', 'Y', 'C', '0', '0', 'system:dept:list', 'tree', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '部门管理菜单');
insert into sys_menu values(1761400000000000104, '岗位设置', 1761400000000000005, 5, 'post', 'system/post/index', '', 'N', 'Y', 'C', '0', '0', 'system:post:list', 'post', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '岗位管理菜单');
insert into sys_menu values(1761400000000000105, '字典管理', 1761400000000000005, 6, 'dict', 'system/dict/index', '', 'N', 'Y', 'C', '0', '0', 'system:dict:list', 'dict', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '字典管理菜单');
insert into sys_menu values(1761400000000000106, '参数设置', 1761400000000000005, 7, 'config', 'system/config/index', '', 'N', 'Y', 'C', '0', '0', 'system:config:list', 'edit', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '参数设置菜单');
insert into sys_menu values(1761400000000000107, '通知公告', 1761400000000000005, 8, 'notice', 'system/notice/index', '', 'N', 'Y', 'C', '0', '0', 'system:notice:list', 'message', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '通知公告菜单');
insert into sys_menu values(1761400000000000118, '文件管理', 1761400000000000005, 9, 'oss', 'system/oss/index', '', 'N', 'Y', 'C', '0', '0', 'system:oss:list', 'upload', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '文件管理菜单');
insert into sys_menu values(1761400000000000123, '客户端管理', 1761400000000000005, 10, 'client', 'system/client/index', '', 'N', 'Y', 'C', '0', '0', 'system:client:list', 'international', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '客户端管理菜单');
insert into sys_menu values(1761400000000000108, '日志管理', 1761400000000000005, 11, 'log', '', '', 'N', 'Y', 'M', '0', '0', '', 'log', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '日志管理菜单');
insert into sys_menu values(1761400000000000117, 'Admin监控', 1761400000000000006, 11, 'Admin', 'monitor/admin/index', '', 'N', 'Y', 'C', '0', '0', 'monitor:admin:list', 'dashboard', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, 'Admin监控菜单');
insert into sys_menu values(1761400000000000120, '任务调度中心', 1761400000000000006, 4, 'snailjob', 'monitor/snailjob/index', '', 'N', 'Y', 'C', '0', '0', 'monitor:snailjob:list', 'job', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, 'SnailJob控制台菜单');
insert into sys_menu values(1761400000000000121, 'AI控制台', 1761400000000000006, 3, 'snailai', 'monitor/snailai/index', '', 'N', 'Y', 'C', '0', '0', 'monitor:snailai:list', 'checkbox', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, 'AI控制台菜单');
insert into sys_menu values(1761400000000000109, '在线用户', 1761400000000000006, 1, 'online', 'monitor/online/index', '', 'N', 'Y', 'C', '0', '0', 'monitor:online:list', 'online', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '在线用户菜单');
insert into sys_menu values(1761400000000000113, '缓存监控', 1761400000000000006, 2, 'cache', 'monitor/cache/index', '', 'N', 'Y', 'C', '0', '0', 'monitor:cache:list', 'redis', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '缓存监控菜单');
insert into sys_menu values(1761400000000000115, '代码生成', 1761400000000000007, 2, 'gen', 'tool/gen/index', '', 'N', 'Y', 'C', '0', '0', 'tool:gen:list', 'code', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '代码生成菜单');

-- 系统管理 / 系统监控 按钮

insert into sys_menu values(1761400000000010061, '成员查询', 1761400000000000100, 1, '', '', '', 'N', 'Y', 'F', '0', '0', 'system:user:query', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010062, '成员新增', 1761400000000000100, 2, '', '', '', 'N', 'Y', 'F', '0', '0', 'system:user:add', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010063, '成员修改', 1761400000000000100, 3, '', '', '', 'N', 'Y', 'F', '0', '0', 'system:user:edit', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010064, '成员删除', 1761400000000000100, 4, '', '', '', 'N', 'Y', 'F', '0', '0', 'system:user:remove', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010065, '成员导出', 1761400000000000100, 5, '', '', '', 'N', 'Y', 'F', '0', '0', 'system:user:export', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010066, '成员导入', 1761400000000000100, 6, '', '', '', 'N', 'Y', 'F', '0', '0', 'system:user:import', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010067, '重置密码', 1761400000000000100, 7, '', '', '', 'N', 'Y', 'F', '0', '0', 'system:user:resetPwd', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010068, '角色查询', 1761400000000000101, 1, '', '', '', 'N', 'Y', 'F', '0', '0', 'system:role:query', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010069, '角色新增', 1761400000000000101, 2, '', '', '', 'N', 'Y', 'F', '0', '0', 'system:role:add', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010070, '角色修改', 1761400000000000101, 3, '', '', '', 'N', 'Y', 'F', '0', '0', 'system:role:edit', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010071, '角色删除', 1761400000000000101, 4, '', '', '', 'N', 'Y', 'F', '0', '0', 'system:role:remove', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010072, '角色导出', 1761400000000000101, 5, '', '', '', 'N', 'Y', 'F', '0', '0', 'system:role:export', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010073, '菜单查询', 1761400000000000102, 1, '', '', '', 'N', 'Y', 'F', '0', '0', 'system:menu:query', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010074, '菜单新增', 1761400000000000102, 2, '', '', '', 'N', 'Y', 'F', '0', '0', 'system:menu:add', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010075, '菜单修改', 1761400000000000102, 3, '', '', '', 'N', 'Y', 'F', '0', '0', 'system:menu:edit', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010076, '菜单删除', 1761400000000000102, 4, '', '', '', 'N', 'Y', 'F', '0', '0', 'system:menu:remove', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010077, '部门查询', 1761400000000000103, 1, '', '', '', 'N', 'Y', 'F', '0', '0', 'system:dept:query', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010078, '部门新增', 1761400000000000103, 2, '', '', '', 'N', 'Y', 'F', '0', '0', 'system:dept:add', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010079, '部门修改', 1761400000000000103, 3, '', '', '', 'N', 'Y', 'F', '0', '0', 'system:dept:edit', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010080, '部门删除', 1761400000000000103, 4, '', '', '', 'N', 'Y', 'F', '0', '0', 'system:dept:remove', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010081, '岗位查询', 1761400000000000104, 1, '', '', '', 'N', 'Y', 'F', '0', '0', 'system:post:query', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010082, '岗位新增', 1761400000000000104, 2, '', '', '', 'N', 'Y', 'F', '0', '0', 'system:post:add', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010083, '岗位修改', 1761400000000000104, 3, '', '', '', 'N', 'Y', 'F', '0', '0', 'system:post:edit', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010084, '岗位删除', 1761400000000000104, 4, '', '', '', 'N', 'Y', 'F', '0', '0', 'system:post:remove', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010085, '岗位导出', 1761400000000000104, 5, '', '', '', 'N', 'Y', 'F', '0', '0', 'system:post:export', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010086, '字典查询', 1761400000000000105, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'system:dict:query', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010087, '字典新增', 1761400000000000105, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'system:dict:add', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010088, '字典修改', 1761400000000000105, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'system:dict:edit', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010089, '字典删除', 1761400000000000105, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'system:dict:remove', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010090, '字典导出', 1761400000000000105, 5, '#', '', '', 'N', 'Y', 'F', '0', '0', 'system:dict:export', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010091, '参数查询', 1761400000000000106, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'system:config:query', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010092, '参数新增', 1761400000000000106, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'system:config:add', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010093, '参数修改', 1761400000000000106, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'system:config:edit', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010094, '参数删除', 1761400000000000106, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'system:config:remove', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010095, '参数导出', 1761400000000000106, 5, '#', '', '', 'N', 'Y', 'F', '0', '0', 'system:config:export', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010096, '公告查询', 1761400000000000107, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'system:notice:query', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010097, '公告新增', 1761400000000000107, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'system:notice:add', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010098, '公告修改', 1761400000000000107, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'system:notice:edit', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010099, '公告删除', 1761400000000000107, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'system:notice:remove', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010100, '操作查询', 1761400000000000500, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'monitor:operlog:query', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010101, '操作删除', 1761400000000000500, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'monitor:operlog:remove', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010102, '日志导出', 1761400000000000500, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'monitor:operlog:export', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010103, '登录查询', 1761400000000000501, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'monitor:logininfo:query', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010104, '登录删除', 1761400000000000501, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'monitor:logininfo:remove', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010105, '日志导出', 1761400000000000501, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'monitor:logininfo:export', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010106, '账户解锁', 1761400000000000501, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'monitor:logininfo:unlock', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010107, '在线查询', 1761400000000000109, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'monitor:online:query', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010108, '批量强退', 1761400000000000109, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'monitor:online:batchLogout', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010109, '单条强退', 1761400000000000109, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'monitor:online:forceLogout', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010110, '生成查询', 1761400000000000115, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'tool:gen:query', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010111, '生成修改', 1761400000000000115, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'tool:gen:edit', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010112, '生成删除', 1761400000000000115, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'tool:gen:remove', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010113, '导入代码', 1761400000000000115, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'tool:gen:import', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010114, '预览代码', 1761400000000000115, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'tool:gen:preview', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010115, '生成代码', 1761400000000000115, 5, '#', '', '', 'N', 'Y', 'F', '0', '0', 'tool:gen:code', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010116, '文件查询', 1761400000000000118, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'system:oss:query', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010117, '文件上传', 1761400000000000118, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'system:oss:upload', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010118, '文件下载', 1761400000000000118, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'system:oss:download', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010119, '文件删除', 1761400000000000118, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'system:oss:remove', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010120, '配置列表', 1761400000000000118, 5, '#', '', '', 'N', 'Y', 'F', '0', '0', 'system:ossConfig:list', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010121, '配置添加', 1761400000000000118, 6, '#', '', '', 'N', 'Y', 'F', '0', '0', 'system:ossConfig:add', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010122, '配置编辑', 1761400000000000118, 6, '#', '', '', 'N', 'Y', 'F', '0', '0', 'system:ossConfig:edit', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010123, '配置删除', 1761400000000000118, 6, '#', '', '', 'N', 'Y', 'F', '0', '0', 'system:ossConfig:remove', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000000500, '操作日志', 1761400000000000108, 1, 'operlog', 'monitor/operlog/index', '', 'N', 'Y', 'C', '0', '0', 'monitor:operlog:list', 'form', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '操作日志菜单');
insert into sys_menu values(1761400000000000501, '登录日志', 1761400000000000108, 2, 'logininfo', 'monitor/logininfo/index', '', 'N', 'Y', 'C', '0', '0', 'monitor:logininfo:list', 'logininfo', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '登录日志菜单');

-- 设备台账 / 设备分组 / 固件管理（挂在「设备管理」目录下）

insert into sys_menu values(1761400000000001012, '设备台账', 1761400000000000001, 1, 'device', 'asset/device/index', '', 'N', 'Y', 'C', '0', '0', 'asset:device:list', 'list', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '设备台账菜单');
insert into sys_menu values(1761400000000010124, '设备查询', 1761400000000001012, 1, '', '', '', 'N', 'Y', 'F', '0', '0', 'asset:device:query',  '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010125, '设备新增', 1761400000000001012, 2, '', '', '', 'N', 'Y', 'F', '0', '0', 'asset:device:add',    '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010126, '设备修改', 1761400000000001012, 3, '', '', '', 'N', 'Y', 'F', '0', '0', 'asset:device:edit',   '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010127, '设备删除', 1761400000000001012, 4, '', '', '', 'N', 'Y', 'F', '0', '0', 'asset:device:remove', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010128, '设备导出', 1761400000000001012, 5, '', '', '', 'N', 'Y', 'F', '0', '0', 'asset:device:export', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000001013, '设备分组', 1761400000000000001, 2, 'group', 'asset/group/index', '', 'N', 'Y', 'C', '0', '0', 'asset:group:list', 'tree', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '设备分组菜单');
insert into sys_menu values(1761400000000010129, '分组查询', 1761400000000001013, 1, '', '', '', 'N', 'Y', 'F', '0', '0', 'asset:group:query',  '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010130, '分组新增', 1761400000000001013, 2, '', '', '', 'N', 'Y', 'F', '0', '0', 'asset:group:add',    '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010131, '分组修改', 1761400000000001013, 3, '', '', '', 'N', 'Y', 'F', '0', '0', 'asset:group:edit',   '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010132, '分组删除', 1761400000000001013, 4, '', '', '', 'N', 'Y', 'F', '0', '0', 'asset:group:remove', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010133, '分组导出', 1761400000000001013, 5, '', '', '', 'N', 'Y', 'F', '0', '0', 'asset:group:export', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000001014, '固件管理', 1761400000000000001, 3, 'firmware', 'asset/firmware/index', '', 'N', 'Y', 'C', '0', '0', 'asset:firmware:list', 'upload', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '固件管理菜单');
insert into sys_menu values(1761400000000010134, '固件查询', 1761400000000001014, 1, '', '', '', 'N', 'Y', 'F', '0', '0', 'asset:firmware:query',  '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010135, '固件新增', 1761400000000001014, 2, '', '', '', 'N', 'Y', 'F', '0', '0', 'asset:firmware:add',    '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010136, '固件修改', 1761400000000001014, 3, '', '', '', 'N', 'Y', 'F', '0', '0', 'asset:firmware:edit',   '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010137, '固件删除', 1761400000000001014, 4, '', '', '', 'N', 'Y', 'F', '0', '0', 'asset:firmware:remove', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010138, '固件导出', 1761400000000001014, 5, '', '', '', 'N', 'Y', 'F', '0', '0', 'asset:firmware:export', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');

-- 当前告警 / 告警规则（挂在「告警中心」目录下）

insert into sys_menu values(1761400000000001015, '当前告警', 1761400000000000003, 1, 'alarm', 'asset/alarm/index', '', 'N', 'Y', 'C', '0', '0', 'asset:alarm:list', 'list', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '当前告警菜单');
insert into sys_menu values(1761400000000010139, '告警查询', 1761400000000001015, 1, '', '', '', 'N', 'Y', 'F', '0', '0', 'asset:alarm:query', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010140, '告警处理', 1761400000000001015, 2, '', '', '', 'N', 'Y', 'F', '0', '0', 'asset:alarm:edit',   '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010145, '告警导出', 1761400000000001015, 3, '', '', '', 'N', 'Y', 'F', '0', '0', 'asset:alarm:export', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000001016, '告警规则', 1761400000000000003, 2, 'rule', 'asset/alarmRule/index', '', 'N', 'Y', 'C', '0', '0', 'asset:alarmRule:list', 'edit', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '告警规则菜单');
insert into sys_menu values(1761400000000010141, '规则查询', 1761400000000001016, 1, '', '', '', 'N', 'Y', 'F', '0', '0', 'asset:alarmRule:query',  '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010142, '规则新增', 1761400000000001016, 2, '', '', '', 'N', 'Y', 'F', '0', '0', 'asset:alarmRule:add',    '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010143, '规则修改', 1761400000000001016, 3, '', '', '', 'N', 'Y', 'F', '0', '0', 'asset:alarmRule:edit',   '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010144, '规则删除', 1761400000000001016, 4, '', '', '', 'N', 'Y', 'F', '0', '0', 'asset:alarmRule:remove', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010146, '规则导出', 1761400000000001016, 5, '', '', '', 'N', 'Y', 'F', '0', '0', 'asset:alarmRule:export', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');

-- 能耗诊断（挂在「能耗监测」目录下）

insert into sys_menu values(1761400000000001017, '能耗诊断', 1761400000000000002, 4, 'diagnose', 'asset/energy/diagnose/index', '', 'N', 'Y', 'C', '0', '0', 'asset:energy:diagnose', 'chart', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '能耗诊断菜单');

-- 工单审批（挂在「工单中心」目录下）
insert into sys_menu values(1761400000000001010, '工单审批', 1761400000000000004, 1, 'approval', 'asset/approval/index', '', 'N', 'Y', 'C', '0', '0', 'asset:approval:list', 'guide', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '工单审批菜单');
insert into sys_menu values(1761400000000010051, '工单查询', 1761400000000001010, 1, '', '', '', 'N', 'Y', 'F', '0', '0', 'workorder:approval:query',  '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010052, '工单新增', 1761400000000001010, 2, '', '', '', 'N', 'Y', 'F', '0', '0', 'workorder:approval:add',    '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010053, '工单修改', 1761400000000001010, 3, '', '', '', 'N', 'Y', 'F', '0', '0', 'workorder:approval:edit',   '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010054, '工单删除', 1761400000000001010, 4, '', '', '', 'N', 'Y', 'F', '0', '0', 'workorder:approval:remove', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1761400000000010055, '工单导出', 1761400000000001010, 5, '', '', '', 'N', 'Y', 'F', '0', '0', 'workorder:approval:export', '#', '', '', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');

-- 角色菜单授权
-- 平台超级管理员 / 租户管理员 / 运维工程师：全部菜单
INSERT IGNORE INTO sys_role_menu SELECT 1761300000000000001, menu_id FROM sys_menu;
INSERT IGNORE INTO sys_role_menu SELECT 1761300000000000002, menu_id FROM sys_menu;
INSERT IGNORE INTO sys_role_menu SELECT 1761300000000000003, menu_id FROM sys_menu;
-- 只读观察员：目录 + 查询/列表/导出类权限
INSERT IGNORE INTO sys_role_menu SELECT 1761300000000000004, menu_id FROM sys_menu
WHERE perms = '' OR perms LIKE '%:list' OR perms LIKE '%:query' OR perms LIKE '%:export';

-- -------------------------------------------------------------
-- 三、字典数据
-- -------------------------------------------------------------
insert into sys_dict_type values(1761500000000000020, '设备类型', 'asset_device_type', 1761000000000000100, 1761100000000000001, sysdate(), null, null, 'IoT设备的分类');
insert into sys_dict_type values(1761500000000000023, '设备状态', 'asset_device_status', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '设备在线/离线/告警状态');
insert into sys_dict_type values(1761500000000000025, '分组类型', 'asset_group_type', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '设备分组类型');
insert into sys_dict_type values(1761500000000000021, '告警级别', 'alarm_level', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '告警严重程度');
insert into sys_dict_type values(1761500000000000024, '告警状态', 'alarm_status', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '告警处理状态');
insert into sys_dict_type values(1761500000000000022, '能耗等级', 'energy_level', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '设备能耗分级');

-- 设备类型
insert into sys_dict_data values(1761600000000000100, 1, '温湿度传感器', '1', 'asset_device_type', '', 'primary', 'Y', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(1761600000000000101, 2, '电流传感器', '2', 'asset_device_type', '', 'success', 'N', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(1761600000000000102, 3, '电压传感器', '3', 'asset_device_type', '', 'warning', 'N', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(1761600000000000103, 4, '边缘网关', '4', 'asset_device_type', '', 'info', 'N', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(1761600000000000104, 5, 'PLC控制器', '5', 'asset_device_type', '', 'primary', 'N', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(1761600000000000105, 6, '智能电表', '6', 'asset_device_type', '', 'success', 'N', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
-- 设备状态
insert into sys_dict_data values(1761600000000000400, 1, '在线', '1', 'asset_device_status', '', 'success', 'Y', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(1761600000000000401, 2, '离线', '0', 'asset_device_status', '', 'info', 'N', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(1761600000000000402, 3, '告警', '2', 'asset_device_status', '', 'danger', 'N', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
-- 分组类型
insert into sys_dict_data values(1761600000000000600, 1, '工厂', 'factory', 'asset_group_type', '', 'primary', 'Y', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(1761600000000000601, 2, '区域', 'area', 'asset_group_type', '', 'success', 'N', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(1761600000000000602, 3, '产线', 'line', 'asset_group_type', '', 'info', 'N', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
-- 告警级别
insert into sys_dict_data values(1761600000000000200, 1, '提示', '1', 'alarm_level', '', 'info', 'Y', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '需要立即处理');
insert into sys_dict_data values(1761600000000000201, 2, '一般', '2', 'alarm_level', '', 'primary', 'N', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '需要当天处理');
insert into sys_dict_data values(1761600000000000202, 3, '严重', '3', 'alarm_level', '', 'warning', 'N', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '可延后处理');
insert into sys_dict_data values(1761600000000000203, 4, '紧急', '4', 'alarm_level', '', 'danger', 'N', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
-- 告警状态
insert into sys_dict_data values(1761600000000000500, 1, '未处理', '0', 'alarm_status', '', 'danger', 'Y', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '告警待处理');
insert into sys_dict_data values(1761600000000000501, 2, '处理中', '1', 'alarm_status', '', 'warning', 'N', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '正在处理');
insert into sys_dict_data values(1761600000000000502, 3, '已处理', '2', 'alarm_status', '', 'success', 'N', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '处理完成');
insert into sys_dict_data values(1761600000000000503, 4, '已忽略', '3', 'alarm_status', '', 'info', 'N', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
-- 能耗等级
insert into sys_dict_data values(1761600000000000300, 1, '一级节能', '1', 'energy_level', '', 'success', 'N', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(1761600000000000301, 2, '二级节能', '2', 'energy_level', '', 'primary', 'Y', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(1761600000000000302, 3, '三级能耗', '3', 'energy_level', '', 'warning', 'N', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(1761600000000000303, 4, '高耗能', '4', 'energy_level', '', 'danger', 'N', 1761000000000000100, 1761100000000000001, sysdate(), null, null, '');

-- -------------------------------------------------------------
-- 四、asset 业务表
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS asset_device (
    device_id         BIGINT       NOT NULL                COMMENT '设备ID',
    device_sn         VARCHAR(64)  NOT NULL                COMMENT '设备SN号（唯一标识）',
    device_name       VARCHAR(100) NOT NULL                COMMENT '设备名称',
    device_type       VARCHAR(32)  NOT NULL                COMMENT '设备类型（字典 asset_device_type）',
    group_id          BIGINT       DEFAULT NULL            COMMENT '所属分组ID',
    firmware_version  VARCHAR(32)  DEFAULT NULL            COMMENT '当前固件版本',
    location          VARCHAR(255) DEFAULT NULL            COMMENT '部署位置',
    ip_address        VARCHAR(64)  DEFAULT NULL            COMMENT 'IP地址',
    status            CHAR(1)      DEFAULT '1'             COMMENT '设备状态（0离线 1在线 2告警）',
    version           BIGINT       DEFAULT 0               COMMENT '乐观锁版本号',
    last_online_time  DATETIME     DEFAULT NULL            COMMENT '最后在线时间',
    tenant_id         BIGINT       DEFAULT NULL            COMMENT '所属租户ID（对应 sys_dept.dept_id）',
    create_dept       BIGINT       DEFAULT NULL            COMMENT '创建部门',
    create_by         BIGINT       DEFAULT NULL            COMMENT '创建者',
    create_time       DATETIME                             COMMENT '创建时间',
    update_by         BIGINT       DEFAULT NULL            COMMENT '更新者',
    update_time       DATETIME                             COMMENT '更新时间',
    del_flag          BIGINT       DEFAULT 0               COMMENT '删除标志（0正常 >0已删）',
    remark            VARCHAR(500) DEFAULT NULL            COMMENT '备注',
    PRIMARY KEY (device_id),
    KEY idx_tenant_id (tenant_id),
    KEY idx_group_id (group_id),
    KEY idx_status (status)
) ENGINE=InnoDB COMMENT='设备台账表';

CREATE TABLE IF NOT EXISTS asset_device_group (
    group_id    BIGINT       NOT NULL                COMMENT '分组ID',
    parent_id   BIGINT       DEFAULT 0               COMMENT '父分组ID',
    ancestors   VARCHAR(500) DEFAULT ''              COMMENT '祖级列表',
    group_name  VARCHAR(100) NOT NULL                COMMENT '分组名称',
    group_type  VARCHAR(32)  DEFAULT NULL            COMMENT '分组类型（factory/area/line）',
    order_num   INT          DEFAULT 0               COMMENT '排序',
    version     BIGINT       DEFAULT 0               COMMENT '乐观锁版本号',
    tenant_id   BIGINT       DEFAULT NULL            COMMENT '所属租户ID',
    create_dept BIGINT       DEFAULT NULL            COMMENT '创建部门',
    create_by   BIGINT       DEFAULT NULL            COMMENT '创建者',
    create_time DATETIME                             COMMENT '创建时间',
    update_by   BIGINT       DEFAULT NULL            COMMENT '更新者',
    update_time DATETIME                             COMMENT '更新时间',
    del_flag    BIGINT       DEFAULT 0               COMMENT '删除标志（0正常 >0已删）',
    remark      VARCHAR(500) DEFAULT NULL            COMMENT '备注',
    PRIMARY KEY (group_id),
    KEY idx_tenant_id (tenant_id)
) ENGINE=InnoDB COMMENT='设备分组表';

CREATE TABLE IF NOT EXISTS asset_firmware (
    firmware_id      BIGINT       NOT NULL                COMMENT '固件ID',
    firmware_version VARCHAR(32)  NOT NULL                COMMENT '版本号',
    device_type      VARCHAR(32)  NOT NULL                COMMENT '适用设备类型（字典 asset_device_type）',
    file_url         VARCHAR(500) NOT NULL                COMMENT '固件文件URL',
    file_md5         VARCHAR(64)  DEFAULT NULL            COMMENT '文件MD5',
    release_notes    TEXT                                 COMMENT '发布说明',
    status           CHAR(1)      DEFAULT '0'             COMMENT '状态（0禁用 1启用）',
    version          BIGINT       DEFAULT 0               COMMENT '乐观锁版本号',
    tenant_id        BIGINT       DEFAULT NULL            COMMENT '租户ID',
    create_dept      BIGINT       DEFAULT NULL            COMMENT '创建部门',
    create_by        BIGINT       DEFAULT NULL            COMMENT '创建者',
    create_time      DATETIME                             COMMENT '创建时间',
    update_by        BIGINT       DEFAULT NULL            COMMENT '更新者',
    update_time      DATETIME                             COMMENT '更新时间',
    del_flag         BIGINT       DEFAULT 0               COMMENT '删除标志（0正常 >0已删）',
    remark           VARCHAR(500) DEFAULT NULL            COMMENT '备注',
    PRIMARY KEY (firmware_id),
    KEY idx_tenant (tenant_id),
    KEY idx_type_version (device_type, firmware_version)
) ENGINE=InnoDB COMMENT='固件版本表';

CREATE TABLE IF NOT EXISTS asset_device_metrics (
    metrics_id   BIGINT        NOT NULL                COMMENT '主键',
    device_id    BIGINT        NOT NULL                COMMENT '设备ID',
    metric_name  VARCHAR(64)   NOT NULL                COMMENT '指标名（temperature/humidity/power...）',
    metric_value DECIMAL(16,4) NOT NULL                COMMENT '指标值',
    unit         VARCHAR(16)   DEFAULT NULL            COMMENT '单位',
    collect_time DATETIME      NOT NULL                COMMENT '采集时间',
    tenant_id    BIGINT        DEFAULT NULL            COMMENT '所属租户ID',
    PRIMARY KEY (metrics_id),
    KEY idx_device_collect (device_id, collect_time),
    KEY idx_collect_time (collect_time)
) ENGINE=InnoDB COMMENT='设备历史指标数据表';

CREATE TABLE IF NOT EXISTS asset_device_metrics_hour (
    id          BIGINT        NOT NULL                COMMENT '主键',
    device_id   BIGINT        NOT NULL                COMMENT '设备ID',
    metric_name VARCHAR(64)   NOT NULL                COMMENT '指标名（temperature/humidity/power...）',
    stat_time   DATETIME      NOT NULL                COMMENT '统计时间（整点）',
    avg_value   DECIMAL(16,4) DEFAULT NULL            COMMENT '平均值',
    max_value   DECIMAL(16,4) DEFAULT NULL            COMMENT '峰值',
    min_value   DECIMAL(16,4) DEFAULT NULL            COMMENT '谷值',
    `count`     INT           DEFAULT 0               COMMENT '采集次数',
    tenant_id   BIGINT        DEFAULT NULL            COMMENT '所属租户ID',
    PRIMARY KEY (id),
    KEY idx_device_stat (device_id, stat_time),
    KEY idx_stat_time (stat_time),
    UNIQUE KEY uk_device_metric_stat (device_id, metric_name, stat_time)
) ENGINE=InnoDB COMMENT='设备指标小时聚合表';

CREATE TABLE IF NOT EXISTS asset_device_metrics_day (
    id          BIGINT        NOT NULL                COMMENT '主键',
    device_id   BIGINT        NOT NULL                COMMENT '设备ID',
    metric_name VARCHAR(64)   NOT NULL                COMMENT '指标名（temperature/humidity/power...）',
    stat_date   DATE          NOT NULL                COMMENT '统计日期',
    avg_value   DECIMAL(16,4) DEFAULT NULL            COMMENT '平均值',
    max_value   DECIMAL(16,4) DEFAULT NULL            COMMENT '峰值',
    min_value   DECIMAL(16,4) DEFAULT NULL            COMMENT '谷值',
    `count`     INT           DEFAULT 0               COMMENT '采集次数',
    tenant_id   BIGINT        DEFAULT NULL            COMMENT '所属租户ID',
    PRIMARY KEY (id),
    KEY idx_device_date (device_id, stat_date),
    KEY idx_stat_date (stat_date),
    UNIQUE KEY uk_device_metric_date (device_id, metric_name, stat_date)
) ENGINE=InnoDB COMMENT='设备指标日聚合表';

CREATE TABLE IF NOT EXISTS asset_alarm (
    alarm_id     BIGINT       NOT NULL                COMMENT '告警ID',
    device_id    BIGINT       NOT NULL                COMMENT '设备ID',
    alarm_type   VARCHAR(64)  NOT NULL                COMMENT '告警类型（temperature_high/power_overload...）',
    alarm_level  VARCHAR(16)  NOT NULL                COMMENT '告警级别（字典 alarm_level）',
    alarm_value  VARCHAR(255) DEFAULT NULL            COMMENT '触发告警的指标值',
    threshold    VARCHAR(255) DEFAULT NULL            COMMENT '告警阈值',
    alarm_time   DATETIME     NOT NULL                COMMENT '告警时间',
    resolve_time DATETIME     DEFAULT NULL            COMMENT '处理时间',
    handler      BIGINT       DEFAULT NULL            COMMENT '处理人',
    status       CHAR(1)      DEFAULT '0'             COMMENT '状态（0未处理 1处理中 2已处理 3已忽略）',
    version      BIGINT       DEFAULT 0               COMMENT '乐观锁版本号',
    tenant_id    BIGINT       DEFAULT NULL            COMMENT '所属租户ID',
    create_dept  BIGINT       DEFAULT NULL            COMMENT '创建部门',
    create_by    BIGINT       DEFAULT NULL            COMMENT '创建者',
    create_time  DATETIME                             COMMENT '创建时间',
    update_by    BIGINT       DEFAULT NULL            COMMENT '更新者',
    update_time  DATETIME                             COMMENT '更新时间',
    del_flag     BIGINT       DEFAULT 0               COMMENT '删除标志（0正常 >0已删）',
    remark       VARCHAR(500) DEFAULT NULL            COMMENT '备注',
    PRIMARY KEY (alarm_id),
    KEY idx_device_id (device_id),
    KEY idx_status (status),
    KEY idx_alarm_time (alarm_time)
) ENGINE=InnoDB COMMENT='告警记录表';

CREATE TABLE IF NOT EXISTS asset_alarm_rule (
    rule_id     BIGINT        NOT NULL                COMMENT '规则ID',
    rule_name   VARCHAR(100)  NOT NULL                COMMENT '规则名称',
    device_type VARCHAR(32)   DEFAULT NULL            COMMENT '适用设备类型（空=全部，字典 asset_device_type）',
    metric_name VARCHAR(64)   NOT NULL                COMMENT '指标名（temperature/power/humidity...）',
    operator    VARCHAR(8)    NOT NULL                COMMENT '比较符（gt/ge/lt/le/eq）',
    threshold   DECIMAL(16,4) NOT NULL                COMMENT '告警阈值',
    alarm_level VARCHAR(16)   NOT NULL                COMMENT '告警级别（字典 alarm_level：1-4）',
    alarm_type  VARCHAR(64)   NOT NULL                COMMENT '告警类型编码（temperature_high/power_overload...）',
    enabled     CHAR(1)       DEFAULT '1'             COMMENT '是否启用（0停用 1启用）',
    version     BIGINT        DEFAULT 0               COMMENT '乐观锁版本号',
    tenant_id   BIGINT        DEFAULT NULL            COMMENT '所属租户ID',
    create_dept BIGINT        DEFAULT NULL            COMMENT '创建部门',
    create_by   BIGINT        DEFAULT NULL            COMMENT '创建者',
    create_time DATETIME                              COMMENT '创建时间',
    update_by   BIGINT        DEFAULT NULL            COMMENT '更新者',
    update_time DATETIME                              COMMENT '更新时间',
    del_flag    BIGINT        DEFAULT 0               COMMENT '删除标志（0正常 >0已删）',
    remark      VARCHAR(500)  DEFAULT NULL            COMMENT '备注',
    PRIMARY KEY (rule_id),
    KEY idx_metric (metric_name),
    KEY idx_tenant (tenant_id)
) ENGINE=InnoDB COMMENT='设备告警规则表';

CREATE TABLE IF NOT EXISTS asset_work_order (
    work_order_id BIGINT       NOT NULL                COMMENT '工单ID',
    device_id     BIGINT       NOT NULL                COMMENT '设备ID',
    alarm_id      BIGINT       NOT NULL                COMMENT '告警ID',
    title         VARCHAR(200) NOT NULL                COMMENT '工单标题',
    status        VARCHAR(16)  DEFAULT 'draft'         COMMENT '工单状态（draft/waiting/finish/cancel/back/invalid/termination）',
    instance_id   BIGINT       DEFAULT NULL            COMMENT '流程实例ID',
    version       BIGINT       DEFAULT 0               COMMENT '乐观锁版本号',
    tenant_id     BIGINT       DEFAULT NULL            COMMENT '所属租户ID',
    create_dept   BIGINT       DEFAULT NULL            COMMENT '创建部门',
    create_by     BIGINT       DEFAULT NULL            COMMENT '创建者',
    create_time   DATETIME                             COMMENT '创建时间',
    update_by     BIGINT       DEFAULT NULL            COMMENT '更新者',
    update_time   DATETIME                             COMMENT '更新时间',
    del_flag      BIGINT       DEFAULT 0               COMMENT '删除标志（0正常 >0已删）',
    remark        VARCHAR(500) DEFAULT NULL            COMMENT '备注',
    PRIMARY KEY (work_order_id),
    KEY idx_device_id (device_id),
    KEY idx_alarm_id (alarm_id),
    KEY idx_status (status)
) ENGINE=InnoDB COMMENT='告警升级工单表';

-- -------------------------------------------------------------
-- 五、告警维修工单流程定义 alarmRepair（warm-flow，需先执行 ry_workflow.sql）
-- -------------------------------------------------------------

DELETE FROM flow_skip WHERE definition_id IN (SELECT id FROM flow_definition WHERE flow_code = 'alarmRepair');
DELETE FROM flow_node WHERE definition_id IN (SELECT id FROM flow_definition WHERE flow_code = 'alarmRepair');
DELETE FROM flow_definition WHERE flow_code = 'alarmRepair';
INSERT INTO `flow_definition` (`id`, `flow_code`, `flow_name`, `model_value`, `category`, `version`, `is_publish`, `form_custom`, `form_path`, `activity_status`, `listener_type`, `listener_path`, `ext`, `create_time`, `create_by`, `update_time`, `update_by`, `del_flag`, `tenant_id`) VALUES (2133887572730978305,'alarmRepair','设备告警维修工单','CLASSICS',NULL,'2',1,'N',NULL,1,NULL,NULL,NULL,'2026-12-18 19:30:18','1761100000000000001','2026-12-18 19:30:18','1761100000000000001','0',NULL);
INSERT INTO `flow_node` (`id`, `node_type`, `definition_id`, `node_code`, `node_name`, `permission_flag`, `node_ratio`, `coordinate`, `any_node_skip`, `listener_type`, `listener_path`, `form_custom`, `form_path`, `version`, `create_time`, `create_by`, `update_time`, `update_by`, `ext`, `del_flag`, `tenant_id`) VALUES (2133887572730978306,0,2133887572730978305,'start','开始',NULL,'0','100,80',NULL,NULL,NULL,'N',NULL,'2','2026-12-18 19:30:18','1761100000000000001','2026-12-18 19:30:18','1761100000000000001',NULL,'0',NULL);
INSERT INTO `flow_node` (`id`, `node_type`, `definition_id`, `node_code`, `node_name`, `permission_flag`, `node_ratio`, `coordinate`, `any_node_skip`, `listener_type`, `listener_path`, `form_custom`, `form_path`, `version`, `create_time`, `create_by`, `update_time`, `update_by`, `ext`, `del_flag`, `tenant_id`) VALUES (2133887572730978307,1,2133887572730978305,'apply','系统受理',NULL,'0','100,200',NULL,NULL,NULL,'N',NULL,'2','2026-12-18 19:30:18','1761100000000000001','2026-12-18 19:30:18','1761100000000000001',NULL,'0',NULL);
INSERT INTO `flow_node` (`id`, `node_type`, `definition_id`, `node_code`, `node_name`, `permission_flag`, `node_ratio`, `coordinate`, `any_node_skip`, `listener_type`, `listener_path`, `form_custom`, `form_path`, `version`, `create_time`, `create_by`, `update_time`, `update_by`, `ext`, `del_flag`, `tenant_id`) VALUES (2133887572730978308,1,2133887572730978305,'handle','运维处理','1761100000000000001','0','100,320',NULL,NULL,NULL,'N',NULL,'2','2026-12-18 19:30:18','1761100000000000001','2026-12-18 19:30:18','1761100000000000001',NULL,'0',NULL);
INSERT INTO `flow_node` (`id`, `node_type`, `definition_id`, `node_code`, `node_name`, `permission_flag`, `node_ratio`, `coordinate`, `any_node_skip`, `listener_type`, `listener_path`, `form_custom`, `form_path`, `version`, `create_time`, `create_by`, `update_time`, `update_by`, `ext`, `del_flag`, `tenant_id`) VALUES (2133887572730978309,2,2133887572730978305,'end','结束',NULL,'0','100,440',NULL,NULL,NULL,'N',NULL,'2','2026-12-18 19:30:18','1761100000000000001','2026-12-18 19:30:18','1761100000000000001',NULL,'0',NULL);
INSERT INTO `flow_skip` (`id`, `definition_id`, `now_node_code`, `now_node_type`, `next_node_code`, `next_node_type`, `skip_name`, `skip_type`, `skip_condition`, `coordinate`, `create_time`, `create_by`, `update_time`, `update_by`, `del_flag`, `tenant_id`) VALUES (2133887572798087169,2133887572730978305,'start',0,'apply',1,'提交','PASS',NULL,'100,80','2026-12-18 19:30:18','1761100000000000001','2026-12-18 19:30:18','1761100000000000001','0',NULL);
INSERT INTO `flow_skip` (`id`, `definition_id`, `now_node_code`, `now_node_type`, `next_node_code`, `next_node_type`, `skip_name`, `skip_type`, `skip_condition`, `coordinate`, `create_time`, `create_by`, `update_time`, `update_by`, `del_flag`, `tenant_id`) VALUES (2133887572798087170,2133887572730978305,'apply',1,'handle',1,'派单','PASS',NULL,'100,200','2026-12-18 19:30:18','1761100000000000001','2026-12-18 19:30:18','1761100000000000001','0',NULL);
INSERT INTO `flow_skip` (`id`, `definition_id`, `now_node_code`, `now_node_type`, `next_node_code`, `next_node_type`, `skip_name`, `skip_type`, `skip_condition`, `coordinate`, `create_time`, `create_by`, `update_time`, `update_by`, `del_flag`, `tenant_id`) VALUES (2133887572798087171,2133887572730978305,'handle',1,'end',2,'完成','PASS',NULL,'100,320','2026-12-18 19:30:18','1761100000000000001','2026-12-18 19:30:18','1761100000000000001','0',NULL);

