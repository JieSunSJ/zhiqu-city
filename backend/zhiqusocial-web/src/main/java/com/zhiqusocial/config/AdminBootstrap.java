package com.zhiqusocial.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhiqusocial.entity.User;
import com.zhiqusocial.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 启动时确保 user.role 列存在，并初始化默认管理员 admin / 123456
 */
@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class AdminBootstrap implements ApplicationRunner {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public void run(ApplicationArguments args) {
        ensureRoleColumn();
        ensureAdminUser();
    }

    private void ensureRoleColumn() {
        try {
            Integer count = jdbcTemplate.queryForObject(
                    """
                    SELECT COUNT(*) FROM information_schema.COLUMNS
                    WHERE TABLE_SCHEMA = DATABASE()
                      AND TABLE_NAME = 'user'
                      AND COLUMN_NAME = 'role'
                    """,
                    Integer.class);
            if (count != null && count == 0) {
                jdbcTemplate.execute(
                        "ALTER TABLE `user` ADD COLUMN `role` TINYINT NOT NULL DEFAULT 0 COMMENT '角色 0普通用户 1管理员' AFTER `intro`");
                log.info("已为 user 表添加 role 列");
            }
        } catch (Exception e) {
            log.warn("检查/添加 role 列失败（可忽略若已存在）: {}", e.getMessage());
        }
    }

    private void ensureAdminUser() {
        Long admins = userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getRole, 1));
        if (admins != null && admins > 0) {
            return;
        }
        User exists = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, "admin"));
        if (exists != null) {
            exists.setRole(1);
            exists.setStatus(1);
            userMapper.updateById(exists);
            log.info("已将现有账号 admin 设为管理员");
            return;
        }
        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("123456"));
        admin.setNickname("系统管理员");
        admin.setRole(1);
        admin.setStatus(1);
        userMapper.insert(admin);
        log.info("已创建默认管理员账号 admin / 123456，请登录后尽快修改密码");
    }
}
