-- ----------------------------
-- 1. Department table
-- ----------------------------
drop table if exists sys_dept;
create table sys_dept (
                          dept_id           bigint(20)      not null auto_increment    comment 'Department ID',
                          parent_id         bigint(20)      default 0                  comment 'Parent department ID',
                          ancestors         varchar(50)     default ''                 comment 'Ancestor list',
                          dept_name         varchar(30)     default ''                 comment 'Department name',
                          order_num         int(4)          default 0                  comment 'Display order',
                          leader            varchar(20)     default null               comment 'Leader',
                          phone             varchar(11)     default null               comment 'Phone number',
                          email             varchar(50)     default null               comment 'Email',
                          status            char(1)         default '0'                comment 'Department status (0:normal 1:disabled)',
                          del_flag          char(1)         default '0'                comment 'Delete flag (0:exist 2:deleted)',
                          create_by         varchar(64)     default ''                 comment 'Creator',
                          create_time       datetime                                   comment 'Create time',
                          update_by         varchar(64)     default ''                 comment 'Updater',
                          update_time       datetime                                   comment 'Update time',
                          primary key (dept_id)
) engine=innodb auto_increment=200 comment = 'Department table';

-- ----------------------------
-- Initialize-Department table data
-- ----------------------------
insert into sys_dept values(100,  0,   '0',          'TechSoft Corporation',   0, 'Zhang Wei', '13800138000', 'info@techsoft.com', '0', '0', 'admin', sysdate(), '', null);
-- 技术中心
insert into sys_dept values(101,  100, '0,100',      'Technology Center', 1, 'Li Ming', '13800138001', 'tech@techsoft.com', '0', '0', 'admin', sysdate(), '', null);
insert into sys_dept values(104,  101, '0,100,101',  'Development Department',   1, 'Liu Yang', '13800138005', 'dev@techsoft.com', '0', '0', 'admin', sysdate(), '', null);
insert into sys_dept values(105,  101, '0,100,101',  'QA Department',   2, 'Huang Qiang', '13800138006', 'qa@techsoft.com', '0', '0', 'admin', sysdate(), '', null);
insert into sys_dept values(106,  101, '0,100,101',  'DevOps Department',   3, 'Xu Tao', '13800138007', 'ops@techsoft.com', '0', '0', 'admin', sysdate(), '', null);
insert into sys_dept values(107,  101, '0,100,101',  'Design Department',   4, 'Sun Li', '13800138008', 'design@techsoft.com', '0', '0', 'admin', sysdate(), '', null);
-- 产品中心
insert into sys_dept values(102,  100, '0,100',      'Product Center', 2, 'Wang Fang', '13800138002', 'product@techsoft.com', '0', '0', 'admin', sysdate(), '', null);
insert into sys_dept values(108,  102, '0,100,102',  'Product Management Department',   1, 'Zhao Jun', '13800138004', 'pm@techsoft.com', '0', '0', 'admin', sysdate(), '', null);
-- 运营中心
insert into sys_dept values(103,  100, '0,100',      'Operation Center', 3, 'Chen Lei', '13800138003', 'ops@techsoft.com', '0', '0', 'admin', sysdate(), '', null);
insert into sys_dept values(109,  103, '0,100,103',  'Sales Department',   1, 'Ma Yun', '13800138009', 'sales@techsoft.com', '0', '0', 'admin', sysdate(), '', null);
insert into sys_dept values(110,  103, '0,100,103',  'Marketing Department',   2, 'Zhou Hua', '13800138010', 'marketing@techsoft.com', '0', '0', 'admin', sysdate(), '', null);
insert into sys_dept values(111,  103, '0,100,103',  'Customer Support Department',   3, 'Guo Tao', '13800138011', 'support@techsoft.com', '0', '0', 'admin', sysdate(), '', null);
-- 行政中心
insert into sys_dept values(112,  100, '0,100',      'Admin Center', 4, 'Deng Min', '13800138012', 'admin@techsoft.com', '0', '0', 'admin', sysdate(), '', null);
insert into sys_dept values(113,  112, '0,100,112',  'Human Resources Department',   1, 'Deng Min', '13800138012', 'hr@techsoft.com', '0', '0', 'admin', sysdate(), '', null);
insert into sys_dept values(114,  112, '0,100,112',  'Finance Department',   2, 'Cao Gang', '13800138013', 'finance@techsoft.com', '0', '0', 'admin', sysdate(), '', null);

-- ----------------------------
-- 2. User information table
-- ----------------------------
drop table if exists sys_user;
create table sys_user (
                          user_id           bigint(20)      not null auto_increment    comment 'User ID',
                          dept_id           bigint(20)      default null               comment 'Department ID',
                          user_name         varchar(30)     not null                   comment 'User account',
                          nick_name         varchar(30)     not null                   comment 'User nickname',
                          user_type         varchar(2)      default '00'               comment 'User type (00:system user)',
                          email             varchar(50)     default ''                 comment 'User email',
                          phonenumber       varchar(11)     default ''                 comment 'Phone number',
                          sex               char(1)         default '0'                comment 'User gender (0:male 1:female 2:unknown)',
                          avatar            varchar(100)    default ''                 comment 'Avatar address',
                          password          varchar(100)    default ''                 comment 'Password',
                          status            char(1)         default '0'                comment 'Account status (0:normal 1:disabled)',
                          del_flag          char(1)         default '0'                comment 'Delete flag (0:exist 2:deleted)',
                          login_ip          varchar(50)     default ''                 comment 'Last login IP',
                          login_date        datetime                                   comment 'Last login time',
                          create_by         varchar(64)     default ''                 comment 'Creator',
                          create_time       datetime                                   comment 'Create time',
                          update_by         varchar(64)     default ''                 comment 'Updater',
                          update_time       datetime                                   comment 'Update time',
                          remark            varchar(500)    default null               comment 'Remark',
                          primary key (user_id)
) engine=innodb auto_increment=100 comment = 'User information table';

