UPDATE MailTemplate
SET html_data = REPLACE(
        html_data,
        '{{RequestText}}',
        '{{requestText}}'
                )
WHERE relatedTo = 'NOTIFICATION'
  AND relatedEvent = 'MORE_INFO_REQUEST';

UPDATE MailTemplate
SET json_data = REPLACE(
        json_data,
        '{{RequestText}}',
        '{{requestText}}'
                )
WHERE relatedTo = 'NOTIFICATION'
  AND relatedEvent = 'MORE_INFO_REQUEST';