package com.sparkdb.api.controller;

import com.sparkdb.api.model.MsgIn;
import com.sparkdb.api.service.MsgInService;
import com.sparkdb.api.util.CollectionNameUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Map;

/**
 * REST endpoints for inbound messages (msgin{yyyy:MM:dd} collections).
 *
 * Today's collection is the default; supply ?date=yyyy:MM:dd to target another day.
 */
@RestController
@RequestMapping("/api/v1/msgin")
@RequiredArgsConstructor
public class MsgInController {

    private final MsgInService service;

    // ─── GET (today) ────────────────────────────────────────────────────────

    /**
     * List all messages for today with pagination.
     * GET /api/v1/msgin?page=0&size=20&sort=createdAt&dir=DESC
     */
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Flux<MsgIn> getAll(
            @RequestParam(defaultValue = "0")   int page,
            @RequestParam(defaultValue = "20")  int size,
            @RequestParam(defaultValue = "createdAt") String sort,
            @RequestParam(defaultValue = "DESC") Sort.Direction dir) {
        return service.findAll(page, size, sort, dir);
    }

    /**
     * Get a single message by MongoDB _id (today's collection).
     * GET /api/v1/msgin/{id}
     */
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<MsgIn> getById(@PathVariable String id) {
        return service.findById(id);
    }

    /**
     * Get a single message by business msgId (today's collection).
     * GET /api/v1/msgin/msg/{msgId}
     */
    @GetMapping(value = "/msg/{msgId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<MsgIn> getByMsgId(@PathVariable String msgId) {
        return service.findByMsgId(msgId);
    }

    // ─── GET (by date) ──────────────────────────────────────────────────────

    /**
     * List all messages for a specific date.
     * GET /api/v1/msgin/date/2026:06:07?page=0&size=20
     */
    @GetMapping(value = "/date/{date}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Flux<MsgIn> getAllByDate(
            @PathVariable String date,
            @RequestParam(defaultValue = "0")   int page,
            @RequestParam(defaultValue = "20")  int size,
            @RequestParam(defaultValue = "createdAt") String sort,
            @RequestParam(defaultValue = "DESC") Sort.Direction dir) {
        return service.findAll(date, page, size, sort, dir);
    }

    /**
     * Get a single message by _id for a specific date.
     * GET /api/v1/msgin/date/2026:06:07/{id}
     */
    @GetMapping(value = "/date/{date}/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<MsgIn> getByDateAndId(@PathVariable String date, @PathVariable String id) {
        return service.findById(date, id);
    }

    /**
     * Get a single message by msgId for a specific date.
     * GET /api/v1/msgin/date/2026:06:07/msg/{msgId}
     */
    @GetMapping(value = "/date/{date}/msg/{msgId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<MsgIn> getByDateAndMsgId(@PathVariable String date, @PathVariable String msgId) {
        return service.findByMsgId(date, msgId);
    }

    /**
     * Filter messages by status for a specific date.
     * GET /api/v1/msgin/date/2026:06:07/status/RECEIVED
     */
    @GetMapping(value = "/date/{date}/status/{status}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Flux<MsgIn> getByDateAndStatus(@PathVariable String date, @PathVariable String status) {
        return service.findByStatus(date, status);
    }

    /**
     * Count messages in a collection.
     * GET /api/v1/msgin/date/2026:06:07/count
     */
    @GetMapping(value = "/date/{date}/count", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<Map<String, Object>> countByDate(@PathVariable String date) {
        return service.count(date).map(n -> Map.of(
                "collection", CollectionNameUtil.msgInCollection(date),
                "count", n));
    }

    // ─── POST ────────────────────────────────────────────────────────────────

    /**
     * Create a new message in today's collection.
     * POST /api/v1/msgin
     */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE,
                 produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<MsgIn> create(@Valid @RequestBody MsgIn msgIn) {
        return service.create(msgIn);
    }

    /**
     * Bulk create — streaming JSON array.
     * POST /api/v1/msgin/batch
     */
    @PostMapping(value = "/batch",
                 consumes = MediaType.APPLICATION_JSON_VALUE,
                 produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public Flux<MsgIn> createBatch(@RequestBody Flux<MsgIn> messages) {
        return service.createBatch(messages);
    }

    // ─── PUT ─────────────────────────────────────────────────────────────────

    /**
     * Full replace of a message in today's collection.
     * PUT /api/v1/msgin/{id}
     */
    @PutMapping(value = "/{id}",
                consumes = MediaType.APPLICATION_JSON_VALUE,
                produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<MsgIn> update(@PathVariable String id, @Valid @RequestBody MsgIn msgIn) {
        return service.update(id, msgIn);
    }

    /**
     * Full replace for a specific date's collection.
     * PUT /api/v1/msgin/date/2026:06:07/{id}
     */
    @PutMapping(value = "/date/{date}/{id}",
                consumes = MediaType.APPLICATION_JSON_VALUE,
                produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<MsgIn> updateByDate(@PathVariable String date,
                                    @PathVariable String id,
                                    @Valid @RequestBody MsgIn msgIn) {
        return service.update(date, id, msgIn);
    }

    /**
     * Patch only the status field (today).
     * PATCH /api/v1/msgin/{id}/status
     * Body: { "status": "PROCESSED" }
     */
    @PatchMapping(value = "/{id}/status",
                  consumes = MediaType.APPLICATION_JSON_VALUE,
                  produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<MsgIn> patchStatus(@PathVariable String id,
                                   @RequestBody Map<String, String> body) {
        return service.patchStatus(id, body.get("status"));
    }

    /**
     * Patch status for a specific date.
     * PATCH /api/v1/msgin/date/2026:06:07/{id}/status
     */
    @PatchMapping(value = "/date/{date}/{id}/status",
                  consumes = MediaType.APPLICATION_JSON_VALUE,
                  produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<MsgIn> patchStatusByDate(@PathVariable String date,
                                         @PathVariable String id,
                                         @RequestBody Map<String, String> body) {
        return service.patchStatus(date, id, body.get("status"));
    }

    // ─── DELETE ──────────────────────────────────────────────────────────────

    /**
     * Delete by _id from today's collection.
     * DELETE /api/v1/msgin/{id}
     */
    @DeleteMapping(value = "/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> delete(@PathVariable String id) {
        return service.delete(id);
    }

    /**
     * Delete by _id from a specific date's collection.
     * DELETE /api/v1/msgin/date/2026:06:07/{id}
     */
    @DeleteMapping(value = "/date/{date}/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> deleteByDate(@PathVariable String date, @PathVariable String id) {
        return service.delete(date, id);
    }

    /**
     * Bulk delete by status for a specific date.
     * DELETE /api/v1/msgin/date/2026:06:07/status/FAILED
     */
    @DeleteMapping(value = "/date/{date}/status/{status}",
                   produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<Map<String, Object>> deleteByDateAndStatus(@PathVariable String date,
                                                           @PathVariable String status) {
        return service.deleteByStatus(date, status)
                .map(n -> Map.of("deleted", n, "status", status, "date", date));
    }
}
