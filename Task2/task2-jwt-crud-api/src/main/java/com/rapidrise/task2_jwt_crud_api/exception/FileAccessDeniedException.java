package com.rapidrise.task2_jwt_crud_api.exception;

public class FileAccessDeniedException extends RuntimeException{
    public FileAccessDeniedException(String message){
        super(message);
    }

}