-- ----------------------------
-- Initialize-User information table data
-- ----------------------------
insert into sys_user values(1,  100, 'admin', 'Admin', '00', 'admin@techsoft.com', '13800138000', '1', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', sysdate(), 'admin', sysdate(), '', null, 'System Administrator');
insert into sys_user values(2,  104, 'devlead', 'Michael Johnson', '00', 'devlead@techsoft.com', '13800138001', '1', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', sysdate(), 'admin', sysdate(), '', null, 'Development Team Leader');
insert into sys_user values(3,  104, 'dev1', 'David Wilson', '00', 'dev1@techsoft.com', '13800138002', '1', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', sysdate(), 'admin', sysdate(), '', null, 'Senior Developer');
insert into sys_user values(4,  104, 'dev2', 'James Brown', '00', 'dev2@techsoft.com', '13800138003', '0', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', sysdate(), 'admin', sysdate(), '', null, 'Software Engineer');
insert into sys_user values(5,  105, 'qa1', 'Jennifer Davis', '00', 'qa1@techsoft.com', '13800138004', '1', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', sysdate(), 'admin', sysdate(), '', null, 'Quality Assurance Engineer');
insert into sys_user values(6,  108, 'pm1', 'Robert Miller', '00', 'pm1@techsoft.com', '13800138005', '0', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', sysdate(), 'admin', sysdate(), '', null, 'Product Manager');
insert into sys_user values(7,  109, 'sale1', 'Sarah Anderson', '00', 'sales1@techsoft.com', '13800138006', '1', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', sysdate(), 'admin', sysdate(), '', null, 'Sales Representative');
insert into sys_user values(8,  113, 'hr1', 'Lisa Taylor', '00', 'hr1@techsoft.com', '13800138007', '1', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', sysdate(), 'admin', sysdate(), '', null, 'HR Specialist');
insert into sys_user values(9,  114, 'fin1', 'Richard Thomas', '00', 'finance1@techsoft.com', '13800138008', '0', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', sysdate(), 'admin', sysdate(), '', null, 'Finance Manager');
insert into sys_user values(10, 107, 'design1', 'Michelle Jackson', '00', 'design1@techsoft.com', '13800138009', '1', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', sysdate(), 'admin', sysdate(), '', null, 'UI/UX Designer');

-- ----------------------------
-- 3. Position information table
-- ----------------------------
drop table if exists sys_post;
create table sys_post
(
    post_id       bigint(20)      not null auto_increment    comment 'Position ID',
    post_code     varchar(64)     not null                   comment 'Position code',
    post_name     varchar(50)     not null                   comment 'Position name',
    post_sort     int(4)          not null                   comment 'Display order',
    status        char(1)         not null                   comment 'Status (0:normal 1:disabled)',
    create_by     varchar(64)     default ''                 comment 'Creator',
    create_time   datetime                                   comment 'Create time',
    update_by     varchar(64)     default ''                 comment 'Updater',
    update_time   datetime                                   comment 'Update time',
    remark        varchar(500)    default null               comment 'Remark',
    primary key (post_id)
) engine=innodb comment = 'Position information table';

-- ----------------------------
-- Initialize-Position information table data
-- ----------------------------
insert into sys_post values(1, 'ceo',  'Chief Executive Officer',    1, '0', 'admin', sysdate(), '', null, '');
insert into sys_post values(2, 'cto',  'Chief Technology Officer',  2, '0', 'admin', sysdate(), '', null, '');
insert into sys_post values(3, 'vp_eng',  'VP of Engineering',  3, '0', 'admin', sysdate(), '', null, '');
insert into sys_post values(4, 'pm',  'Product Manager',  4, '0', 'admin', sysdate(), '', null, '');
insert into sys_post values(5, 'dev_lead',  'Development Team Lead',  5, '0', 'admin', sysdate(), '', null, '');
insert into sys_post values(6, 'sr_dev',  'Senior Developer',  6, '0', 'admin', sysdate(), '', null, '');
insert into sys_post values(7, 'jr_dev',  'Junior Developer',  7, '0', 'admin', sysdate(), '', null, '');
insert into sys_post values(8, 'qa_eng',  'QA Engineer',  8, '0', 'admin', sysdate(), '', null, '');
insert into sys_post values(9, 'devops_eng',  'DevOps Engineer',  9, '0', 'admin', sysdate(), '', null, '');
insert into sys_post values(10, 'ui_ux_des',  'UI/UX Designer',  10, '0', 'admin', sysdate(), '', null, '');
insert into sys_post values(11, 'sales_rep',  'Sales Representative',  11, '0', 'admin', sysdate(), '', null, '');
insert into sys_post values(12, 'marketing_spec',  'Marketing Specialist',  12, '0', 'admin', sysdate(), '', null, '');
insert into sys_post values(13, 'hr_spec',  'HR Specialist',  13, '0', 'admin', sysdate(), '', null, '');
insert into sys_post values(14, 'fin_mgr',  'Finance Manager',  14, '0', 'admin', sysdate(), '', null, '');

-- ----------------------------
-- 4. Role information table
-- ----------------------------
drop table if exists sys_role;
create table sys_role (
                          role_id              bigint(20)      not null auto_increment    comment 'Role ID',
                          role_name            varchar(30)     not null                   comment 'Role name',
                          role_key             varchar(100)    not null                   comment 'Role permission string',
                          role_sort            int(4)          not null                   comment 'Display order',
                          data_scope           char(1)         default '1'                comment 'Data scope (1:all data permissions 2:self-defined data permissions 3:department data permissions 4:department and below data permissions)',
                          menu_check_strictly  tinyint(1)      default 1                  comment 'Whether menu tree selection items are associated for display',
                          dept_check_strictly  tinyint(1)      default 1                  comment 'Whether department tree selection items are associated for display',
                          status               char(1)         not null                   comment 'Role status (0:normal 1:disabled)',
                          del_flag             char(1)         default '0'                comment 'Delete flag (0:exist 2:deleted)',
                          create_by            varchar(64)     default ''                 comment 'Creator',
                          create_time          datetime                                   comment 'Create time',
                          update_by            varchar(64)     default ''                 comment 'Updater',
                          update_time          datetime                                   comment 'Update time',
                          remark               varchar(500)    default null               comment 'Remark',
                          primary key (role_id)
) engine=innodb auto_increment=100 comment = 'Role information table';

-- ----------------------------
-- Initialize-Role information table data
-- ----------------------------
insert into sys_role values('1', 'Super Administrator',  'admin',  1, 1, 1, 1, '0', '0', 'admin', sysdate(), '', null, 'Super Administrator');
insert into sys_role values('2', 'Company Administrator',    'company_admin', 2, 1, 1, 1, '0', '0', 'admin', sysdate(), '', null, 'Company Administrator');
insert into sys_role values('3', 'Department Manager',    'dept_manager', 3, 4, 1, 1, '0', '0', 'admin', sysdate(), '', null, 'Department Manager');
insert into sys_role values('4', 'Team Leader',    'team_leader', 4, 4, 1, 1, '0', '0', 'admin', sysdate(), '', null, 'Team Leader');
insert into sys_role values('5', 'General Employee',    'employee', 5, 5, 1, 1, '0', '0', 'admin', sysdate(), '', null, 'General Employee');

-- ----------------------------
-- 5. Menu permission table
-- ----------------------------
drop table if exists sys_menu;
create table sys_menu (
                          menu_id           bigint(20)      not null auto_increment    comment 'Menu ID',
                          menu_name         varchar(50)     not null                   comment 'Menu name',
                          parent_id         bigint(20)      default 0                  comment 'Parent menu ID',
                          order_num         int(4)          default 0                  comment 'Display order',
                          path              varchar(200)    default ''                 comment 'Route address',
                          component         varchar(255)    default null               comment 'Component path',
                          is_frame          int(1)          default 1                  comment 'Whether it is an external link (0:yes 1:no)',
                          is_cache          int(1)          default 0                  comment 'Whether to cache (0:cache 1:not cache)',
                          menu_type         char(1)         default ''                 comment 'Menu type (M:directory C:menu F:button)',
                          visible           char(1)         default 0                  comment 'Menu status (0:display 1:hide)',
                          status            char(1)         default 0                  comment 'Menu status (0:normal 1:disabled)',
                          perms             varchar(100)    default null               comment 'Permission identifier',
                          icon              varchar(100)    default '#'                comment 'Menu icon',
                          create_by         varchar(64)     default ''                 comment 'Creator',
                          create_time       datetime                                   comment 'Create time',
                          update_by         varchar(64)     default ''                 comment 'Updater',
                          update_time       datetime                                   comment 'Update time',
                          remark            varchar(500)    default ''                 comment 'Remark',
                          primary key (menu_id)
) engine=innodb auto_increment=2000 comment = 'Menu permission table';

-- ----------------------------
-- Initialize-Menu information table data
-- ----------------------------
-- Level 1 menu
insert into sys_menu values('1', 'System Management', '0', '1', 'system',           null,   1, 0, 'M', '0', '0', '', 'system',   'admin', sysdate(), '', null, 'System management directory');
insert into sys_menu values('2', 'System Monitoring', '0', '2', 'monitor',          null,   1, 0, 'M', '0', '0', '', 'monitor',  'admin', sysdate(), '', null, 'System monitoring directory');
-- Level 2 menu
insert into sys_menu values('100',  'User Management', '1',   '1', 'user',       'system/user/index',        1, 0, 'C', '0', '0', 'system:user:list',        'user',          'admin', sysdate(), '', null, 'User management menu');
insert into sys_menu values('101',  'Role Management', '1',   '2', 'role',       'system/role/index',        1, 0, 'C', '0', '0', 'system:role:list',        'peoples',       'admin', sysdate(), '', null, 'Role management menu');
insert into sys_menu values('102',  'Menu Management', '1',   '3', 'menu',       'system/menu/index',        1, 0, 'C', '0', '0', 'system:menu:list',        'tree-table',    'admin', sysdate(), '', null, 'Menu management menu');
insert into sys_menu values('103',  'Department Management', '1',   '4', 'dept',       'system/dept/index',        1, 0, 'C', '0', '0', 'system:dept:list',        'tree',          'admin', sysdate(), '', null, 'Department management menu');
insert into sys_menu values('104',  'Position Management', '1',   '5', 'post',       'system/post/index',        1, 0, 'C', '0', '0', 'system:post:list',        'post',          'admin', sysdate(), '', null, 'Position management menu');
insert into sys_menu values('105',  'Dictionary Management', '1',   '6', 'dict',       'system/dict/index',        1, 0, 'C', '0', '0', 'system:dict:list',        'dict',          'admin', sysdate(), '', null, 'Dictionary management menu');
insert into sys_menu values('106',  'Parameter Settings', '1',   '7', 'config',     'system/config/index',      1, 0, 'C', '0', '0', 'system:config:list',      'edit',          'admin', sysdate(), '', null, 'Parameter settings menu');
insert into sys_menu values('107',  'Notice Announcement', '1',   '8', 'notice',     'system/notice/index',      1, 0, 'C', '0', '0', 'system:notice:list',      'message',       'admin', sysdate(), '', null, 'Notice announcement menu');
insert into sys_menu values('108',  'Log Management', '1',   '9', 'log',        '',                         1, 0, 'M', '0', '0', '',                        'log',           'admin', sysdate(), '', null, 'Log management menu');
insert into sys_menu values('109',  'Online Users', '2',   '1', 'online',     'monitor/online/index',     1, 0, 'C', '0', '0', 'monitor:online:list',     'online',        'admin', sysdate(), '', null, 'Online users menu');
insert into sys_menu values('111',  'Data Monitoring', '2',   '3', 'druid',      'monitor/druid/index',      1, 0, 'C', '0', '0', 'monitor:druid:list',      'druid',         'admin', sysdate(), '', null, 'Data monitoring menu');
insert into sys_menu values('112',  'Server Monitoring', '2',   '4', 'server',     'monitor/server/index',     1, 0, 'C', '0', '0', 'monitor:server:list',     'server',        'admin', sysdate(), '', null, 'Server monitoring menu');
insert into sys_menu values('113',  'Cache Monitoring', '2',   '5', 'cache',      'monitor/cache/index',      1, 0, 'C', '0', '0', 'monitor:cache:list',      'redis',         'admin', sysdate(), '', null, 'Cache monitoring menu');
-- Level 3 menu
insert into sys_menu values('500',  'Operation Log', '108', '1', 'operlog',    'monitor/operlog/index',    1, 0, 'C', '0', '0', 'monitor:operlog:list',    'form',          'admin', sysdate(), '', null, 'Operation log menu');
insert into sys_menu values('501',  'Login Log', '108', '2', 'logininfor', 'monitor/logininfor/index', 1, 0, 'C', '0', '0', 'monitor:logininfor:list', 'logininfor',    'admin', sysdate(), '', null, 'Login log menu');
-- User management buttons
insert into sys_menu values('1001', 'User Query', '100', '1',  '', '', 1, 0, 'F', '0', '0', 'system:user:query',          '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1002', 'User Add', '100', '2',  '', '', 1, 0, 'F', '0', '0', 'system:user:add',            '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1003', 'User Edit', '100', '3',  '', '', 1, 0, 'F', '0', '0', 'system:user:edit',           '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1004', 'User Delete', '100', '4',  '', '', 1, 0, 'F', '0', '0', 'system:user:remove',         '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1005', 'User Export', '100', '5',  '', '', 1, 0, 'F', '0', '0', 'system:user:export',         '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1006', 'User Import', '100', '6',  '', '', 1, 0, 'F', '0', '0', 'system:user:import',         '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1007', 'Reset Password', '100', '7',  '', '', 1, 0, 'F', '0', '0', 'system:user:resetPwd',       '#', 'admin', sysdate(), '', null, '');
-- Role management buttons
insert into sys_menu values('1008', 'Role Query', '101', '1',  '', '', 1, 0, 'F', '0', '0', 'system:role:query',          '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1009', 'Role Add', '101', '2',  '', '', 1, 0, 'F', '0', '0', 'system:role:add',            '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1010', 'Role Edit', '101', '3',  '', '', 1, 0, 'F', '0', '0', 'system:role:edit',           '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1011', 'Role Delete', '101', '4',  '', '', 1, 0, 'F', '0', '0', 'system:role:remove',         '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1012', 'Role Export', '101', '5',  '', '', 1, 0, 'F', '0', '0', 'system:role:export',         '#', 'admin', sysdate(), '', null, '');
-- Menu management buttons
insert into sys_menu values('1013', 'Menu Query', '102', '1',  '', '', 1, 0, 'F', '0', '0', 'system:menu:query',          '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1014', 'Menu Add', '102', '2',  '', '', 1, 0, 'F', '0', '0', 'system:menu:add',            '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1015', 'Menu Edit', '102', '3',  '', '', 1, 0, 'F', '0', '0', 'system:menu:edit',           '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1016', 'Menu Delete', '102', '4',  '', '', 1, 0, 'F', '0', '0', 'system:menu:remove',         '#', 'admin', sysdate(), '', null, '');
-- Department management buttons
insert into sys_menu values('1017', 'Department Query', '103', '1',  '', '', 1, 0, 'F', '0', '0', 'system:dept:query',          '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1018', 'Department Add', '103', '2',  '', '', 1, 0, 'F', '0', '0', 'system:dept:add',            '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1019', 'Department Edit', '103', '3',  '', '', 1, 0, 'F', '0', '0', 'system:dept:edit',           '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1020', 'Department Delete', '103', '4',  '', '', 1, 0, 'F', '0', '0', 'system:dept:remove',         '#', 'admin', sysdate(), '', null, '');
-- Position management buttons
insert into sys_menu values('1021', 'Position Query', '104', '1',  '', '', 1, 0, 'F', '0', '0', 'system:post:query',          '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1022', 'Position Add', '104', '2',  '', '', 1, 0, 'F', '0', '0', 'system:post:add',            '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1023', 'Position Edit', '104', '3',  '', '', 1, 0, 'F', '0', '0', 'system:post:edit',           '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1024', 'Position Delete', '104', '4',  '', '', 1, 0, 'F', '0', '0', 'system:post:remove',         '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1025', 'Position Export', '104', '5',  '', '', 1, 0, 'F', '0', '0', 'system:post:export',         '#', 'admin', sysdate(), '', null, '');
-- Dictionary management buttons
insert into sys_menu values('1026', 'Dictionary Query', '105', '1', '#', '', 1, 0, 'F', '0', '0', 'system:dict:query',          '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1027', 'Dictionary Add', '105', '2', '#', '', 1, 0, 'F', '0', '0', 'system:dict:add',            '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1028', 'Dictionary Edit', '105', '3', '#', '', 1, 0, 'F', '0', '0', 'system:dict:edit',           '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1029', 'Dictionary Delete', '105', '4', '#', '', 1, 0, 'F', '0', '0', 'system:dict:remove',         '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1030', 'Dictionary Export', '105', '5', '#', '', 1, 0, 'F', '0', '0', 'system:dict:export',         '#', 'admin', sysdate(), '', null, '');
-- Parameter settings buttons
insert into sys_menu values('1031', 'Parameter Query', '106', '1', '#', '', 1, 0, 'F', '0', '0', 'system:config:query',        '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1032', 'Parameter Add', '106', '2', '#', '', 1, 0, 'F', '0', '0', 'system:config:add',          '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1033', 'Parameter Edit', '106', '3', '#', '', 1, 0, 'F', '0', '0', 'system:config:edit',         '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1034', 'Parameter Delete', '106', '4', '#', '', 1, 0, 'F', '0', '0', 'system:config:remove',       '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1035', 'Parameter Export', '106', '5', '#', '', 1, 0, 'F', '0', '0', 'system:config:export',       '#', 'admin', sysdate(), '', null, '');
-- Notice announcement buttons
insert into sys_menu values('1036', 'Announcement Query', '107', '1', '#', '', 1, 0, 'F', '0', '0', 'system:notice:query',        '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1037', 'Announcement Add', '107', '2', '#', '', 1, 0, 'F', '0', '0', 'system:notice:add',          '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1038', 'Announcement Edit', '107', '3', '#', '', 1, 0, 'F', '0', '0', 'system:notice:edit',         '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1039', 'Announcement Delete', '107', '4', '#', '', 1, 0, 'F', '0', '0', 'system:notice:remove',       '#', 'admin', sysdate(), '', null, '');
-- Operation log buttons
insert into sys_menu values('1040', 'Operation Query', '500', '1', '#', '', 1, 0, 'F', '0', '0', 'monitor:operlog:query',      '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1041', 'Operation Delete', '500', '2', '#', '', 1, 0, 'F', '0', '0', 'monitor:operlog:remove',     '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1042', 'Log Export', '500', '4', '#', '', 1, 0, 'F', '0', '0', 'monitor:operlog:export',     '#', 'admin', sysdate(), '', null, '');
-- Login log buttons
insert into sys_menu values('1043', 'Login Query', '501', '1', '#', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:query',   '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1044', 'Login Delete', '501', '2', '#', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:remove',  '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1045', 'Log Export', '501', '3', '#', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:export',  '#', 'admin', sysdate(), '', null, '');
-- Online user buttons
insert into sys_menu values('1046', 'Online Query', '109', '1', '#', '', 1, 0, 'F', '0', '0', 'monitor:online:query',       '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1047', 'Batch Force Logout', '109', '2', '#', '', 1, 0, 'F', '0', '0', 'monitor:online:batchLogout', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1048', 'Single Force Logout', '109', '3', '#', '', 1, 0, 'F', '0', '0', 'monitor:online:forceLogout', '#', 'admin', sysdate(), '', null, '');

-- ----------------------------
-- 6. User and role association table User N-1 Role
-- ----------------------------
drop table if exists sys_user_role;
create table sys_user_role (
                               user_id   bigint(20) not null comment 'User ID',
                               role_id   bigint(20) not null comment 'Role ID',
                               primary key(user_id, role_id)
) engine=innodb comment = 'User and role association table';

-- ----------------------------
-- Initialize-User and role association table data
-- ----------------------------
insert into sys_user_role values ('1', '1');
insert into sys_user_role values ('2', '4');
insert into sys_user_role values ('3', '5');
insert into sys_user_role values ('4', '5');
insert into sys_user_role values ('5', '5');
insert into sys_user_role values ('6', '4');
insert into sys_user_role values ('7', '5');
insert into sys_user_role values ('8', '5');
insert into sys_user_role values ('9', '5');
insert into sys_user_role values ('10', '5');

-- ----------------------------
-- 7. Role and menu association table Role 1-N Menu
-- ----------------------------
drop table if exists sys_role_menu;
create table sys_role_menu (
                               role_id   bigint(20) not null comment 'Role ID',
                               menu_id   bigint(20) not null comment 'Menu ID',
                               primary key(role_id, menu_id)
) engine=innodb comment = 'Role and menu association table';

-- ----------------------------
-- Initialize-Role and menu association table data
-- ----------------------------
-- Super Administrator permissions
insert into sys_role_menu values ('1', '1');
insert into sys_role_menu values ('1', '2');
insert into sys_role_menu values ('1', '3');
insert into sys_role_menu values ('1', '4');
insert into sys_role_menu values ('1', '100');
insert into sys_role_menu values ('1', '101');
insert into sys_role_menu values ('1', '102');
insert into sys_role_menu values ('1', '103');
insert into sys_role_menu values ('1', '104');
insert into sys_role_menu values ('1', '105');
insert into sys_role_menu values ('1', '106');
insert into sys_role_menu values ('1', '107');
insert into sys_role_menu values ('1', '108');
insert into sys_role_menu values ('1', '109');
insert into sys_role_menu values ('1', '111');
insert into sys_role_menu values ('1', '112');
insert into sys_role_menu values ('1', '113');
insert into sys_role_menu values ('1', '500');
insert into sys_role_menu values ('1', '501');

-- Company Administrator permissions
insert into sys_role_menu values ('2', '1');
insert into sys_role_menu values ('2', '2');
insert into sys_role_menu values ('2', '100');
insert into sys_role_menu values ('2', '101');
insert into sys_role_menu values ('2', '102');
insert into sys_role_menu values ('2', '103');
insert into sys_role_menu values ('2', '104');
insert into sys_role_menu values ('2', '105');
insert into sys_role_menu values ('2', '106');
insert into sys_role_menu values ('2', '107');
insert into sys_role_menu values ('2', '108');
insert into sys_role_menu values ('2', '109');
insert into sys_role_menu values ('2', '111');
insert into sys_role_menu values ('2', '112');
insert into sys_role_menu values ('2', '113');
insert into sys_role_menu values ('2', '500');
insert into sys_role_menu values ('2', '501');

-- Department Manager permissions
insert into sys_role_menu values ('3', '1');
insert into sys_role_menu values ('3', '2');
insert into sys_role_menu values ('3', '100');
insert into sys_role_menu values ('3', '103');
insert into sys_role_menu values ('3', '104');
insert into sys_role_menu values ('3', '107');
insert into sys_role_menu values ('3', '108');
insert into sys_role_menu values ('3', '109');
insert into sys_role_menu values ('3', '500');
insert into sys_role_menu values ('3', '501');
insert into sys_role_menu values ('3', '1001');
insert into sys_role_menu values ('3', '1003');
insert into sys_role_menu values ('3', '1017');
insert into sys_role_menu values ('3', '1019');

-- Team Leader permissions
insert into sys_role_menu values ('4', '1');
insert into sys_role_menu values ('4', '100');
insert into sys_role_menu values ('4', '103');
insert into sys_role_menu values ('4', '104');
insert into sys_role_menu values ('4', '107');
insert into sys_role_menu values ('4', '500');
insert into sys_role_menu values ('4', '1001');
insert into sys_role_menu values ('4', '1003');

-- General Employee permissions
insert into sys_role_menu values ('5', '100');
insert into sys_role_menu values ('5', '107');
insert into sys_role_menu values ('5', '1001');

-- ----------------------------
-- 8. Role and department association table Role 1-N Department
-- ----------------------------
drop table if exists sys_role_dept;
create table sys_role_dept (
                               role_id   bigint(20) not null comment 'Role ID',
                               dept_id   bigint(20) not null comment 'Department ID',
                               primary key(role_id, dept_id)
) engine=innodb comment = 'Role and department association table';

-- ----------------------------
-- Initialize-Role and department association table data
-- ----------------------------
insert into sys_role_dept values ('1', '100');
insert into sys_role_dept values ('2', '100');
insert into sys_role_dept values ('3', '101');
insert into sys_role_dept values ('3', '102');
insert into sys_role_dept values ('3', '103');
insert into sys_role_dept values ('4', '101');
insert into sys_role_dept values ('4', '102');
insert into sys_role_dept values ('4', '104');
insert into sys_role_dept values ('4', '105');
insert into sys_role_dept values ('4', '106');
insert into sys_role_dept values ('4', '107');
insert into sys_role_dept values ('4', '108');
insert into sys_role_dept values ('5', '101');
insert into sys_role_dept values ('5', '102');
insert into sys_role_dept values ('5', '103');
insert into sys_role_dept values ('5', '104');
insert into sys_role_dept values ('5', '105');
insert into sys_role_dept values ('5', '106');
insert into sys_role_dept values ('5', '107');
insert into sys_role_dept values ('5', '108');
insert into sys_role_dept values ('5', '109');
insert into sys_role_dept values ('5', '110');
insert into sys_role_dept values ('5', '111');
insert into sys_role_dept values ('5', '112');
insert into sys_role_dept values ('5', '113');
insert into sys_role_dept values ('5', '114');

-- ----------------------------
-- 9. User and position association table User 1-N Position
-- ----------------------------
drop table if exists sys_user_post;
create table sys_user_post
(
    user_id   bigint(20) not null comment 'User ID',
    post_id   bigint(20) not null comment 'Position ID',
    primary key (user_id, post_id)
) engine=innodb comment = 'User and position association table';

-- ----------------------------
-- Initialize-User and position association table data
-- ----------------------------
insert into sys_user_post values ('1', '1'); -- admin - CEO
insert into sys_user_post values ('2', '5'); -- devlead - Development Team Lead
insert into sys_user_post values ('3', '6'); -- dev1 - Senior Developer
insert into sys_user_post values ('4', '7'); -- dev2 - Junior Developer
insert into sys_user_post values ('5', '8'); -- qa1 - QA Engineer
insert into sys_user_post values ('6', '4'); -- pm1 - Product Manager
insert into sys_user_post values ('7', '11'); -- sale1 - Sales Representative
insert into sys_user_post values ('8', '13'); -- hr1 - HR Specialist
insert into sys_user_post values ('9', '14'); -- fin1 - Finance Manager
insert into sys_user_post values ('10', '10'); -- design1 - UI/UX Designer

-- ----------------------------
-- 10. Operation log record
-- ----------------------------
drop table if exists sys_oper_log;
create table sys_oper_log (
                              oper_id           bigint(20)      not null auto_increment    comment 'Log primary key',
                              title             varchar(50)     default ''                 comment 'Module title',
                              business_type     int(2)          default 0                  comment 'Business type (0:other 1:add 2:modify 3:delete)',
                              method            varchar(100)    default ''                 comment 'Method name',
                              request_method    varchar(10)     default ''                 comment 'Request method',
                              operator_type     int(1)          default 0                  comment 'Operator type (0:other 1:backend user 2:mobile user)',
                              oper_name         varchar(50)     default ''                 comment 'Operator',
                              dept_name         varchar(50)     default ''                 comment 'Department name',
                              oper_url          varchar(255)    default ''                 comment 'Request URL',
                              oper_ip           varchar(50)     default ''                 comment 'Host address',
                              oper_location     varchar(255)    default ''                 comment 'Operation location',
                              oper_param        varchar(2000)   default ''                 comment 'Request parameters',
                              json_result       varchar(2000)   default ''                 comment 'Return parameters',
                              status            int(1)          default 0                  comment 'Operation status (0:normal 1:exception)',
                              error_msg         varchar(2000)   default ''                 comment 'Error message',
                              oper_time         datetime                                   comment 'Operation time',
                              primary key (oper_id)
) engine=innodb auto_increment=100 comment = 'Operation log record';

-- ----------------------------
-- 11. Dictionary type table
-- ----------------------------
drop table if exists sys_dict_type;
create table sys_dict_type
(
    dict_id          bigint(20)      not null auto_increment    comment 'Dictionary primary key',
    dict_name        varchar(100)    default ''                 comment 'Dictionary name',
    dict_type        varchar(100)    default ''                 comment 'Dictionary type',
    status           char(1)         default '0'                comment 'Status (0:normal 1:disabled)',
    create_by        varchar(64)     default ''                 comment 'Creator',
    create_time      datetime                                   comment 'Create time',
    update_by        varchar(64)     default ''                 comment 'Updater',
    update_time      datetime                                   comment 'Update time',
    remark           varchar(500)    default null               comment 'Remark',
    primary key (dict_id),
    unique (dict_type)
) engine=innodb auto_increment=100 comment = 'Dictionary type table';

insert into sys_dict_type values(1,  'User Gender', 'sys_user_sex',        '0', 'admin', sysdate(), '', null, 'User gender list');
insert into sys_dict_type values(2,  'Menu Status', 'sys_show_hide',       '0', 'admin', sysdate(), '', null, 'Menu status list');
insert into sys_dict_type values(3,  'System Switch', 'sys_normal_disable',  '0', 'admin', sysdate(), '', null, 'System switch list');
insert into sys_dict_type values(6,  'System Yes/No', 'sys_yes_no',          '0', 'admin', sysdate(), '', null, 'System yes/no list');
insert into sys_dict_type values(7,  'Notice Type', 'sys_notice_type',     '0', 'admin', sysdate(), '', null, 'Notice type list');
insert into sys_dict_type values(8,  'Notice Status', 'sys_notice_status',   '0', 'admin', sysdate(), '', null, 'Notice status list');
insert into sys_dict_type values(9,  'Operation Type', 'sys_oper_type',       '0', 'admin', sysdate(), '', null, 'Operation type list');
insert into sys_dict_type values(10, 'System Status', 'sys_common_status',   '0', 'admin', sysdate(), '', null, 'Login status list');

-- ----------------------------
-- 12. Dictionary data table
-- ----------------------------
drop table if exists sys_dict_data;
create table sys_dict_data
(
    dict_code        bigint(20)      not null auto_increment    comment 'Dictionary code',
    dict_sort        int(4)          default 0                  comment 'Dictionary sort',
    dict_label       varchar(100)    default ''                 comment 'Dictionary label',
    dict_value       varchar(100)    default ''                 comment 'Dictionary value',
    dict_type        varchar(100)    default ''                 comment 'Dictionary type',
    css_class        varchar(100)    default null               comment 'CSS class (other style extensions)',
    list_class       varchar(100)    default null               comment 'Table display style',
    is_default       char(1)         default 'N'                comment 'Is default (Y:yes N:no)',
    status           char(1)         default '0'                comment 'Status (0:normal 1:disabled)',
    create_by        varchar(64)     default ''                 comment 'Creator',
    create_time      datetime                                   comment 'Create time',
    update_by        varchar(64)     default ''                 comment 'Updater',
    update_time      datetime                                   comment 'Update time',
    remark           varchar(500)    default null               comment 'Remark',
    primary key (dict_code)
) engine=innodb auto_increment=100 comment = 'Dictionary data table';

insert into sys_dict_data values(1,  1,  'Male',       '0',       'sys_user_sex',        '',   '',        'Y', '0', 'admin', sysdate(), '', null, 'Gender male');
insert into sys_dict_data values(2,  2,  'Female',       '1',       'sys_user_sex',        '',   '',        'N', '0', 'admin', sysdate(), '', null, 'Gender female');
insert into sys_dict_data values(3,  3,  'Unknown',     '2',       'sys_user_sex',        '',   '',        'N', '0', 'admin', sysdate(), '', null, 'Gender unknown');
insert into sys_dict_data values(4,  1,  'Display',     '0',       'sys_show_hide',       '',   'primary', 'Y', '0', 'admin', sysdate(), '', null, 'Display menu');
insert into sys_dict_data values(5,  2,  'Hide',     '1',       'sys_show_hide',       '',   'danger',  'N', '0', 'admin', sysdate(), '', null, 'Hide menu');
insert into sys_dict_data values(6,  1,  'Normal',     '0',       'sys_normal_disable',  '',   'primary', 'Y', '0', 'admin', sysdate(), '', null, 'Normal status');
insert into sys_dict_data values(7,  2,  'Disable',     '1',       'sys_normal_disable',  '',   'danger',  'N', '0', 'admin', sysdate(), '', null, 'Disable status');
insert into sys_dict_data values(12, 1,  'Yes',       'Y',       'sys_yes_no',          '',   'primary', 'Y', '0', 'admin', sysdate(), '', null, 'System default yes');
insert into sys_dict_data values(13, 2,  'No',       'N',       'sys_yes_no',          '',   'danger',  'N', '0', 'admin', sysdate(), '', null, 'System default no');
insert into sys_dict_data values(14, 1,  'Notice',     '1',       'sys_notice_type',     '',   'warning', 'Y', '0', 'admin', sysdate(), '', null, 'Notice');
insert into sys_dict_data values(15, 2,  'Announcement',     '2',       'sys_notice_type',     '',   'success', 'N', '0', 'admin', sysdate(), '', null, 'Announcement');
insert into sys_dict_data values(16, 1,  'Normal',     '0',       'sys_notice_status',   '',   'primary', 'Y', '0', 'admin', sysdate(), '', null, 'Normal status');
insert into sys_dict_data values(17, 2,  'Close',     '1',       'sys_notice_status',   '',   'danger',  'N', '0', 'admin', sysdate(), '', null, 'Close status');
insert into sys_dict_data values(18, 1,  'Add',     '1',       'sys_oper_type',       '',   'info',    'N', '0', 'admin', sysdate(), '', null, 'Add operation');
insert into sys_dict_data values(19, 2,  'Modify',     '2',       'sys_oper_type',       '',   'info',    'N', '0', 'admin', sysdate(), '', null, 'Modify operation');
insert into sys_dict_data values(20, 3,  'Delete',     '3',       'sys_oper_type',       '',   'danger',  'N', '0', 'admin', sysdate(), '', null, 'Delete operation');
insert into sys_dict_data values(21, 4,  'Authorize',     '4',       'sys_oper_type',       '',   'primary', 'N', '0', 'admin', sysdate(), '', null, 'Authorize operation');
insert into sys_dict_data values(22, 5,  'Export',     '5',       'sys_oper_type',       '',   'warning', 'N', '0', 'admin', sysdate(), '', null, 'Export operation');
insert into sys_dict_data values(23, 6,  'Import',     '6',       'sys_oper_type',       '',   'warning', 'N', '0', 'admin', sysdate(), '', null, 'Import operation');
insert into sys_dict_data values(24, 7,  'Force Logout',     '7',       'sys_oper_type',       '',   'danger',  'N', '0', 'admin', sysdate(), '', null, 'Force logout operation');
insert into sys_dict_data values(26, 9,  'Clear Data', '9',       'sys_oper_type',       '',   'danger',  'N', '0', 'admin', sysdate(), '', null, 'Clear operation');
insert into sys_dict_data values(27, 1,  'Success',     '0',       'sys_common_status',   '',   'primary', 'N', '0', 'admin', sysdate(), '', null, 'Normal status');
insert into sys_dict_data values(28, 2,  'Fail',     '1',       'sys_common_status',   '',   'danger',  'N', '0', 'admin', sysdate(), '', null, 'Disable status');

-- ----------------------------
-- 13. Parameter configuration table
-- ----------------------------
drop table if exists sys_config;
create table sys_config (
                            config_id         int(5)          not null auto_increment    comment 'Parameter primary key',
                            config_name       varchar(100)    default ''                 comment 'Parameter name',
                            config_key        varchar(100)    default ''                 comment 'Parameter key',
                            config_value      varchar(500)    default ''                 comment 'Parameter value',
                            config_type       char(1)         default 'N'                comment 'System built-in (Y:yes N:no)',
                            create_by         varchar(64)     default ''                 comment 'Creator',
                            create_time       datetime                                   comment 'Create time',
                            update_by         varchar(64)     default ''                 comment 'Updater',
                            update_time       datetime                                   comment 'Update time',
                            remark            varchar(500)    default null               comment 'Remark',
                            primary key (config_id)
) engine=innodb auto_increment=100 comment = 'Parameter configuration table';

insert into sys_config values(1, 'Main framework-default skin style name', 'sys.index.skinName',     'skin-blue',     'Y', 'admin', sysdate(), '', null, 'Blue skin-blue, green skin-green, purple skin-purple, red skin-red, yellow skin-yellow' );
insert into sys_config values(2, 'User management-initial password',     'sys.user.initPassword',  '123456',        'Y', 'admin', sysdate(), '', null, 'Initialize password 123456' );
insert into sys_config values(3, 'Main framework-sidebar theme',       'sys.index.sideTheme',    'theme-dark',    'Y', 'admin', sysdate(), '', null, 'Dark theme theme-dark, light theme theme-light' );

-- ----------------------------
-- 14. System access record
-- ----------------------------
drop table if exists sys_logininfor;
create table sys_logininfor (
                                info_id        bigint(20)     not null auto_increment   comment 'Access ID',
                                user_name      varchar(50)    default ''                comment 'User account',
                                ipaddr         varchar(50)    default ''                comment 'Login IP address',
                                login_location varchar(255)   default ''                comment 'Login location',
                                browser        varchar(50)    default ''                comment 'Browser type',
                                os             varchar(50)    default ''                comment 'Operating system',
                                status         char(1)        default '0'               comment 'Login status (0:success 1:fail)',
                                msg            varchar(255)   default ''                comment 'Message',
                                login_time     datetime                                 comment 'Access time',
                                primary key (info_id)
) engine=innodb auto_increment=100 comment = 'System access record';

-- ----------------------------
-- 15. Notice announcement table
-- ----------------------------
drop table if exists sys_notice;
create table sys_notice (
                            notice_id         int(4)          not null auto_increment    comment 'Announcement ID',
                            notice_title      varchar(255)     not null                   comment 'Announcement title',
                            notice_type       char(1)         not null                   comment 'Announcement type (1:notice 2:announcement)',
                            notice_content    longblob        default null               comment 'Announcement content',
                            status            char(1)         default '0'                comment 'Announcement status (0:normal 1:closed)',
                            create_by         varchar(64)     default ''                 comment 'Creator',
                            create_time       datetime                                   comment 'Create time',
                            update_by         varchar(64)     default ''                 comment 'Updater',
                            update_time       datetime                                   comment 'Update time',
                            remark            varchar(255)    default null               comment 'Remark',
                            primary key (notice_id)
) engine=innodb auto_increment=10 comment = 'Notice announcement table';

-- ----------------------------
-- 16. Notice read record table
-- ----------------------------
drop table if exists sys_notice_read;
create table sys_notice_read
(
    read_id   bigint auto_increment comment 'Read record ID'
        primary key,
    notice_id int      not null comment 'Notice ID',
    user_id   bigint   not null comment 'User ID',
    read_time datetime not null comment 'Read time',
    constraint uk_user_notice
        unique (user_id, notice_id) comment 'Unique constraint for user and notice'
)
    comment 'Notice read record table' engine = InnoDB;

-- ----------------------------
-- Initialize-Announcement information table data
-- ----------------------------
insert into sys_notice values('1', 'Friendly reminder: TechSoft new version released on 2018-07-01', '2', 'New version content', '0', 'admin', sysdate(), '', null, 'Administrator');
insert into sys_notice values('2', 'Maintenance notice: TechSoft system maintenance at midnight on 2018-07-01', '1', 'Maintenance content',   '0', 'admin', sysdate(), '', null, 'Administrator');