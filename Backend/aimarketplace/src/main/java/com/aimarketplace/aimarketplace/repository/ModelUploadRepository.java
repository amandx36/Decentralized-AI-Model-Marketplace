package com.aimarketplace.aimarketplace.repository;

import com.aimarketplace.aimarketplace.entity.ModelUpload;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface ModelUploadRepository extends MongoRepository<ModelUpload, String> {
    // for finding the status  of the model 

    List<ModelUpload> findByStatus(String status);

    long countByStatus(String status);
}
