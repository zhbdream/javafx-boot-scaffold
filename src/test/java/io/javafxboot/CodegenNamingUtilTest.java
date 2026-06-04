package io.javafxboot;

import io.javafxboot.codegen.util.CodegenNamingUtil;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CodegenNamingUtilTest {

    @Test
    void tableToClassNameStripsPrefix() {
        assertEquals("User", CodegenNamingUtil.tableToClassName("sys_user"));
        assertEquals("ReimbursementOrder", CodegenNamingUtil.tableToClassName("reimbursement_order"));
    }

    @Test
    void classToPermissionCode() {
        assertEquals("USER_MANAGE", CodegenNamingUtil.classToPermissionCode("User"));
        assertEquals("REIMBURSEMENT_ORDER_MANAGE", CodegenNamingUtil.classToPermissionCode("ReimbursementOrder"));
    }
}
