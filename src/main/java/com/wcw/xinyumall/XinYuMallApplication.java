package com.wcw.xinyumall;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan("com.wcw.xinyumall.mapper")
@SpringBootApplication
public class XinYuMallApplication {

    public static void main(String[] args) {
        SpringApplication.run(XinYuMallApplication.class, args);
    }

}
