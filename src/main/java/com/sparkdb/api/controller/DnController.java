package com.sparkdb.api.controller;

import com.sparkdb.api.model.Dn;
import com.sparkdb.api.service.DnService;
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
 * REST endpoints for delivery notifications (dn{yyyy:MM:dd} collections).
 *
 * Today's collection is the default; supply ?date=yyyy:MM:dd to target another day.
 */
@RestController
@RequestMapping("/api/v1/dn")
@RequiredArgsConstructor
public class DnController {

    private final DnService service;

    // ─── GET (today) ────────────────────────────────────────────────────────

    /**
     * List all DN records for today with pagination.
     * GET /api/v1/dn?page=0&size=20
     */
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Flux<Dn> getAll(
            @RequestParam(defaultValue = "0")   int page,
            @RequestParam(defaultValue = "20")  int size,
            @RequestParam(defaultValue = "createdAt") String sort,
            @RequestParam(defaultValue = "DESC") Sort.Direction dir) {
        return service.findAll(page, size, sort, dir);
    }

    /**
     * Get a DN record by MongoDB _id (today's collection).
     * GET /api/v1/dn/{id}
     */
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<Dn> getById(@PathVariable String id) {
        return service.findById(id);
    }

    /**
     * Get a DN record by business dnId (today's collection).
     * GET /api/v1/dn/record/{dnId}
     */
    @GetMapping(value = "/record/{dnId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<Dn> getByDnId(@PathVariable String dnId) {
        return service.findByDnId(dnId);
    }

    // ─── GET (by date) ──────────────────────────────────────────────────────

    /**
     * List all DN records for a specific date.
     * GET /api/v1/dn/date/2026:06:07?page=0&size=20
     */
    @GetMapping(value = "/date/{date}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Flux<Dn> getAllByDate(
            @PathVariable String date,
            @RequestParam(defaultValue = "0")   int page,
            @RequestParam(defaultValue = "20")  int size,
            @RequestParam(defaultValue = "createdAt") String sort,
            @RequestParam(defaultValue = "DESC") Sort.Direction dir) {
        return service.findAll(date, page, size, sort, dir);
    }

    /**
     * Get by _id for a specific date.
     * GET /api/v1/dn/date/2026:06:07/{id}
     */
    @GetMapping(value = "/date/{date}/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<Dn> getByDateAndId(@PathVariable String date, @PathVariable String id) {
        return service.findById(date, id);
    }

    /**
     * Get by dnId for a specific date.
     * GET /api/v1/dn/date/2026:06:07/record/{dnId}
     */
    @GetMapping(value = "/date/{date}/record/{dnId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<Dn> getByDateAndDnId(@PathVariable String date, @PathVariable String dnId) {
        return service.findByDnId(date, dnId);
    }

    /**
     * Get all DN records for a specific msgId on a given date.
     * GET /api/v1/dn/date/2026:06:07/msg/{msgId}
     */
    @GetMapping(value = "/date/{date}/msg/{msgId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Flux<Dn> getByDateAndMsgId(@PathVariable String date, @PathVariable String msgId) {
        return service.findByMsgId(date, msgId);
    }

    /**
     * Filter by status for a specific date.
     * GET /api/v1/dn/date/2026:06:07/status/DELIVERED
     */
    @GetMapping(value = "/date/{date}/status/{status}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Flux<Dn> getByDateAndStatus(@PathVariable String date, @PathVariable String status) {
        return service.findByStatus(date, status);
    }

    /**
     * Filter by msisdn for a specific date.
     * GET /api/v1/dn/date/2026:06:07/msisdn/{msisdn}
     */
    @GetMapping(value = "/date/{date}/msisdn/{msisdn}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Flux<Dn> getByDateAndMsisdn(@PathVariable String date, @PathVariable String msisdn) {
        return service.findByMsisdn(date, msisdn);
    }

    /**
     * Count DN records in a collection.
     * GET /api/v1/dn/date/2026:06:07/count
     */
    @GetMapping(value = "/date/{date}/count", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<Map<String, Object>> countByDate(@PathVariable String date) {
        return service.count(date).map(n -> Map.of(
                "collection", CollectionNameUtil.dnCollection(date),
                "count", n));
    }

    // ─── POST ────────────────────────────────────────────────────────────────

    /**
     * Create a new DN record in today's collection.
     * POST /api/v1/dn
     */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE,
                 produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Dn> create(@Valid @RequestBody Dn dn) {
        return service.create(dn);
    }

    /**
     * Bulk create — streaming JSON array.
     * POST /api/v1/dn/batch
     */
    @PostMapping(value = "/batch",
                 consumes = MediaType.APPLICATION_JSON_VALUE,
                 produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public Flux<Dn> createBatch(@RequestBody Flux<Dn> records) {
        return service.createBatch(records);
    }

    // ─── PUT ─────────────────────────────────────────────────────────────────

    /**
     * Full replace of a DN record in today's collection.
     * PUT /api/v1/dn/{id}
     */
    @PutMapping(value = "/{id}",
                consumes = MediaType.APPLICATION_JSON_VALUE,
                produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<Dn> update(@PathVariable String id, @Valid @RequestBody Dn dn) {
        return service.update(id, dn);
    }

    /**
     * Full replace for a specific date's collection.
     * PUT /api/v1/dn/date/2026:06:07/{id}
     */
    @PutMapping(value = "/date/{date}/{id}",
                consumes = MediaType.APPLICATION_JSON_VALUE,
                produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<Dn> updateByDate(@PathVariable String date,
                                 @PathVariable String id,
                                 @Valid @RequestBody Dn dn) {
        return service.update(date, id, dn);
    }

    /**
     * Patch only the status field (today).
     * PATCH /api/v1/dn/{id}/status
     * Body: { "status": "DELIVERED" }
     */
    @PatchMapping(value = "/{id}/status",
                  consumes = MediaType.APPLICATION_JSON_VALUE,
                  produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<Dn> patchStatus(@PathVariable String id,
                                @RequestBody Map<String, String> body) {
        return service.patchStatus(id, body.get("status"));
    }

    /**
     * Patch status for a specific date.
     * PATCH /api/v1/dn/date/2026:06:07/{id}/status
     */
    @PatchMapping(value = "/date/{date}/{id}/status",
                  consumes = MediaType.APPLICATION_JSON_VALUE,
                  produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<Dn> patchStatusByDate(@PathVariable String date,
                                      @PathVariable String id,
                                      @RequestBody Map<String, String> body) {
        return service.patchStatus(date, id, body.get("status"));
    }

    // ─── DELETE ──────────────────────────────────────────────────────────────

    /**
     * Delete by _id from today's collection.
     * DELETE /api/v1/dn/{id}
     */
    @DeleteMapping(value = "/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> delete(@PathVariable String id) {
        return service.delete(id);
    }

    /**
     * Delete by _id from a specific date's collection.
     * DELETE /api/v1/dn/date/2026:06:07/{id}
     */
    @DeleteMapping(value = "/date/{date}/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> deleteByDate(@PathVariable String date, @PathVariable String id) {
        return service.delete(date, id);
    }

    /**
     * Bulk delete by status for a specific date.
     * DELETE /api/v1/dn/date/2026:06:07/status/FAILED
     */
    @DeleteMapping(value = "/date/{date}/status/{status}",
                   produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<Map<String, Object>> deleteByDateAndStatus(@PathVariable String date,
                                                           @PathVariable String status) {
        return service.deleteByStatus(date, status)
                .map(n -> Map.of("deleted", n, "status", status, "date", date));
    }
}
