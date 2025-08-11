package com.alura.literalura.model;

public enum Idioma {
    ESPANOL("es", "Español"),
    INGLES("en", "Inglés"),
    FRANCES("fr", "Francés"),
    PORTUGUES("pt", "Portugués"),
    DESCONOCIDO("desconocido", "Desconocido");

    private String codigo;
    private String displayName;

    Idioma(String codigo, String displayName) {
        this.codigo = codigo;
        this.displayName = displayName;
    }

    public static Idioma fromString(String texto) {
        for (Idioma idioma : Idioma.values()) {
            if (idioma.codigo.equalsIgnoreCase(texto)) {
                return idioma;
            }
        }
        return DESCONOCIDO;
    }

    public static Idioma fromEspanol(String texto) {
        switch (texto.toLowerCase()) {
            case "es":
            case "español":
                return ESPANOL;
            case "en":
            case "ingles":
            case "inglés":
                return INGLES;
            case "fr":
            case "frances":
            case "francés":
                return FRANCES;
            case "pt":
            case "portugues":
            case "português":
                return PORTUGUES;
            default:
                return DESCONOCIDO;
        }
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDisplayName() {
        return displayName;
    }
}