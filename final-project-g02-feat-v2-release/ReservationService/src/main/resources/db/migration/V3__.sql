ALTER TABLE active_reservations
    ADD reassignment_required BOOLEAN;

UPDATE active_reservations SET reassignment_required = false;
