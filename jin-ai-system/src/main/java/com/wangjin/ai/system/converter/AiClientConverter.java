package com.wangjin.ai.system.converter;

import com.wangjin.ai.system.model.entity.AiClient;
import com.wangjin.ai.system.model.entity.AiClientMapping;
import com.wangjin.ai.system.model.form.AiClientForm;
import com.wangjin.ai.system.model.form.AiClientMappingForm;
import com.wangjin.ai.system.model.vo.AiClientVO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AiClientConverter {

    AiClient toEntity(AiClientForm form);

    AiClientMapping toMapping(AiClientMappingForm form, String clientId);

    AiClientVO toVO(AiClient client, boolean trustAvailable);
}
