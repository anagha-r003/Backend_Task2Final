package com.rapidrise.task2_jwt_crud_api.dto;

import lombok.Data;

@Data
public class UpdateTaskRequest {

    private String title;
    private String description;
}
