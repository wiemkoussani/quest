DELETE t FROM presence_form_topic t JOIN presence_form p ON t.presenceForm_id = p.id WHERE p.committee_id IS NULL;

DELETE FROM presence_form WHERE committee_id IS NULL;