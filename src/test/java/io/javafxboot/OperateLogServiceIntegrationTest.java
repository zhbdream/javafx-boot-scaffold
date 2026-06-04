package io.javafxboot;

import com.baomidou.mybatisplus.core.metadata.IPage;
import io.javafxboot.entity.OperateLog;
import io.javafxboot.service.OperateLogService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(properties = "selenium.enabled=false")
@ActiveProfiles("demo")
class OperateLogServiceIntegrationTest {

    @Autowired
    private OperateLogService operateLogService;

    @Test
    void saveAndPageQuery() {
        OperateLog log = new OperateLog();
        log.setUsername("admin");
        log.setModule("集成测试");
        log.setOperateType("SELECT");
        log.setMethod("testMethod");
        log.setStatus(1);
        log.setCostTime(10L);
        operateLogService.saveLog(log);

        IPage<OperateLog> page = operateLogService.pageQuery(
                "admin", "集成测试", 1, null, null, 1, 10);
        assertNotNull(page);
        assertFalse(page.getRecords().isEmpty());
    }
}
