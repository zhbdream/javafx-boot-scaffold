<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN" "http://mybatis.org/dtd/mybatis-3-mapper.dtd">
<mapper namespace="${basePackage}.mapper.${className}Mapper">

    <!--
      说明：增删改查由 MyBatis Plus BaseMapper 自动实现。
      下方为可选的关键词分页查询（需在 Service 中调用）。
    -->

    <resultMap id="BaseResultMap" type="${basePackage}.entity.${className}">
<#list table.columns as col>
<#if col.primaryKey>
        <id column="${col.columnName}" property="${col.fieldName}" />
<#else>
        <result column="${col.columnName}" property="${col.fieldName}" />
</#if>
</#list>
    </resultMap>

    <sql id="Base_Column_List">
<#list table.columns as col>
        ${col.columnName}<#if col?has_next>,</#if>
</#list>
    </sql>

<#if table.keywordColumn??>
    <select id="selectPageByKeyword" resultMap="BaseResultMap">
        SELECT <include refid="Base_Column_List" />
        FROM ${tableName}
        <where>
            <if test="keyword != null and keyword != ''">
                ${table.keywordColumn.columnName} LIKE CONCAT('%', #{keyword}, '%')
            </if>
        </where>
        ORDER BY ${table.primaryKeyColumn.columnName} DESC
        LIMIT #{limit} OFFSET #{offset}
    </select>

    <select id="countByKeyword" resultType="long">
        SELECT COUNT(*)
        FROM ${tableName}
        <where>
            <if test="keyword != null and keyword != ''">
                ${table.keywordColumn.columnName} LIKE CONCAT('%', #{keyword}, '%')
            </if>
        </where>
    </select>
</#if>

</mapper>
