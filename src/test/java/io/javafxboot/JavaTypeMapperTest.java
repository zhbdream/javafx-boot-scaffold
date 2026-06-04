package io.javafxboot;

import io.javafxboot.codegen.util.JavaTypeMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JavaTypeMapperTest {

    @Test
    void mapsDecimalToBigDecimal() {
        assertEquals("java.math.BigDecimal", JavaTypeMapper.toJavaType("DECIMAL", 10));
    }

    @Test
    void mapsDateTimeToLocalDateTime() {
        assertEquals("java.time.LocalDateTime", JavaTypeMapper.toJavaType("DATETIME", 0));
    }

    @Test
    void mapsDateToLocalDate() {
        assertEquals("java.time.LocalDate", JavaTypeMapper.toJavaType("DATE", 0));
    }

    @Test
    void simpleNameStripsPackage() {
        assertEquals("BigDecimal", JavaTypeMapper.simpleName("java.math.BigDecimal"));
    }
}
