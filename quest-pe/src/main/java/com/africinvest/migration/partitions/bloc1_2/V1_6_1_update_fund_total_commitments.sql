

update Fund as ff,
    (select f.id as fid ,sum(sh.commitment) as comm from Fund as f inner join FundShareholding as sh on sh.fund_id=f.id group by f.id) as res
set ff.totalCommitment=res.comm
where res.fid=ff.id ;

