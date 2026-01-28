package cn.cdutetc;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 基于微信小程序的校园夜宵订购平台 - 启动类
 */
@SpringBootApplication
@MapperScan("cn.cdutetc.mapper")
public class YexiaoDinggouApplication {

    public static void main(String[] args) {
        SpringApplication.run(YexiaoDinggouApplication.class, args);
    }
}
