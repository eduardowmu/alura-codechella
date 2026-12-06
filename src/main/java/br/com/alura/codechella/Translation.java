package br.com.alura.codechella;

import java.util.List;

public record Translation(List<Text> translations) {
    public String getText() {
        return translations.get(0).text();
    }
}
