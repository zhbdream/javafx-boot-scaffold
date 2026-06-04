package ${basePackage}.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import ${basePackage}.entity.${className};
import ${basePackage}.exception.BusinessException;
import ${basePackage}.mapper.${className}Mapper;
import ${basePackage}.service.${className}Service;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class ${className}ServiceImpl extends ServiceImpl<${className}Mapper, ${className}> implements ${className}Service {

    @Override
    @${basePackage}.annotation.Log(module = "${moduleName}", operateType = "SELECT", saveRequestParam = false)
    public List<${className}> listAll(String keyword) {
        LambdaQueryWrapper<${className}> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(w -> {
<#if table.keywordColumn??>
                w.like(${className}::get${table.keywordColumn.fieldName?cap_first}, keyword.trim());
<#elseif table.listColumns?size gt 0>
                w.like(${className}::get${table.listColumns[0].fieldName?cap_first}, keyword.trim());
<#else>
                w.eq(${className}::getId, keyword.trim());
</#if>
            });
        }
        wrapper.orderByDesc(${className}::getId);
        return list(wrapper);
    }

    @Override
    @${basePackage}.annotation.Log(module = "${moduleName}", operateType = "INSERT")
    public void createRecord(${className} record) {
        if (record == null) {
            throw new BusinessException("数据不能为空");
        }
        save(record);
    }

    @Override
    @${basePackage}.annotation.Log(module = "${moduleName}", operateType = "UPDATE")
    public void updateRecord(${className} record) {
        if (record == null || record.getId() == null) {
            throw new BusinessException("ID不能为空");
        }
        if (getById(record.getId()) == null) {
            throw new BusinessException("记录不存在");
        }
        updateById(record);
    }

    @Override
    @${basePackage}.annotation.Log(module = "${moduleName}", operateType = "DELETE")
    public void deleteRecord(Long id) {
        if (id == null) {
            throw new BusinessException("ID不能为空");
        }
        if (getById(id) == null) {
            throw new BusinessException("记录不存在");
        }
        removeById(id);
    }
}
