package com.rapidrise.task2_jwt_crud_api.exception;

public class UnauthorizedTaskAccessException extends RuntimeException{
    public UnauthorizedTaskAccessException(String message){
        super(message);
    }
}
