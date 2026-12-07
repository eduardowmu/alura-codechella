package br.com.alura.codechella;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;

import java.time.Duration;

@RestController
@RequestMapping("/eventos")
public class EventoController {
    private final EventoService eventoService;
    private final Sinks.Many<EventoDto> eventoSink;

    @Autowired
    public EventoController(EventoService eventoService) {
        this.eventoService = eventoService;
        /*Sincronização de vários eventos para todos os clientes conectados*/
        this.eventoSink = Sinks.many().multicast().onBackpressureBuffer();
    }

    @GetMapping(produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<EventoDto> getAll() {
        return this.eventoService.getAll();
    }

    @GetMapping(value = "/categoria/{tipoEvento}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<EventoDto> getByType(@PathVariable String tipoEvento) {
        return Flux.merge(this.eventoService.getByType(tipoEvento), this.eventoSink.asFlux())
                .delayElements(Duration.ofSeconds(4));
    }

    @GetMapping("/{id}/translate/{lang}")
    public Mono<String> getTranslation(@PathVariable Long id,
                                       @PathVariable String lang) {
        return this.eventoService.getTranslation(id, lang);
    }

    @GetMapping("/{id}")
    public Mono<EventoDto> getById(@PathVariable Long id) {
        return this.eventoService.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<EventoDto> create(@RequestBody EventoDto eventoDto) {
        return this.eventoService.save(eventoDto)
                //ao cadastrar, já seja enviado a todos os clientes
                .doOnSuccess(e -> eventoSink.tryEmitNext(e));
    }

    @PutMapping("/{id}")
    public Mono<EventoDto> update(@PathVariable Long id,
            @RequestBody EventoDto eventoDto) {
        return this.eventoService.update(eventoDto, id);
    }

    @DeleteMapping("/{id}")
    public Mono<Void> delete(@PathVariable Long id) {
        return this.eventoService.delete(id);
    }
}