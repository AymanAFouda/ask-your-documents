package com.aymanfouda.askyourdocuments.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.ai.document.Document;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@Repository
@RequiredArgsConstructor
public class VectorStoreChunkRepository {

    private static final String FIND_ADJACENT_CHUNKS_SQL = """
        SELECT
            id::text AS id,
            content,
            metadata::text AS metadata_json
        FROM vector_store
        WHERE metadata ->> 'document_id' = ?
          AND (metadata ->> 'chunk_index')::integer BETWEEN ? AND ?
          AND (metadata ->> 'chunk_index')::integer <> ?
        ORDER BY (metadata ->> 'chunk_index')::integer
        """;

    private static final TypeReference<Map<String, Object>> METADATA_TYPE = 
        new TypeReference<>() {};

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public List<org.springframework.ai.document.Document> findAdjacentChunks(
        UUID documentId,
        int chunkIndex
    ) {

        int firstIndex = Math.max(0, chunkIndex - 1);
        int lastIndex = chunkIndex + 1;

        return jdbcTemplate.query(
            FIND_ADJACENT_CHUNKS_SQL,
            this::mapDocument,
            documentId.toString(),
            firstIndex,
            lastIndex,
            chunkIndex
        );
    }

    private org.springframework.ai.document.Document mapDocument(
        ResultSet resultSet,
        int rowNum
    ) throws SQLException {

        Map<String, Object> metadata;

        try {
            metadata = objectMapper.readValue(
                resultSet.getString("metadata_json"),
                METADATA_TYPE
            );
        } catch (Exception e) {
            throw new SQLException("Failed to deserialize chunk metadata.", e);
        }

        return Document.builder()
            .id(resultSet.getString("id"))
            .text(resultSet.getString("content"))
            .metadata(metadata)
            .build();
    }
}