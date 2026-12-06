package br.com.alura.codechella;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class EventoService {
    private final EventoRepository eventoRepository;

    @Autowired
    public EventoService(EventoRepository eventoRepository) {
        this.eventoRepository = eventoRepository;
    }

    public Flux<EventoDto> getAll() {
        return this.eventoRepository.findAll()
                //converte todos os tipos Evento para EventoDto
                .map(EventoDto::toDto);
    }

    public Mono<EventoDto> getById(Long id) {
        return this.eventoRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND)))
                //converte todos os tipos Evento para EventoDto
                .map(EventoDto::toDto);
    }

    public Mono<EventoDto> save(EventoDto eventoDto) {
        return this.eventoRepository.save(eventoDto.toEntity())
                //converte todos os tipos Evento para EventoDto
                .map(EventoDto::toDto);
    }

    public Mono<Void> delete(Long id) {
        return this.eventoRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND)))
                .flatMap(this.eventoRepository::delete);
    }

    @Transactional
    public Mono<EventoDto> update(EventoDto eventoDto, Long id) {
        this.eventoRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND)));
        Evento evento = eventoDto.toEntity();
        evento.setId(id);
        return this.eventoRepository.save(evento).map(EventoDto::toDto);
    }

    public Flux<EventoDto> getByType(String tipoEvento) {
        return this.eventoRepository.findByTipoEvento(TipoEvento.valueOf(tipoEvento.toUpperCase()))
                .switchIfEmpty(Flux.error(new ResponseStatusException(HttpStatus.NOT_FOUND)))
                .map(EventoDto::toDto);
    }

    public Mono<String> getTranslation(Long id, String lang) {
        return this.eventoRepository.findById(id)
                .flatMap(e -> TranslateService.getTranslation(e.getDescricao(), lang));
    }
}
