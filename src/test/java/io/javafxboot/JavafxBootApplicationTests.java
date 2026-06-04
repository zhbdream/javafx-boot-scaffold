package io.javafxboot;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "selenium.enabled=false",
        "app.init-default-admin=false",
        "spring.autoconfigure.exclude="
                + "org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration,"
                + "com.alibaba.druid.spring.boot.autoconfigure.DruidDataSourceAutoConfiguration,"
                + "com.baomidou.mybatisplus.autoconfigure.MybatisPlusAutoConfiguration"
})
class JavafxBootApplicationTests {

    @Test
    void contextLoads() {
    }
}
