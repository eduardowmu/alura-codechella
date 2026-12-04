package br.com.alura.codechella;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/eventos")
public class EventoController {
    private final EventoService eventoService;

    @Autowired
    public EventoController(EventoService eventoService) {
        this.eventoService = eventoService;
    }

    @GetMapping(produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<EventoDto> getAll() {
        return this.eventoService.getAll();
    }

    @GetMapping("/{id}")
    public Mono<EventoDto> getById(@PathVariable Long id) {
        return this.eventoService.getById(id);
    }

    @PostMapping
    public Mono<EventoDto> create(@RequestBody EventoDto eventoDto) {
        return this.eventoService.save(eventoDto);
    }

    @DeleteMapping("/{id}")
    public Mono<Void> delete(@PathVariable Long id) {
        return this.eventoService.delete(id);
    }
}