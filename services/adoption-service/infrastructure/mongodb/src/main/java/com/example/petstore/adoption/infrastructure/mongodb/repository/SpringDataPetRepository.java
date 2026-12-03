package com.example.petstore.adoption.infrastructure.mongodb.repository;

import com.example.petstore.adoption.infrastructure.mongodb.document.PetDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface SpringDataPetRepository extends MongoRepository<PetDocument, String> {
}
