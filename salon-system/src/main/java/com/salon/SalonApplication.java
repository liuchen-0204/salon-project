package com.salon;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 时尚美发沙龙系统启动类
 */
@SpringBootApplication
@MapperScan("com.salon.modules.**.mapper")
@EnableScheduling
public class SalonApplication {

    public static void main(String[] args) {
        SpringApplication.run(SalonApplication.class, args);
        System.out.println("\n" +
                "  ╔══════════════════════════════════════════╗\n" +
                "  ║   风尚 Salon 系统启动成功 (ง •̀_•́)ง   ║\n" +
                "  ║   接口文档: http://localhost:8080/api/doc.html ║\n" +
                "  ╚══════════════════════════════════════════╝\n");
    }
}
