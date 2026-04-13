package com.example.streambroker.offset;

import com.example.streambroker.core.TopicPartition;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalLong;

@Repository
public class JdbcOffsetStore implements OffsetStore {
    private final JdbcTemplate jdbcTemplate;

    public JdbcOffsetStore(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public OptionalLong getCommittedOffset(String groupId, String topic, int partition) {
        List<Long> rows = jdbcTemplate.query(
                "select committed_offset from consumer_offsets where group_id = ? and topic = ? and partition_id = ?",
                (rs, rowNum) -> rs.getLong(1),
                groupId, topic, partition
        );
        if (rows.isEmpty()) {
            return OptionalLong.empty();
        }
        return OptionalLong.of(rows.get(0));
    }

    @Override
    public void commit(String groupId, String topic, int partition, long offset, String metadata) {
        jdbcTemplate.update(
                "merge into consumer_offsets key(group_id, topic, partition_id) values (?, ?, ?, ?, ?, ?)",
                groupId,
                topic,
                partition,
                offset,
                metadata,
                System.currentTimeMillis()
        );
    }

    @Override
    public Map<TopicPartition, Long> getCommittedOffsets(String groupId) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "select topic, partition_id, committed_offset from consumer_offsets where group_id = ?",
                groupId
        );
        Map<TopicPartition, Long> out = new HashMap<>();
        for (Map<String, Object> row : rows) {
            String topic = (String) row.get("topic");
            int partition = ((Number) row.get("partition_id")).intValue();
            long offset = ((Number) row.get("committed_offset")).longValue();
            out.put(new TopicPartition(topic, partition), offset);
        }
        return out;
    }
}
