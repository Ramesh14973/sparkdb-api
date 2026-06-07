package com.sparkdb.api;

import com.sparkdb.api.model.MsgIn;
import com.sparkdb.api.service.MsgInService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.util.UUID;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class MsgInControllerTest {

    @Autowired
    WebTestClient client;

    @Autowired
    MsgInService service;

    @Test
    void createAndGetMsgIn() {
        MsgIn msg = MsgIn.builder()
                .msgId(UUID.randomUUID().toString())
                .source("test-source")
                .destination("test-dest")
                .content("hello world")
                .build();

        // POST
        MsgIn created = client.post().uri("/api/v1/msgin")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Mono.just(msg), MsgIn.class)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(MsgIn.class)
                .returnResult().getResponseBody();

        assert created != null;
        assert created.getId() != null;

        // GET by id
        client.get().uri("/api/v1/msgin/" + created.getId())
                .exchange()
                .expectStatus().isOk()
                .expectBody(MsgIn.class)
                .value(m -> Assertions.assertEquals(msg.getMsgId(), m.getMsgId()));

        // DELETE
        client.delete().uri("/api/v1/msgin/" + created.getId())
                .exchange()
                .expectStatus().isNoContent();

        // Confirm 404
        client.get().uri("/api/v1/msgin/" + created.getId())
                .exchange()
                .expectStatus().isNotFound();
    }
}
