delete
from ShareholdingSimpleParameter
where header_id in (select id
                    from ShareholdingEventHeader
                    where id not in
                          (select header_id from ShareholdingEvent where header_id is not null));

delete
from ShareholdingCapitalIncreaseParameter
where header_id in (select id
                    from ShareholdingEventHeader
                    where id not in
                          (select header_id from ShareholdingEvent where header_id is not null));

delete
from ShareholdingEventHeader
where id not in (select header_id from ShareholdingEvent where header_id is not null);

