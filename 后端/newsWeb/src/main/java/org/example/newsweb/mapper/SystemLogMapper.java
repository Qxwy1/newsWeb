package org.example.newsweb.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.example.newsweb.entity.SystemLog;

@Mapper
public interface SystemLogMapper {
    @Insert("insert into system_log(email,method,call_time) values (#{email} ,#{method} ,#{callTime} )")
    void InsertLog(SystemLog systemLog);
}
