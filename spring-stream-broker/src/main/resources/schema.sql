create table if not exists consumer_offsets (
    group_id varchar(200) not null,
    topic varchar(200) not null,
    partition_id int not null,
    committed_offset bigint not null,
    metadata varchar(500),
    updated_at bigint not null,
    primary key (group_id, topic, partition_id)
);
