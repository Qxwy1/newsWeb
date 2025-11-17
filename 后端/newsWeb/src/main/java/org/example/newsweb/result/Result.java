package org.example.newsweb.result;

import lombok.Data;

/**
 * 后端返回统一结果</T>
 * @param <T>
 */
@Data
public class Result<T> {
    private T data;
    private Integer code;
    private String msg;



    public static <T> Result<T> success(){
        Result<T> result = new Result();
        result.code = 200;
        return result;
    }

    public static <T> Result<T> success(T data){
        Result<T> result = new Result();
        result.data = data;
        result.code = 200;
        return result;
    }

    public static <T> Result<T> error(String msg){
        Result<T> result = new Result();
        result.code = 0;
        result.msg = msg;
        return result;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }
}
