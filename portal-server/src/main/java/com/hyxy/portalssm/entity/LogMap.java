package com.hyxy.portalssm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("t_log_map")
public class LogMap {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String url;

    private String action;
}
