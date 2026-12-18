package com.voice.admin.system.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.voice.admin.system.dataobject.SysOperationLogDO;
import com.voice.admin.system.model.SysOperationLogQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 操作日志只追加。
 *
 * @author scx
 */
@Mapper
public interface SysOperationLogMapper extends BaseMapper<SysOperationLogDO> {
    /**
     * 按条件分页查询操作日志。总数和翻页由 MyBatis-Plus 分页插件处理。
     *
     * @param page  页码和每页条数
     * @param query 筛选条件
     * @return 当前页，含总条数
     */
    @Select("""
            <script>
            SELECT * FROM sys_operation_log
            """ + SysOperationLogSql.FILTER + """
            ORDER BY id DESC
            </script>
            """)
    Page<SysOperationLogDO> page(Page<SysOperationLogDO> page, @Param("query") SysOperationLogQuery query);
}
