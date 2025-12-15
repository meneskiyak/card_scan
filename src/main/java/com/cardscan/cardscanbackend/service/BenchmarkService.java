package com.cardscan.cardscanbackend.service;

import com.cardscan.cardscanbackend.document.MongoContact;
import com.cardscan.cardscanbackend.entity.Contact;
import com.cardscan.cardscanbackend.entity.User;
import com.cardscan.cardscanbackend.repository.ContactRepository;
import com.cardscan.cardscanbackend.repository.MongoContactRepository;
import com.mongodb.WriteConcern;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class BenchmarkService {

    private final ContactRepository sqlRepository;
    private final MongoContactRepository mongoRepository;

    private final MongoTemplate mongoTemplate;

    public BenchmarkService(ContactRepository sqlRepository, MongoContactRepository mongoRepository, MongoTemplate mongoTemplate) {
        this.sqlRepository = sqlRepository;
        this.mongoRepository = mongoRepository;
        this.mongoTemplate = mongoTemplate;
    }

    @Transactional
    public long testSqlInsert(int count, User user) {
        long start = System.currentTimeMillis();
        List<Contact> contacts = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Contact c = new Contact();
            c.setFullName("Test Person " + i);
            c.setTitle("Old Title");
            c.setUser(user);
            contacts.add(c);
        }
        sqlRepository.saveAll(contacts);
        return System.currentTimeMillis() - start;
    }

    public long testMongoInsert(int count, String userId) {
        long start = System.currentTimeMillis();
        List<MongoContact> contacts = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            MongoContact c = new MongoContact();
            c.setUserId(userId);
            c.setFullName("Test Person " + i);
            c.setTitle("Old Title");
            c.setOrganizationName("Mongo Corp");
            contacts.add(c);
        }

        mongoTemplate.setWriteConcern(WriteConcern.UNACKNOWLEDGED);

        mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, MongoContact.class)
                .insert(contacts)
                .execute();

        mongoTemplate.setWriteConcern(WriteConcern.ACKNOWLEDGED);

        return System.currentTimeMillis() - start;
    }

    @Transactional(readOnly = true)
    public long testSqlRead() {
        long start = System.currentTimeMillis();
        sqlRepository.findAll();
        return System.currentTimeMillis() - start;
    }

    public long testMongoRead() {
        long start = System.currentTimeMillis();
        mongoRepository.findAll();
        return System.currentTimeMillis() - start;
    }

    @Transactional(readOnly = true)
    public long testSqlSearch(String keyword) {
        long start = System.currentTimeMillis();
        sqlRepository.findByFullNameContainingIgnoreCase(keyword);
        return System.currentTimeMillis() - start;
    }

    public long testMongoSearch(String keyword) {
        long start = System.currentTimeMillis();
        mongoRepository.findByFullNameContainingIgnoreCase(keyword);
        return System.currentTimeMillis() - start;
    }

    @Transactional
    public long testSqlUpdate() {
        long start = System.currentTimeMillis();
        sqlRepository.updateTitleBulk("Old Title", "New Title");
        return System.currentTimeMillis() - start;
    }

    public long testMongoUpdate() {
        long start = System.currentTimeMillis();

        Query query = new Query(Criteria.where("title").is("Old Title"));
        Update update = new Update().set("title", "New Title");

        mongoTemplate.updateMulti(query, update, MongoContact.class);

        return System.currentTimeMillis() - start;
    }

    public void cleanup() {
        mongoRepository.deleteAll();
    }
}