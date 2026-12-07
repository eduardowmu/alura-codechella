package br.com.alura.codechella;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class CodechellaApplicationTests {
	@Autowired
	private WebTestClient webTestClient;

	@Test
	void createNewEvent() {
		EventoDto eventoDto = new EventoDto(
				null, TipoEvento.SHOW, "Kiss",
				LocalDate.parse("2026-01-01"),
				"Show da inusitada banda Kiss!"
		);

		this.webTestClient.post()
				.uri("/eventos")
				.bodyValue(eventoDto)
				.exchange()
				.expectStatus().isCreated()
				.expectBody(EventoDto.class)
				.value(response -> {
					assertNotNull(response.id());
					assertEquals(eventoDto.tipoEvento(), response.tipoEvento());
					assertEquals(eventoDto.nome(), response.nome());
					assertEquals(eventoDto.data(), response.data());
					assertEquals(eventoDto.descricao(), response.descricao());
				});
	}
}