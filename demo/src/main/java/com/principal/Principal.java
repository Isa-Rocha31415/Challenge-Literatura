package com.principal;

import com.booksApp.service.ConsumoAPI;
import com.booksApp.service.ConvierteDatos;
import com.repository.IAutorRepository;
import com.repository.ILibrosRepository;

import com.model.Datos;
import com.model.DatosAutor;
import com.model.DatosLibros;
import com.model.Libro;

import java.util.ArrayList;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.stream.Collectors;
import org.springframework.transaction.annotation.Transactional;

public class Principal {
    private static final String URL_BASE = "https://gutendex.com/books/";
    private ConsumoAPI consumoAPI = new ConsumoAPI();
    private ConvierteDatos conversor = new ConvierteDatos();
    private Scanner teclado = new Scanner(System.in);
    private ILibrosRepository librosRepository;
    private IAutorRepository autorRepository;

    // Guarda datos deserializados para manejar en memoria si quieres
    private Datos datos;
    private List<Libro> libros = new ArrayList<>();

    public Principal(ILibrosRepository librosRepository, IAutorRepository autorRepository) {
        this.librosRepository = librosRepository;
        this.autorRepository = autorRepository;
    try {
        String json = consumoAPI.obtenerDatos(URL_BASE);
        datos = conversor.obtenerDatos(json, Datos.class);
        guardaLibrosEnBD(datos);
    } catch (Exception e) {
        System.err.println("Error al inicializar datos: " + e.getMessage());
    }
}

    private void guardaLibrosEnBD(Datos datos) {
        for (DatosLibros dto : datos.resultados()) {
            // Crear entidad Libro a partir de DTO DatosLibros
            Libro libro = new Libro(dto);

            // Guardar libro en repositorio (BD)
            librosRepository.save(libro);
        }
    }
    @Transactional
    public void muestraElMenu() {
        int opcion = -1;
        while (opcion != 0) {
            String menu = """
                1 - Buscar libro por titulo
                2 - Mostrar libros registrados
                3 - Mostrar autores registrados
                4 - Mostrar autores de un determinado año vivos
                5 - Mostrar libros por idioma
                6 - Mostrar estadisticas de un libro
                0 - Salir
                """;
            System.out.println(menu);

            opcion = teclado.nextInt();
            teclado.nextLine();

            switch (opcion) {
                case 1:
                    buscaTitulo();
                    break;
                case 2:
                    librosRegistrados();
                    break;
                case 3:
                    mostrarAutoresRegistrados();
                    break;
                case 4:
                    // Implementar si quieres
                    break;
                case 5:
                    librosPorIdioma();
                    break;
                case 6:
                    estadisticas();
                    break;
                case 0:
                    System.out.println("Cerrando la aplicación...");
                    break;
                default:
                    System.out.println("Opción inválida");
            }
        }
    }
    @Transactional(readOnly = true)
    private void buscaTitulo() {
        System.out.println("Ingrese el nombre del libro que desea buscar: ");
        String tituloLibro = teclado.nextLine();
        String json = consumoAPI.obtenerDatos(URL_BASE+"?search=" + tituloLibro.replace(" ","+"));
        var datosBusqueda = conversor.obtenerDatos(json, Datos.class);
        Optional<DatosLibros> libroBuscado = datosBusqueda.resultados().stream()
                .filter(l -> l.titulo().toUpperCase().contains(tituloLibro.toUpperCase()))
                .findFirst();
        if(libroBuscado.isPresent()){
            System.out.println("Libro Encontrado ");
            System.out.println(libroBuscado.get());
        }else {
            System.out.println("Libro no encontrado");
        }
    }
    
    @Transactional(readOnly = true)
    private void mostrarAutoresRegistrados() {
        List<Libro> todosLosLibros = librosRepository.findAll();
        List<String> autoresUnicos = todosLosLibros.stream()
            .flatMap(libro -> libro.getAutor().stream())
            .distinct()
            .sorted()
            .collect(Collectors.toList());

        System.out.println("Autores registrados:");
        autoresUnicos.forEach(System.out::println);
    }

    @Transactional(readOnly = true)
    private void librosPorIdioma() {
        System.out.println("Ingrese el idioma para buscar libros:");
        String idioma = teclado.nextLine();

        List<Libro> librosPorIdioma = librosRepository.findByIdiomasContaining(idioma);

        if (librosPorIdioma.isEmpty()) {
            System.out.println("No se encontraron libros para el idioma: " + idioma);
        } else {
            System.out.println("Libros en el idioma " + idioma + ":");
            librosPorIdioma.forEach(System.out::println);
        }
    }

    @Transactional(readOnly = true)
        private void autoresVivosEnAno() {
        System.out.println("Ingrese el año para buscar autores vivos en ese año:");
        int year = teclado.nextInt();
        teclado.nextLine();

        List<DatosAutor> autoresVivos = autorRepository.findForYear(year);

        if (autoresVivos.isEmpty()) {
            System.out.println("No se encontraron autores vivos en el año " + year);
        } else {
            System.out.println("Autores vivos en el año " + year + ":");
            autoresVivos.forEach(a -> System.out.println(a.nombre()));
        }
    }


    private void estadisticas() {
        DoubleSummaryStatistics est = datos.resultados().stream()
                .filter(d -> d.numeroDeDescargas() != null && d.numeroDeDescargas() > 0)
                .collect(Collectors.summarizingDouble(DatosLibros::numeroDeDescargas));

        System.out.println("Cantidad media de descargas: " + est.getAverage());
        System.out.println("Cantidad máxima de descargas: " + est.getMax());
        System.out.println("Cantidad mínima de descargas: " + est.getMin());
        System.out.println("Cantidad de registros evaluados para calcular las estadísticas: " + est.getCount());
    }
    
    private void librosRegistrados() {
        libros = librosRepository.findAll();
        libros.forEach(System.out::println);
    }
}
