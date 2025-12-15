package com.cardscan.cardscanbackend.repository;

import com.cardscan.cardscanbackend.document.MongoContact;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MongoContactRepository extends MongoRepository<MongoContact, String> {

    List<MongoContact> findByFullNameContainingIgnoreCase(String name);

    void deleteByUserId(String userId);
}