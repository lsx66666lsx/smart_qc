use voice_robot;
-- 更新质检菜单的状态
UPDATE voice_robot.t_uac_page_function
SET STATUS = 1,
    TIME_MODIFIED = NOW()
WHERE ID IN (
             1295,1296,1297,1298,1299,
             1300,1301,1302,1303,1304,
             1305,1306,1307,1308,1309,
             1310,1311,1312,1313,1314
    );

-- 更新质检员角色的状态
UPDATE voice_robot.t_uac_role
SET STATUS = 1,
    TIME_MODIFIED = NOW()
WHERE ID =10001;
