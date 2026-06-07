package com.sparkdb.api.service;

import com.sparkdb.api.exception.ResourceNotFoundException;
import com.sparkdb.api.model.Dn;
import com.sparkdb.api.util.CollectionNameUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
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
public class DnService {

    private final ReactiveMongoTemplate mongoTemplate;

    private final Set<String> indexedCollections = ConcurrentHashMap.newKeySet();

    // ─── READ ───────────────────────────────────────────────────────────────

    public Flux<Dn> findAll(String date, int page, int size, String sortField, Sort.Direction dir) {
        String col = CollectionNameUtil.dnCollection(date);
        Query query = new Query()
                .with(PageRequest.of(page, size, Sort.by(dir, sortField)));
        return ensureIndexes(col).thenMany(mongoTemplate.find(query, Dn.class, col));
    }

    public Flux<Dn> findAll(int page, int size, String sortField, Sort.Direction dir) {
        return findAll(CollectionNameUtil.today(), page, size, sortField, dir);
    }

    public Mono<Dn> findById(String id) {
        return findById(CollectionNameUtil.today(), id);
    }

    public Mono<Dn> findById(String date, String id) {
        String col = CollectionNameUtil.dnCollection(date);
        return mongoTemplate.findById(id, Dn.class, col)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(
                        "Dn not found: id=" + id + ", collection=" + col)));
    }

    public Mono<Dn> findByDnId(String dnId) {
        return findByDnId(CollectionNameUtil.today(), dnId);
    }

    public Mono<Dn> findByDnId(String date, String dnId) {
        String col = CollectionNameUtil.dnCollection(date);
        Query query = Query.query(Criteria.where("dnId").is(dnId));
        return mongoTemplate.findOne(query, Dn.class, col)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(
                        "Dn not found: dnId=" + dnId + ", collection=" + col)));
    }

    public Flux<Dn> findByMsgId(String date, String msgId) {
        String col = CollectionNameUtil.dnCollection(date);
        Query query = Query.query(Criteria.where("msgId").is(msgId));
        return mongoTemplate.find(query, Dn.class, col);
    }

    public Flux<Dn> findByStatus(String date, String status) {
        String col = CollectionNameUtil.dnCollection(date);
        Query query = Query.query(Criteria.where("status").is(status));
        return mongoTemplate.find(query, Dn.class, col);
    }

    public Flux<Dn> findByMsisdn(String date, String msisdn) {
        String col = CollectionNameUtil.dnCollection(date);
        Query query = Query.query(Criteria.where("msisdn").is(msisdn));
        return mongoTemplate.find(query, Dn.class, col);
    }

    public Mono<Long> count(String date) {
        String col = CollectionNameUtil.dnCollection(date);
        return mongoTemplate.count(new Query(), Dn.class, col);
    }

    // ─── CREATE ─────────────────────────────────────────────────────────────

    public Mono<Dn> create(Dn dn) {
        String col = CollectionNameUtil.dnCollection();
        dn.setCreatedAt(Instant.now());
        dn.setUpdatedAt(Instant.now());
        return ensureIndexes(col).then(mongoTemplate.save(dn, col));
    }

    public Flux<Dn> createBatch(Flux<Dn> records) {
        String col = CollectionNameUtil.dnCollection();
        return ensureIndexes(col).thenMany(
                records.flatMap(dn -> {
                    dn.setCreatedAt(Instant.now());
                    dn.setUpdatedAt(Instant.now());
                    return mongoTemplate.save(dn, col);
                })
        );
    }

    // ─── UPDATE ─────────────────────────────────────────────────────────────

    public Mono<Dn> update(String id, Dn updated) {
        return update(CollectionNameUtil.today(), id, updated);
    }

    public Mono<Dn> update(String date, String id, Dn updated) {
        String col = CollectionNameUtil.dnCollection(date);
        return mongoTemplate.findById(id, Dn.class, col)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(
                        "Dn not found: id=" + id + ", collection=" + col)))
                .flatMap(existing -> {
                    updated.setId(existing.getId());
                    updated.setCreatedAt(existing.getCreatedAt());
                    updated.setUpdatedAt(Instant.now());
                    return mongoTemplate.save(updated, col);
                });
    }

    public Mono<Dn> patchStatus(String id, String status) {
        return patchStatus(CollectionNameUtil.today(), id, status);
    }

    public Mono<Dn> patchStatus(String date, String id, String status) {
        String col = CollectionNameUtil.dnCollection(date);
        Query query = Query.query(Criteria.where("_id").is(id));
        Update update = new Update()
                .set("status", status)
                .set("updatedAt", Instant.now());
        if ("DELIVERED".equalsIgnoreCase(status)) {
            update.set("deliveredAt", Instant.now());
        }
        return mongoTemplate.findAndModify(query, update,
                        org.springframework.data.mongodb.core.FindAndModifyOptions.options().returnNew(true),
                        Dn.class, col)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(
                        "Dn not found: id=" + id + ", collection=" + col)));
    }

    // ─── DELETE ─────────────────────────────────────────────────────────────

    public Mono<Void> delete(String id) {
        return delete(CollectionNameUtil.today(), id);
    }

    public Mono<Void> delete(String date, String id) {
        String col = CollectionNameUtil.dnCollection(date);
        return mongoTemplate.findById(id, Dn.class, col)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(
                        "Dn not found: id=" + id + ", collection=" + col)))
                .flatMap(doc -> mongoTemplate.remove(doc, col))
                .then();
    }

    public Mono<Long> deleteByStatus(String date, String status) {
        String col = CollectionNameUtil.dnCollection(date);
        Query query = Query.query(Criteria.where("status").is(status));
        return mongoTemplate.remove(query, Dn.class, col)
                .map(result -> result.getDeletedCount());
    }

    // ─── INDEX MANAGEMENT ───────────────────────────────────────────────────

    private Mono<Void> ensureIndexes(String collectionName) {
        if (indexedCollections.contains(collectionName)) {
            return Mono.empty();
        }
        return mongoTemplate.indexOps(collectionName)
                .ensureIndex(new Index().on("dnId", Sort.Direction.ASC).unique())
                .then(mongoTemplate.indexOps(collectionName)
                        .ensureIndex(new Index().on("msgId", Sort.Direction.ASC)))
                .then(mongoTemplate.indexOps(collectionName)
                        .ensureIndex(new Index().on("msisdn", Sort.Direction.ASC)))
                .then(mongoTemplate.indexOps(collectionName)
                        .ensureIndex(new Index().on("status", Sort.Direction.ASC)))
                .then(mongoTemplate.indexOps(collectionName)
                        .ensureIndex(new Index().on("createdAt", Sort.Direction.DESC)))
                .doOnSuccess(v -> indexedCollections.add(collectionName))
                .then();
    }
}
