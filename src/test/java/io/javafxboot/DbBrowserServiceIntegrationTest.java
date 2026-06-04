package io.javafxboot;

import io.javafxboot.codegen.service.DatabaseMetaService;
import io.javafxboot.dbbrowser.model.DbPageResult;
import io.javafxboot.dbbrowser.service.DbBrowserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = "selenium.enabled=false")
@ActiveProfiles("demo")
class DbBrowserServiceIntegrationTest {

    @Autowired
    private DatabaseMetaService databaseMetaService;

    @Autowired
    private DbBrowserService dbBrowserService;

    @Test
    void listTablesAndQueryPage() {
        assertFalse(databaseMetaService.listTables().isEmpty());
        assertTrue(databaseMetaService.listTables().contains("sys_user"));

        DbPageResult page = dbBrowserService.queryPage("sys_user", 1, 10);
        assertNotNull(page);
        assertTrue(page.getTotal() >= 1);
        assertFalse(page.getRows().isEmpty());
    }

    @Test
    void computeStatsForUserTable() {
        assertFalse(dbBrowserService.computeStats("sys_user").isEmpty());
    }
}
