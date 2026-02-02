import java.util.Locale;
import java.util.Scanner;

public class Ejercicio2 {

    // =====================
    // ESTUDIANT MODEL 
    // =====================
    static class Alumno {
        String id;
        String nombreCompleto;
        double[] notas;
        int totalNotas;

        Alumno(String id, String nombreCompleto, int limiteNotas) {
            this.id = id;
            this.nombreCompleto = nombreCompleto;
            if (limiteNotas < 3) limiteNotas = 3;
            this.notas = new double[limiteNotas];
            this.totalNotas = 0;
        }

        void registrarNota(double valor) {
            if (valor < 0.0 || valor > 5.0) {
                System.out.println("La nota debe estar entre 0.0 y 5.0");
                return;
            }
            if (totalNotas == notas.length) {
                System.out.println("No se pueden registrar más notas.");
                return;
            }
            notas[totalNotas++] = valor;
        }

        double calcularPromedio() {
            if (totalNotas == 0) return 0.0;
            double acumulado = 0;
            for (int i = 0; i < totalNotas; i++) {
                acumulado += notas[i];
            }
            return acumulado / totalNotas;
        }

        double obtenerMayor() {
            if (totalNotas == 0) return 0.0;
            double mayor = notas[0];
            for (int i = 1; i < totalNotas; i++) {
                if (notas[i] > mayor) mayor = notas[i];
            }
            return mayor;
        }

        double obtenerMenor() {
            if (totalNotas == 0) return 0.0;
            double menor = notas[0];
            for (int i = 1; i < totalNotas; i++) {
                if (notas[i] < menor) menor = notas[i];
            }
            return menor;
        }

        boolean aprobado() {
            return calcularPromedio() >= 3.0;
        }

        String nivel() {
            double p = calcularPromedio();
            if (p >= 4.5) return "Excelente";
            if (p >= 3.5) return "Bueno";
            if (p >= 3.0) return "Aceptable";
            return "Insuficiente";
        }

        @Override
        public String toString() {
            return "[" + id + "] " + nombreCompleto +
                    " | Prom: " + String.format(Locale.US, "%.2f", calcularPromedio()) +
                    " | Máx: " + String.format(Locale.US, "%.2f", obtenerMayor()) +
                    " | Mín: " + String.format(Locale.US, "%.2f", obtenerMenor()) +
                    " | Estado: " + (aprobado() ? "Aprobado" : "Reprobado") +
                    " | Nivel: " + nivel();
        }
    }

    // =====================
    // Gestión del cursos
    // =====================
    static class AdministradorCurso {
        Alumno[] grupo;
        int registrados;

        AdministradorCurso(int capacidad) {
            grupo = new Alumno[capacidad];
            registrados = 0;
        }

        boolean agregar(Alumno a) {
            if (registrados == grupo.length) {
                System.out.println("No hay más cupos disponibles.");
                return false;
            }
            if (buscar(a.id) != null) {
                System.out.println("Código ya existente.");
                return false;
            }
            grupo[registrados++] = a;
            return true;
        }

        Alumno buscar(String id) {
            for (int i = 0; i < registrados; i++) {
                if (grupo[i].id.equalsIgnoreCase(id)) return grupo[i];
            }
            return null;
        }

        void ordenarPorPromedio() {
            boolean cambio;
            int n = registrados;
            do {
                cambio = false;
                for (int i = 0; i < n - 1; i++) {
                    if (grupo[i].calcularPromedio() < grupo[i + 1].calcularPromedio()) {
                        Alumno aux = grupo[i];
                        grupo[i] = grupo[i + 1];
                        grupo[i + 1] = aux;
                        cambio = true;
                    }
                }
                n--;
            } while (cambio);
        }
    }

    // =====================
    // Programa principal
    // =====================
    private static final int MAX_ESTUDIANTES = 100;
    private static final int MAX_NOTAS = 50;

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        Scanner entrada = new Scanner(System.in);
        AdministradorCurso admin = new AdministradorCurso(MAX_ESTUDIANTES);

        boolean activo = true;
        while (activo) {
            mostrarMenu();
            int opcion = leerNumero(entrada, "Opción: ");

            switch (opcion) {
                case 1 -> crearAlumno(entrada, admin);
                case 2 -> cargarNotas(entrada, admin);
                case 3 -> listar(admin);
                case 4 -> {
                    admin.ordenarPorPromedio();
                    System.out.println("Orden aplicado correctamente.");
                }
                case 5 -> activo = false;
                default -> System.out.println("Opción no válida.");
            }
            System.out.println();
        }
        entrada.close();
    }

    // =====================
    // Utilidades
    // =====================
    static void mostrarMenu() {
        System.out.println("==== SISTEMA DE NOTAS ====");
        System.out.println("1. Registrar alumno");
        System.out.println("2. Agregar calificaciones");
        System.out.println("3. Mostrar alumnos");
        System.out.println("4. Ordenar por promedio");
        System.out.println("5. Salir");
    }

    static void crearAlumno(Scanner sc, AdministradorCurso admin) {
        System.out.print("Código: ");
        String id = sc.nextLine().trim();
        System.out.print("Nombre: ");
        String nombre = sc.nextLine().trim();

        if (admin.agregar(new Alumno(id, nombre, MAX_NOTAS))) {
            System.out.println("Alumno registrado.");
        }
    }

    static void cargarNotas(Scanner sc, AdministradorCurso admin) {
        System.out.print("Código del alumno: ");
        Alumno a = admin.buscar(sc.nextLine().trim());
        if (a == null) {
            System.out.println("Alumno no encontrado.");
            return;
        }

        while (true) {
            System.out.print("Nota (-1 para salir): ");
            double n = Double.parseDouble(sc.nextLine());
            if (n == -1) break;
            a.registrarNota(n);
        }
    }

    static void listar(AdministradorCurso admin) {
        for (int i = 0; i < admin.registrados; i++) {
            System.out.println((i + 1) + ". " + admin.grupo[i]);
        }
    }

    static int leerNumero(Scanner sc, String msg) {
        while (true) {
            System.out.print(msg);
            try {
                return Integer.parseInt(sc.nextLine());
            } catch (Exception e) {
                System.out.println("Ingrese un número válido.");
            }
        }
    }
}
