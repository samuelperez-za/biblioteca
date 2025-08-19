import java.util.*;
import java.time.*;

class Libro {
    private String titulo;
    private String autor;
    private String codigo;
    private boolean disponible;

    public Libro(String titulo, String autor, String codigo) {
        this.titulo = titulo;
        this.autor = autor;
        this.codigo = codigo;
        this.disponible = true;
    }

    public String getCodigo() { return codigo; }
    public boolean isDisponible() { return disponible; }
    public void marcarPrestado() { disponible = false; }
    public void marcarDisponible() { disponible = true; }

    public void mostrarDatos() {
        System.out.println("[" + codigo + "] " + titulo + " - " + autor + " | Disponible: " + disponible);
    }
}

class Usuario {
    private String nombre;
    private String idUsuario;
    private List<Libro> librosPrestados;

    public Usuario(String nombre, String idUsuario) {
        this.nombre = nombre;
        this.idUsuario = idUsuario;
        this.librosPrestados = new ArrayList<>();
    }

    public String getIdUsuario() { return idUsuario; }
    public List<Libro> getLibrosPrestados() { return librosPrestados; }

    public void mostrarDatos() {
        System.out.println("Usuario: " + nombre + " (ID: " + idUsuario + ")");
        System.out.println("Libros prestados: " + librosPrestados.size());
    }

    public boolean agregarPrestamo(Libro libro) {
        if (librosPrestados.size() < 3) {
            librosPrestados.add(libro);
            return true;
        } else {
            System.out.println("El usuario ya tiene 3 libros prestados.");
            return false;
        }
    }

    public void devolverLibro(Libro libro) {
        librosPrestados.remove(libro);
    }
}

class Prestamo {
    private Libro libro;
    private Usuario usuario;
    private LocalDate fechaInicio;
    private LocalDate fechaLimite;

    public Prestamo(Libro libro, Usuario usuario) {
        this.libro = libro;
        this.usuario = usuario;
        this.fechaInicio = LocalDate.now();
        this.fechaLimite = fechaInicio.plusDays(7);
    }

    public Libro getLibro() { return libro; }
    public Usuario getUsuario() { return usuario; }
    public LocalDate getFechaLimite() { return fechaLimite; }

    public void mostrarDatos() {
        System.out.println("Préstamo -> Libro: " + libro.getCodigo() + ", Usuario: " + usuario.getIdUsuario()
                + ", Fecha inicio: " + fechaInicio + ", Fecha límite: " + fechaLimite);
    }
}

class Biblioteca {
    private List<Libro> libros;
    private List<Usuario> usuarios;
    private List<Prestamo> prestamos;

    public Biblioteca() {
        libros = new ArrayList<>();
        usuarios = new ArrayList<>();
        prestamos = new ArrayList<>();
    }

    public void registrarLibro(String titulo, String autor, String codigo) {
        libros.add(new Libro(titulo, autor, codigo));
        System.out.println("Libro registrado.");
    }

    public void registrarUsuario(String nombre, String idUsuario) {
        usuarios.add(new Usuario(nombre, idUsuario));
        System.out.println("Usuario registrado.");
    }

    public void prestarLibro(String idUsuario, String codigoLibro) {
        Usuario usuario = buscarUsuario(idUsuario);
        Libro libro = buscarLibro(codigoLibro);

        if (usuario != null && libro != null && libro.isDisponible()) {
            if (usuario.agregarPrestamo(libro)) {
                libro.marcarPrestado();
                Prestamo p = new Prestamo(libro, usuario);
                prestamos.add(p);
                System.out.println("Libro prestado correctamente.");
            }
        } else {
            System.out.println("No se pudo realizar el préstamo.");
        }
    }

