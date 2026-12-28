package com.wangjin.ai.system.model.query;
import com.wangjin.common.base.BasePageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
@Schema(description = "管理端分页查询（每页最多200条）")
public class AdminPageQuery extends BasePageQuery {
    @Override public long getPageNum() { return Math.max(1, super.getPageNum()); }
    @Override public long getPageSize() { return Math.max(1, Math.min(200, super.getPageSize())); }
}
