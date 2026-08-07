package com.hyxy.portalssm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

@Data
@TableName("t_log")
public class Log {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String action;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;

    private String url;

    private String method;

    private String ip;

    private Long userId;

    private String request;

    private String type;

    private String module;

    private String username;

    private String nickname;

    private String actionName;
}
