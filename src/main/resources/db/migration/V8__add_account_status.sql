-- Lab 11: the second migration - a new column with a default, so existing rows stay valid
alter table accounts
    add column status varchar(20) not null default 'ACTIVE';
