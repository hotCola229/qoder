package com.example.backend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.backend.entity.ExternalCallLog;
import com.example.backend.mapper.ExternalCallLogMapper;
import com.example.backend.service.ExternalCallLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * 外部调用日志服务实现类
 */
@Slf4j
@Service
public class ExternalCallLogServiceImpl extends ServiceImpl<ExternalCallLogMapper, ExternalCallLog>
        implements ExternalCallLogService {

    @Override
    @Async
    public void saveLogAsync(ExternalCallLog callLog) {
        try {
            this.save(callLog);
            log.debug("外部调用日志保存成功: traceId={}, service={}, success={}", 
                     callLog.getTraceId(), callLog.getService(), callLog.getSuccess());
        } catch (Exception e) {
            // 日志保存失败不应该影响主流程
            log.error("保存外部调用日志失败: traceId={}, service={}", 
                     callLog.getTraceId(), callLog.getService(), e);
        }
    }
}