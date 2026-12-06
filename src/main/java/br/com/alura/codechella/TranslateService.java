package br.com.alura.codechella;

import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
//https://www.deepl.com/pt-BR/home
public class TranslateService {
    public static Mono<String> getTranslation(String text, String lang) {
        WebClient webClient = WebClient.builder()
                .baseUrl("https://api-free.deepl.com/v2/translate")
                .build();

        MultiValueMap<String, String> request = new LinkedMultiValueMap<>();
        request.add("text", text);
        request.add("target_lang", lang);

        return webClient.post()
                .header("Authorization",
                        "DeepL-Auth-Key ".concat(System.getenv("DEEPL_APIKEY")))
                .body(BodyInserters.fromFormData(request))
                .retrieve()
                .bodyToMono(Translation.class)
                .map(Translation::getText);
    }
}