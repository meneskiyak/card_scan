package com.cardscan.cardscanbackend.repository;

import com.cardscan.cardscanbackend.entity.Contact;
import com.cardscan.cardscanbackend.entity.User;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ContactRepository extends JpaRepository<Contact, UUID> {

    @Modifying
    @Transactional
    @Query("UPDATE Contact c SET c.title = :newTitle WHERE c.title = :oldTitle")
    void updateTitleBulk(String oldTitle, String newTitle);

    List<Contact> findByFullNameContainingIgnoreCase(String name);

    List<Contact> findByUser(User user);

    Optional<Contact> findByContactIdAndUser(UUID contactId, User user);
}
