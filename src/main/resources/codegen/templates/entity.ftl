package ${basePackage}.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
<#assign importDate = false>
<#assign importDateTime = false>
<#assign importBigDecimal = false>
<#list table.columns as col>
<#if col.javaType == "java.time.LocalDate"><#assign importDate = true></#if>
<#if col.javaType == "java.time.LocalDateTime"><#assign importDateTime = true></#if>
<#if col.javaType == "java.math.BigDecimal"><#assign importBigDecimal = true></#if>
</#list>
<#if importDate>
import java.time.LocalDate;
</#if>
<#if importDateTime>
import java.time.LocalDateTime;
</#if>
<#if importBigDecimal>
import java.math.BigDecimal;
</#if>

/**
 * ${moduleName}
 *
 * @author ${author}
 * @date ${date}
 */
@Data
@TableName("${tableName}")
public class ${className} {

<#list table.columns as col>
<#if col.primaryKey>
    @TableId(type = IdType.AUTO)
</#if>
    <#if col.columnComment?has_content && col.columnComment != col.columnName>
    /** ${col.columnComment} */
    </#if>
    private ${col.javaTypeSimple} ${col.fieldName};

</#list>
}
