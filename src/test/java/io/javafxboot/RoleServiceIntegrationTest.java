package io.javafxboot;

import io.javafxboot.entity.Role;
import io.javafxboot.service.RoleService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = "selenium.enabled=false")
@ActiveProfiles("demo")
class RoleServiceIntegrationTest {

    @Autowired
    private RoleService roleService;

    @Test
    void createAndListRole() {
        String code = "TEST_" + System.currentTimeMillis();
        Role role = new Role();
        role.setRoleCode(code);
        role.setRoleName("集成测试角色");
        role.setDescription("demo profile 集成测试");
        roleService.createRole(role);

        assertTrue(roleService.listAll().stream()
                .anyMatch(r -> code.equals(r.getRoleCode())));
    }
}
