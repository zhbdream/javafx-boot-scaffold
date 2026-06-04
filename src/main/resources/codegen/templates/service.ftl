package ${basePackage}.service;

import com.baomidou.mybatisplus.extension.service.IService;
import ${basePackage}.entity.${className};

import java.util.List;

public interface ${className}Service extends IService<${className}> {

    List<${className}> listAll(String keyword);

    void createRecord(${className} record);

    void updateRecord(${className} record);

    void deleteRecord(Long id);
}
