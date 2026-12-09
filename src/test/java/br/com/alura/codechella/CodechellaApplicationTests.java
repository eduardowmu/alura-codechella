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

	@Test
	void findEvent() {
		EventoDto eventoDto = new EventoDto(
				13L, TipoEvento.SHOW, "The Weeknd",
				LocalDate.parse("2025-11-02"),
				"Um show eletrizante ao ar livre com muitos efeitos especiais."
		);

		this.webTestClient.get()
				.uri("/eventos")
				.exchange()
				.expectStatus().is2xxSuccessful()
				.expectBodyList(EventoDto.class)
				.value(response -> {
					EventoDto eventResponse = response.get(12);
					assertEquals(eventoDto.id(), eventResponse.id());
					assertEquals(eventoDto.tipoEvento(), eventResponse.tipoEvento());
					assertEquals(eventoDto.nome(), eventResponse.nome());
					assertEquals(eventoDto.data(), eventResponse.data());
					assertEquals(eventoDto.descricao(), eventResponse.descricao());
				});
	}
}