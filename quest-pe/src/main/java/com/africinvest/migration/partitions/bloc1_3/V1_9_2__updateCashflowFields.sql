insert into CashflowFields
values ((select max(fCashflow.id) from CashflowFields as fCashflow) + 1, "Realized", null, null,
        null);

