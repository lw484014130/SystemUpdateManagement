package com.vlee.common;

import java.io.Serializable;

public class R implements Serializable {
    private static final long serialVersionUID = 1L;

    private int code;
    private String text;
    private Object data;

    public R() {
    }

    public R(int code, String text, Object data) {
        this.code = code;
        this.text = text;
        this.data = data;
    }

    public static R ok() {
        return new R(1, "操作成功", null);
    }

    public static R ok(Object data) {
        return new R(1, "操作成功", data);
    }

    public static R ok(String text, Object data) {
        return new R(1, text, data);
    }

    public static R fail(String msg) {
        return new R(0, msg, null);
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }
}