    public void devolverLibro(String idUsuario, String codigoLibro) {
        Usuario usuario = buscarUsuario(idUsuario);
        Libro libro = buscarLibro(codigoLibro);

        if (usuario != null && libro != null) {
            Prestamo prestamo = buscarPrestamo(usuario, libro);
            if (prestamo != null) {
                LocalDate hoy = LocalDate.now();
                long diasRetraso = java.time.temporal.ChronoUnit.DAYS.between(prestamo.getFechaLimite(), hoy);
                if (diasRetraso > 0) {
                    System.out.println("Devolución con retraso de " + diasRetraso + " días.");
                    System.out.println("Multa a pagar: $" + (diasRetraso * 500));
                } else {
                    System.out.println("Devolución sin retraso.");
                }
                usuario.devolverLibro(libro);
                libro.marcarDisponible();
                prestamos.remove(prestamo);
            } else {
                System.out.println("No existe un préstamo registrado para este libro y usuario.");
            }
        }
    }

    public void mostrarLibrosDisponibles() {
        System.out.println("Libros disponibles:");
        for (Libro l : libros) {
            if (l.isDisponible()) l.mostrarDatos();
        }
    }

    public void mostrarUsuarios() {
        System.out.println("Usuarios registrados:");
        for (Usuario u : usuarios) u.mostrarDatos();
    }

    public void mostrarHistorialPrestamos() {
        System.out.println("Historial de préstamos:");
        for (Prestamo p : prestamos) p.mostrarDatos();
    }

    private Usuario buscarUsuario(String id) {
        for (Usuario u : usuarios) if (u.getIdUsuario().equals(id)) return u;
        return null;
    }

    private Libro buscarLibro(String codigo) {
        for (Libro l : libros) if (l.getCodigo().equals(codigo)) return l;
        return null;
    }

    private Prestamo buscarPrestamo(Usuario u, Libro l) {
        for (Prestamo p : prestamos) {
            if (p.getUsuario() == u && p.getLibro() == l) return p;
        }
        return null;
    }
}

public class Main {
    public static void main(String[] args) {
        Biblioteca biblioteca = new Biblioteca();
        Scanner sc = new Scanner(System.in);
        int opcion;

        do {
            System.out.println("\n===== SISTEMA DE BIBLIOTECA =====");
            System.out.println("1. Registrar libro");
            System.out.println("2. Registrar usuario");
            System.out.println("3. Prestar libro");
            System.out.println("4. Devolver libro");
            System.out.println("5. Mostrar libros disponibles");
            System.out.println("6. Mostrar usuarios");
            System.out.println("7. Mostrar historial de préstamos");
            System.out.println("0. Salir");
            System.out.print("Seleccione una opción: ");
            opcion = sc.nextInt();
            sc.nextLine();

            switch (opcion) {
                case 1:
                    System.out.print("Título: ");
                    String titulo = sc.nextLine();
                    System.out.print("Autor: ");
                    String autor = sc.nextLine();
                    System.out.print("Código: ");
                    String codigo = sc.nextLine();
                    biblioteca.registrarLibro(titulo, autor, codigo);
                    break;
                case 2:
                    System.out.print("Nombre usuario: ");
                    String nombre = sc.nextLine();
                    System.out.print("ID usuario: ");
                    String id = sc.nextLine();
                    biblioteca.registrarUsuario(nombre, id);
                    break;
                case 3:
                    System.out.print("ID usuario: ");
                    id = sc.nextLine();
                    System.out.print("Código libro: ");
                    codigo = sc.nextLine();
                    biblioteca.prestarLibro(id, codigo);
                    break;
                case 4:
                    System.out.print("ID usuario: ");
                    id = sc.nextLine();
                    System.out.print("Código libro: ");
                    codigo = sc.nextLine();
                    biblioteca.devolverLibro(id, codigo);
                    break;
                case 5:
                    biblioteca.mostrarLibrosDisponibles();
                    break;
                case 6:
                    biblioteca.mostrarUsuarios();
                    break;
                case 7:
                    biblioteca.mostrarHistorialPrestamos();
                    break;
                case 0:
                    System.out.println("Saliendo del sistema...");
                    break;
                default:
                    System.out.println("Opción inválida.");
            }
        } while (opcion != 0);

        sc.close();
    }
}
