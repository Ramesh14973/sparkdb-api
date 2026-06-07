package com.sparkdb.api.service;

import com.sparkdb.api.exception.ResourceNotFoundException;
import com.sparkdb.api.model.MsgIn;
import com.sparkdb.api.util.CollectionNameUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.index.CompoundIndexDefinition;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class MsgInService {

    private final ReactiveMongoTemplate mongoTemplate;

    // Track which collections already have indexes to avoid redundant ensureIndex calls
    private final Set<String> indexedCollections = ConcurrentHashMap.newKeySet();

    // ─── READ ───────────────────────────────────────────────────────────────

    public Flux<MsgIn> findAll(String date, int page, int size, String sortField, Sort.Direction dir) {
        String col = CollectionNameUtil.msgInCollection(date);
        Query query = new Query()
                .with(PageRequest.of(page, size, Sort.by(dir, sortField)));
        return ensureIndexes(col).thenMany(mongoTemplate.find(query, MsgIn.class, col));
    }

    public Flux<MsgIn> findAll(int page, int size, String sortField, Sort.Direction dir) {
        return findAll(CollectionNameUtil.today(), page, size, sortField, dir);
    }

    public Mono<MsgIn> findById(String id) {
        return findById(CollectionNameUtil.today(), id);
    }

    public Mono<MsgIn> findById(String date, String id) {
        String col = CollectionNameUtil.msgInCollection(date);
        return mongoTemplate.findById(id, MsgIn.class, col)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(
                        "MsgIn not found: id=" + id + ", collection=" + col)));
    }

    public Mono<MsgIn> findByMsgId(String msgId) {
        return findByMsgId(CollectionNameUtil.today(), msgId);
    }

    public Mono<MsgIn> findByMsgId(String date, String msgId) {
        String col = CollectionNameUtil.msgInCollection(date);
        Query query = Query.query(Criteria.where("msgId").is(msgId));
        return mongoTemplate.findOne(query, MsgIn.class, col)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(
                        "MsgIn not found: msgId=" + msgId + ", collection=" + col)));
    }

    public Flux<MsgIn> findByStatus(String date, String status) {
        String col = CollectionNameUtil.msgInCollection(date);
        Query query = Query.query(Criteria.where("status").is(status));
        return mongoTemplate.find(query, MsgIn.class, col);
    }

    public Mono<Long> count(String date) {
        String col = CollectionNameUtil.msgInCollection(date);
        return mongoTemplate.count(new Query(), MsgIn.class, col);
    }

    // ─── CREATE ─────────────────────────────────────────────────────────────

    public Mono<MsgIn> create(MsgIn msgIn) {
        String col = CollectionNameUtil.msgInCollection();
        msgIn.setCreatedAt(Instant.now());
        msgIn.setUpdatedAt(Instant.now());
        return ensureIndexes(col).then(mongoTemplate.save(msgIn, col));
    }

    // Bulk insert for batch ingestion — optimized for high-throughput pipelines
    public Flux<MsgIn> createBatch(Flux<MsgIn> messages) {
        String col = CollectionNameUtil.msgInCollection();
        return ensureIndexes(col).thenMany(
                messages.flatMap(msg -> {
                    msg.setCreatedAt(Instant.now());
                    msg.setUpdatedAt(Instant.now());
                    return mongoTemplate.save(msg, col);
                })
        );
    }

    // ─── UPDATE ─────────────────────────────────────────────────────────────

    public Mono<MsgIn> update(String id, MsgIn updated) {
        return update(CollectionNameUtil.today(), id, updated);
    }

    public Mono<MsgIn> update(String date, String id, MsgIn updated) {
        String col = CollectionNameUtil.msgInCollection(date);
        return mongoTemplate.findById(id, MsgIn.class, col)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(
                        "MsgIn not found: id=" + id + ", collection=" + col)))
                .flatMap(existing -> {
                    updated.setId(existing.getId());
                    updated.setCreatedAt(existing.getCreatedAt());
                    updated.setUpdatedAt(Instant.now());
                    return mongoTemplate.save(updated, col);
                });
    }

    public Mono<MsgIn> patchStatus(String id, String status) {
        return patchStatus(CollectionNameUtil.today(), id, status);
    }

    public Mono<MsgIn> patchStatus(String date, String id, String status) {
        String col = CollectionNameUtil.msgInCollection(date);
        Query query = Query.query(Criteria.where("_id").is(id));
        Update update = new Update().set("status", status).set("updatedAt", Instant.now());
        return mongoTemplate.findAndModify(query, update,
                        org.springframework.data.mongodb.core.FindAndModifyOptions.options().returnNew(true),
                        MsgIn.class, col)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(
                        "MsgIn not found: id=" + id + ", collection=" + col)));
    }

    // ─── DELETE ─────────────────────────────────────────────────────────────

    public Mono<Void> delete(String id) {
        return delete(CollectionNameUtil.today(), id);
    }

    public Mono<Void> delete(String date, String id) {
        String col = CollectionNameUtil.msgInCollection(date);
        return mongoTemplate.findById(id, MsgIn.class, col)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(
                        "MsgIn not found: id=" + id + ", collection=" + col)))
                .flatMap(doc -> mongoTemplate.remove(doc, col))
                .then();
    }

    public Mono<Long> deleteByStatus(String date, String status) {
        String col = CollectionNameUtil.msgInCollection(date);
        Query query = Query.query(Criteria.where("status").is(status));
        return mongoTemplate.remove(query, MsgIn.class, col)
                .map(result -> result.getDeletedCount());
    }

    // ─── INDEX MANAGEMENT ───────────────────────────────────────────────────

    private Mono<Void> ensureIndexes(String collectionName) {
        if (indexedCollections.contains(collectionName)) {
            return Mono.empty();
        }
        return mongoTemplate.indexOps(collectionName)
                .ensureIndex(new Index().on("msgId", Sort.Direction.ASC).unique())
                .then(mongoTemplate.indexOps(collectionName)
                        .ensureIndex(new Index().on("status", Sort.Direction.ASC)))
                .then(mongoTemplate.indexOps(collectionName)
                        .ensureIndex(new Index().on("source", Sort.Direction.ASC)))
                .then(mongoTemplate.indexOps(collectionName)
                        .ensureIndex(new Index().on("destination", Sort.Direction.ASC)))
                .then(mongoTemplate.indexOps(collectionName)
                        .ensureIndex(new Index().on("createdAt", Sort.Direction.DESC)))
                .doOnSuccess(v -> indexedCollections.add(collectionName))
                .then();
    }
}
