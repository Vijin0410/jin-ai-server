package com.wangjin.ai.system.converter;

import com.wangjin.ai.system.model.entity.SysFile;
import com.wangjin.ai.system.model.vo.SysFileVO;
import org.mapstruct.Mapper;

/**
 * 文件对象转换器。
 */
@Mapper(componentModel = "spring")
public interface SysFileConverter {

    SysFileVO entity2Vo(SysFile entity);
}
