package com.example.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.backend.entity.ExternalCallLog;

/**
 * 外部调用日志服务接口
 */
public interface ExternalCallLogService extends IService<ExternalCallLog> {
    
    /**
     * 保存调用日志（异步执行，不影响主流程）
     * 
     * @param log 调用日志实体
     */
    void saveLogAsync(ExternalCallLog log);
}