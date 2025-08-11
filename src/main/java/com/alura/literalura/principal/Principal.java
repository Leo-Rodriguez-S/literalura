package com.alura.literalura.principal;

import com.alura.literalura.model.*;
import com.alura.literalura.repository.AutorRepository;
import com.alura.literalura.repository.LibroRepository;
import com.alura.literalura.service.ConsumoAPI;
import com.alura.literalura.service.ConvierteDatos;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Principal {
    private Scanner teclado = new Scanner(System.in);
    private ConsumoAPI consumoApi = new ConsumoAPI();
    private final String URL_BASE = "https://gutendex.com/books/"; // URL correcta
    private ConvierteDatos conversor = new ConvierteDatos();
    private LibroRepository repositorioLibro;
    private AutorRepository repositorioAutor;

    public Principal(LibroRepository repositorioLibro, AutorRepository repositorioAutor) {
        this.repositorioLibro = repositorioLibro;
        this.repositorioAutor = repositorioAutor;
    }

    public void mostrarMenu() {
        var opcion = -1;
        while (opcion != 0) {
            var menu = """
                    ===============================================
                    🔥              LITERALURA                  🔥
                    ===============================================
                    
                    1 - 🔍 Buscar libro por título
                    2 - 📚 Listar libros registrados
                    3 - 👥 Listar autores registrados
                    4 - 📅 Listar autores vivos en un determinado año
                    5 - 🌐 Listar libros por idioma
                    
                    0 - 🚪 Salir
                    ===============================================
                    Elija una opción válida:
                    """;

            System.out.println(menu);

            try {
                opcion = teclado.nextInt();
                teclado.nextLine(); // Consumir el salto de línea

                switch (opcion) {
                    case 1:
                        buscarLibroPorTitulo();
                        break;
                    case 2:
                        listarLibrosRegistrados();
                        break;
                    case 3:
                        listarAutoresRegistrados();
                        break;
                    case 4:
                        listarAutoresVivosEnAno();
                        break;
                    case 5:
                        listarLibrosPorIdioma();
                        break;
                    case 0:
                        System.out.println("🚪 Cerrando la aplicación...");
                        System.out.println("¡Gracias por usar LiterAlura! 📚✨");
                        break;
                    default:
                        System.out.println("❌ Opción inválida. Por favor, elija una opción del 0 al 5.");
                }
            } catch (Exception e) {
                System.out.println("❌ Error: Por favor ingrese un número válido.");
                teclado.nextLine(); // Limpiar el buffer
            }
        }
    }

    private void buscarLibroPorTitulo() {
        try {
            System.out.println("🔍 Ingrese el nombre del libro que desea buscar:");
            var tituloLibro = teclado.nextLine().trim();

            if (tituloLibro.isEmpty()) {
                System.out.println("❌ El título no puede estar vacío.");
                return;
            }

            // Verificar si el libro ya existe en la base de datos
            Optional<Libro> libroExistente = repositorioLibro.findByTituloContainsIgnoreCase(tituloLibro);
            if (libroExistente.isPresent()) {
                System.out.println("⚠️  El libro ya está registrado en la base de datos:");
                System.out.println(libroExistente.get());
                return;
            }

            System.out.println("🔄 Buscando en la API...");

            // Construcción de URL con codificación mejorada
            String busqueda = tituloLibro.replace(" ", "+");
            String urlCompleta = URL_BASE + "?search=" + busqueda;
            System.out.println("🌐 Consultando: " + urlCompleta);

            var json = consumoApi.obtenerDatos(urlCompleta);
            var datosBusqueda = conversor.obtenerDatos(json, DatosRespuesta.class);

            if (datosBusqueda.resultados() == null || datosBusqueda.resultados().isEmpty()) {
                System.out.println("❌ Libro no encontrado en la API Gutendex");
                System.out.println("💡 Libros que funcionan:");
                System.out.println("   • Pride (Pride and Prejudice)");
                System.out.println("   • Romeo (Romeo and Juliet)");
                System.out.println("   • Alice (Alice in Wonderland)");
                System.out.println("   • Emma, Hamlet, Frankenstein, Dracula");
                return;
            }

            System.out.println("✅ Se encontraron " + datosBusqueda.resultados().size() + " libro(s)");
            DatosLibro primerLibro = datosBusqueda.resultados().get(0);

            if (primerLibro.autores() == null || primerLibro.autores().isEmpty()) {
                System.out.println("❌ El libro no tiene información de autor disponible");
                return;
            }

            // Crear o buscar autor
            DatosAutor primerAutor = primerLibro.autores().get(0);
            System.out.println("👤 Procesando autor: " + primerAutor.nombre());

            Autor autor = repositorioAutor.findByNombreContainsIgnoreCase(primerAutor.nombre())
                    .orElseGet(() -> {
                        System.out.println("➕ Creando nuevo autor: " + primerAutor.nombre());
                        Autor nuevoAutor = new Autor(primerAutor);
                        return repositorioAutor.save(nuevoAutor);
                    });

            // Crear libro
            System.out.println("📚 Creando libro: " + primerLibro.titulo());
            Libro libro = new Libro(primerLibro);
            libro.setAutor(autor);

            repositorioLibro.save(libro);

            System.out.println("✅ ¡Libro registrado exitosamente!");
            System.out.println("===============================================");
            System.out.println(libro);
            System.out.println("===============================================");

        } catch (Exception e) {
            System.out.println("❌ Error al buscar el libro: " + e.getMessage());
            System.out.println("💡 Consejos:");
            System.out.println("   • Verifica tu conexión a internet");
            System.out.println("   • Usa títulos en inglés");
            System.out.println("   • Prueba con palabras clave más simples");
            e.printStackTrace(); // Para debugging
        }
    }

    private void listarLibrosRegistrados() {
        try {
            List<Libro> libros = repositorioLibro.findAll();

            if (libros.isEmpty()) {
                System.out.println("📚 No hay libros registrados en la base de datos.");
                System.out.println("💡 Usa la opción 1 para buscar y registrar libros.");
                return;
            }

            System.out.println("\n📚 ===== LIBROS REGISTRADOS (" + libros.size() + ") =====");
            for (int i = 0; i < libros.size(); i++) {
                System.out.println("📖 Libro " + (i + 1) + ":");
                System.out.println(libros.get(i));
                System.out.println("───────────────────────────────────────────────");
            }
        } catch (Exception e) {
            System.out.println("❌ Error al listar libros: " + e.getMessage());
        }
    }

    private void listarAutoresRegistrados() {
        try {
            List<Autor> autores = repositorioAutor.findAll();

            if (autores.isEmpty()) {
                System.out.println("👥 No hay autores registrados en la base de datos.");
                System.out.println("💡 Registra libros primero para que aparezcan sus autores.");
                return;
            }

            System.out.println("\n👥 ===== AUTORES REGISTRADOS (" + autores.size() + ") =====");
            for (int i = 0; i < autores.size(); i++) {
                System.out.println("✍️  Autor " + (i + 1) + ":");
                System.out.println(autores.get(i));
                System.out.println("───────────────────────────────────────────────");
            }
        } catch (Exception e) {
            System.out.println("❌ Error al listar autores: " + e.getMessage());
        }
    }

    private void listarAutoresVivosEnAno() {
        System.out.println("📅 Ingrese el año para buscar autores que estaban vivos:");
        System.out.print("Año: ");

        try {
            var ano = teclado.nextInt();
            teclado.nextLine(); // Consumir salto de línea

            if (ano < 0 || ano > 2024) {
                System.out.println("❌ Por favor ingrese un año válido (0-2024).");
                return;
            }

            List<Autor> autoresVivos = repositorioAutor.buscarAutoresVivosEnAno(ano);

            if (autoresVivos.isEmpty()) {
                System.out.println("👥 No se encontraron autores vivos en el año " + ano);
                System.out.println("💡 Prueba con años como: 1800, 1850, 1900, 1950");
                return;
            }

            System.out.println("\n📅 ===== AUTORES VIVOS EN " + ano + " (" + autoresVivos.size() + ") =====");
            autoresVivos.forEach(autor -> {
                System.out.println("✍️  " + autor.getNombre());
                System.out.println("   📅 " + autor.getFechaNacimiento() + " - " +
                        (autor.getFechaMuerte() != null ? autor.getFechaMuerte() : "Presente"));
                System.out.println("───────────────────────────────────────────────");
            });

        } catch (Exception e) {
            System.out.println("❌ Error: Por favor ingrese un año válido (números solamente).");
            teclado.nextLine(); // Limpiar buffer
        }
    }

    private void listarLibrosPorIdioma() {
        var menuIdioma = """
                🌐 Seleccione el idioma para buscar libros:
                ═══════════════════════════════════════
                es - 🇪🇸 Español
                en - 🇺🇸 Inglés  
                fr - 🇫🇷 Francés
                pt - 🇵🇹 Portugués
                ═══════════════════════════════════════
                Ingrese el código del idioma:
                """;
        System.out.println(menuIdioma);

        var idiomaInput = teclado.nextLine().trim().toLowerCase();

        try {
            Idioma idioma = Idioma.fromString(idiomaInput);

            if (idioma == Idioma.DESCONOCIDO) {
                System.out.println("❌ Código de idioma no válido.");
                System.out.println("💡 Códigos válidos: es, en, fr, pt");
                return;
            }

            List<Libro> librosPorIdioma = repositorioLibro.findByIdioma(idioma);

            if (librosPorIdioma.isEmpty()) {
                System.out.println("📚 No se encontraron libros en " + idioma.getDisplayName());
                System.out.println("💡 Registra más libros para tener variedad de idiomas.");
                return;
            }

            System.out.println("\n🌐 ===== LIBROS EN " + idioma.getDisplayName().toUpperCase() +
                    " (" + librosPorIdioma.size() + ") =====");

            for (int i = 0; i < librosPorIdioma.size(); i++) {
                System.out.println("📖 Libro " + (i + 1) + " en " + idioma.getDisplayName() + ":");
                System.out.println(librosPorIdioma.get(i));
                System.out.println("───────────────────────────────────────────────");
            }

        } catch (Exception e) {
            System.out.println("❌ Error al procesar el idioma: " + e.getMessage());
            System.out.println("💡 Intente nuevamente con: es, en, fr o pt");
        }
    }
}