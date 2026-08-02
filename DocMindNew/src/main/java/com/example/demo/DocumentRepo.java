package com.example.demo;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;



@Repository
public interface DocumentRepo extends JpaRepository<DocumentModel, UUID> {
    List<DocumentModel> findByUserId(String userId);
}
