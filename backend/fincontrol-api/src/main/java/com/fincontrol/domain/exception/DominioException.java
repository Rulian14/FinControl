package com.fincontrol.domain.exception;
public class DominioException extends RuntimeException{
    protected  DominioException(String msg){
        super(msg);
    }

    protected DominioException(String msg, Throwable cause) {
        super(msg, cause);
    }
}
