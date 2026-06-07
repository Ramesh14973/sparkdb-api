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
 * Delivery notification document.
 * Collection name is dynamic: dn_{yyyyMMdd} — e.g. dn_20260607.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document
@CompoundIndex(name = "msgId_status_idx", def = "{'msgId': 1, 'status': 1}")
@CompoundIndex(name = "msisdn_status_idx", def = "{'msisdn': 1, 'status': 1}")
public class Dn {

    @Id
    private String id;

    @NotBlank(message = "dnId is required")
    @Indexed(unique = true)
    @Field("dnId")
    private String dnId;

    @NotBlank(message = "msgId is required")
    @Indexed
    @Field("msgId")
    private String msgId;

    @NotBlank(message = "msisdn is required")
    @Field("msisdn")
    private String msisdn;

    /** PENDING | DELIVERED | FAILED | EXPIRED */
    @Builder.Default
    @Indexed
    @Field("status")
    private String status = "PENDING";

    @Field("errorCode")
    private String errorCode;

    @Field("errorMessage")
    private String errorMessage;

    @Field("deliveredAt")
    private Instant deliveredAt;

    @Field("metadata")
    private Map<String, Object> metadata;

    @CreatedDate
    @Field("createdAt")
    private Instant createdAt;

    @LastModifiedDate
    @Field("updatedAt")
    private Instant updatedAt;
}
