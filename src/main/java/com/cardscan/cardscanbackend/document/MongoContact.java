package com.cardscan.cardscanbackend.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import lombok.Data;
import java.util.List;

@Data
@Document(collection = "contacts")
public class MongoContact {

    @Id
    private String id;

    private String userId;

    @Indexed
    private String fullName;

    private String title;
    private String organizationName;
    private String note;

    private List<String> phones;
    private List<String> emails;
    private List<String> websites;
    private List<String> addresses;


    private List<MongoTag> tags;

    @Data
    public static class MongoTag {
        private String name;
        private String category;

        public MongoTag() {}
        public MongoTag(String name, String category) {
            this.name = name;
            this.category = category;
        }
    }
}