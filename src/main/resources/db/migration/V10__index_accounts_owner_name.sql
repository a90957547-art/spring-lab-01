-- Lab 11, task E: a migration added after the others were applied - Flyway runs only this one
create index ix_accounts_owner_name on accounts (owner_name);
