package com.rapidrise.task2_jwt_crud_api.repository;

import com.rapidrise.task2_jwt_crud_api.entity.File;
import com.rapidrise.task2_jwt_crud_api.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;


public interface FileRepository extends JpaRepository<File,Long> {
    List<File> findByUser(User user);
}
