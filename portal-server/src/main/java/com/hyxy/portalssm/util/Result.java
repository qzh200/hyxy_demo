package com.hyxy.portalssm.util;

import lombok.Data;

@Data
public class Result {

    private int code;
    private Object data;
    private String msg;
    private long count;

    public Result(int code, Object data, String msg, long count) {
        this.code = code;
        this.data = data;
        this.msg = msg;
        this.count = count;
    }

    public static Result end(int code, Object data, String msg, long count) {
        return new Result(code, data, msg, count);
    }

    public static Result ok(Object data, String msg) {
        return new Result(200, data, msg, 0);
    }

    public static Result ok(String msg) {
        return new Result(200, null, msg, 0);
    }

    public static Result fail(String msg) {
        return new Result(500, null, msg, 0);
    }

    public static Result fail(int code, String msg) {
        return new Result(code, null, msg, 0);
    }
}
