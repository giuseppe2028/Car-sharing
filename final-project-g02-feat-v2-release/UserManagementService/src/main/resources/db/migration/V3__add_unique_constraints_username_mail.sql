ALTER TABLE user_info
    ADD CONSTRAINT unique_username UNIQUE (username);

ALTER TABLE user_info
    ADD CONSTRAINT unique_mail UNIQUE (mail);