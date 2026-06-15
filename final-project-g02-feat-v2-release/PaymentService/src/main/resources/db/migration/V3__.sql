ALTER TABLE paypal_outbox_events
    ADD status VARCHAR(255);

ALTER TABLE paypal_outbox_events
    ALTER COLUMN status SET NOT NULL;