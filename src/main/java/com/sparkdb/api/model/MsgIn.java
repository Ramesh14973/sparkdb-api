package com.sparkdb.api.model;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.util.Map;

/**
 * Inbound message document.
 * Collection name is dynamic: msgin_{yyyyMMdd} — e.g. msgin_20260607.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document
@CompoundIndex(name = "source_status_idx", def = "{'source': 1, 'status': 1}")
@CompoundIndex(name = "destination_status_idx", def = "{'destination': 1, 'status': 1}")
public class MsgIn {

    @Id
    private String id;

    @NotBlank(message = "msgId is required")
    @Indexed(unique = true)
    @Field("msgId")
    private String msgId;

    @NotBlank(message = "source is required")
    @Field("source")
    private String source;

    @NotBlank(message = "destination is required")
    @Field("destination")
    private String destination;

    @NotBlank(message = "content is required")
    @Field("content")
    private String content;

    /** RECEIVED | PROCESSING | PROCESSED | FAILED */
    @Builder.Default
    @Indexed
    @Field("status")
    private String status = "RECEIVED";

    @Builder.Default
    @Field("priority")
    private Integer priority = 0;

    @Field("metadata")
    private Map<String, Object> metadata;

    @CreatedDate
    @Field("createdAt")
    private Instant createdAt;

    @LastModifiedDate
    @Field("updatedAt")
    private Instant updatedAt;
}
