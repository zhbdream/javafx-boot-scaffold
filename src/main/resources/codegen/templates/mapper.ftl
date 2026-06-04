package ${basePackage}.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import ${basePackage}.entity.${className};
import org.apache.ibatis.annotations.Mapper;
<#if table.keywordColumn??>
import org.apache.ibatis.annotations.Param;

import java.util.List;
</#if>

@Mapper
public interface ${className}Mapper extends BaseMapper<${className}> {
<#if table.keywordColumn??>

    List<${className}> selectPageByKeyword(@Param("keyword") String keyword,
                                           @Param("offset") int offset,
                                           @Param("limit") int limit);

    long countByKeyword(@Param("keyword") String keyword);
</#if>
}
