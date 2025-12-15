
CREATE TYPE tagcategory AS ENUM ('WORK', 'SCHOOL', 'SERVICES', 'PERSONAL', 'EVENT', 'TITLE', 'OTHER');


ALTER TABLE tags
    ADD COLUMN category tagcategory DEFAULT 'OTHER' NOT NULL;

CREATE INDEX idx_tags_category ON tags(category);