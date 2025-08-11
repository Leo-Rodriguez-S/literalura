package com.alura.literalura.model;

import jakarta.persistence.*;

@Entity
@Table(name = "libros")
public class Libro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String titulo;

    @ManyToOne
    private Autor autor;

    @Enumerated(EnumType.STRING)
    private Idioma idioma;

    private Double numeroDescargas;

    public Libro() {}

    public Libro(DatosLibro datosLibro) {
        this.titulo = datosLibro.titulo();
        this.numeroDescargas = datosLibro.numeroDescargas();

        // Convertir string de idioma a enum
        try {
            String idiomaStr = datosLibro.idiomas().get(0).toUpperCase();
            this.idioma = Idioma.fromString(idiomaStr);
        } catch (Exception e) {
            this.idioma = Idioma.DESCONOCIDO;
        }
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public Autor getAutor() {
        return autor;
    }

    public void setAutor(Autor autor) {
        this.autor = autor;
    }

    public Idioma getIdioma() {
        return idioma;
    }

    public void setIdioma(Idioma idioma) {
        this.idioma = idioma;
    }

    public Double getNumeroDescargas() {
        return numeroDescargas;
    }

    public void setNumeroDescargas(Double numeroDescargas) {
        this.numeroDescargas = numeroDescargas;
    }

    @Override
    public String toString() {
        String nombreAutor = autor != null ? autor.getNombre() : "Autor desconocido";
        return "------------- LIBRO -------------" +
                "\nTítulo: " + titulo +
                "\nAutor: " + nombreAutor +
                "\nIdioma: " + idioma.getDisplayName() +
                "\nNúmero de descargas: " + numeroDescargas +
                "\n--------------------------------";
    }
}