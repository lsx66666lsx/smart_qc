use voice_robot;

-- 添加质检员角色信息
INSERT INTO voice_robot.t_uac_role (NAME, CODE, STATUS, APPID,TIME_CREATE,TIME_MODIFIED, account_id, type)
VALUES ('质检员', 'QC_INSPECTOR', 1, 1, now(),now(),0, 0);

-- 质检员角色绑定菜单权限
INSERT INTO voice_robot.t_uac_role_page_function (
    role_id,
    page_function_id
)
SELECT
    r.id,
    pf.id
FROM voice_robot.t_uac_role r
         JOIN voice_robot.t_uac_page_function pf
              ON pf.id IN (
                           1295,1296,1297,1298,1299,
                           1300,1301,1302,1303,1304,
                           1305,1306,1307,1308,1309,
                           1310,1311,1312,1313,1314
                  )
WHERE r.CODE = 'QC_INSPECTOR';

-- 角色菜单权限
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (1, 1295, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (1, 1296, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (1, 1297, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (1, 1298, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (1, 1299, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (1, 1300, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (1, 1301, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (1, 1302, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (1, 1303, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (1, 1304, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (1, 1305, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (1, 1306, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (1, 1307, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (1, 1308, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (1, 1309, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (1, 1310, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (1, 1311, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (1, 1312, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (1, 1313, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (1, 1314, 1, NOW(), NOW());

INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (2, 1295, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (2, 1296, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (2, 1297, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (2, 1298, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (2, 1299, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (2, 1300, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (2, 1301, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (2, 1302, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (2, 1303, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (2, 1304, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (2, 1305, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (2, 1306, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (2, 1307, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (2, 1308, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (2, 1309, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (2, 1310, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (2, 1311, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (2, 1312, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (2, 1313, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (2, 1314, 1, NOW(), NOW());

INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (8, 1295, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (8, 1296, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (8, 1297, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (8, 1298, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (8, 1299, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (8, 1300, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (8, 1301, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (8, 1302, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (8, 1303, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (8, 1304, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (8, 1305, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (8, 1306, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (8, 1307, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (8, 1308, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (8, 1309, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (8, 1310, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (8, 1311, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (8, 1312, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (8, 1313, 1, NOW(), NOW());
INSERT INTO voice_robot.t_uac_role_page_function (ROLEID, PAGE_FUNCTIONID, APPID, TIME_CREATE, TIME_MODIFIED) VALUES (8, 1314, 1, NOW(), NOW());