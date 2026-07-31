DELETE field_option
FROM field_option
LEFT JOIN custom_field ON field_option.parent_field_id = custom_field.id
WHERE custom_field.id IS NULL;
