package com.gdou.common;

public class BusinessException extends RuntimeException{
    private final Integer code;

    public BusinessException(String message) {
        super(message);
        this.code = ResultCode.ERROR.getCode();
    }

    public BusinessException(Integer code, String message){
        super(message);//消息交给父类保存，getmessage（）可取
        this.code = code;
    }
    public Integer getCode(){
        return code;
    }

    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
    }
}
