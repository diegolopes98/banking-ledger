INSERT INTO
    ledger.accounts (id, full_name, type, currency, balance, version, created_at, updated_at)
VALUES
        ('c17619b4-b8a6-4a5c-83e3-618ce2b9ccaf'::uuid, 'John Doe', 'MERCHANT', 'USD', 0, 1, NOW(), NOW()),
       ('98925a87-7185-46fd-919e-7c05af0cdcb2'::uuid, 'Jane Doe', 'MERCHANT', 'USD', 100, 1, NOW(), NOW()),
       ('d121f364-000f-40fe-a57e-4638c7db7c45'::uuid, 'Jane Smith', 'MERCHANT', 'EUR', 100, 1, NOW(), NOW()),
       ('a884dffa-a44c-4274-beea-c83f7d03b689'::uuid, 'John Smith', 'MERCHANT', 'EUR', 1000, 1, NOW(), NOW());

INSERT INTO
    ledger.transactions (id, account_id, type, amount, payment_reference, created_at, updated_at)
VALUES
    ('65dff60a-34db-4513-a716-b56ff7a84708'::uuid, 'c17619b4-b8a6-4a5c-83e3-618ce2b9ccaf'::uuid, 'CREDIT', 0, 'Initial balance', NOW(), NOW()),
    ('debef05b-d9e1-4b6b-b834-7b2ef1c0237b'::uuid, '98925a87-7185-46fd-919e-7c05af0cdcb2'::uuid, 'CREDIT', 100, 'Initial balance', NOW(), NOW()),
    ('c363b64e-97c1-4662-8302-3796ac12d62b'::uuid, 'd121f364-000f-40fe-a57e-4638c7db7c45'::uuid, 'CREDIT', 100, 'Initial balance', NOW(), NOW()),
    ('61925120-9d3d-4386-b618-ff031d8a054c'::uuid, 'a884dffa-a44c-4274-beea-c83f7d03b689'::uuid, 'CREDIT', 1000, 'Initial balance', NOW(), NOW());