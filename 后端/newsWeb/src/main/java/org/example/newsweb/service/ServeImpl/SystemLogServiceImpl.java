package org.example.newsweb.service.ServeImpl;

import jakarta.annotation.Resource;
import org.example.newsweb.entity.SystemLog;
import org.example.newsweb.mapper.SystemLogMapper;
import org.example.newsweb.service.SystemLogService;
import org.springframework.stereotype.Service;

@Service
public class SystemLogServiceImpl implements SystemLogService {
    @Resource
    private SystemLogMapper systemLogMapper;
    @Override
    public void InsertLog(SystemLog systemLog) {
        systemLogMapper.InsertLog(systemLog);
    }
}
