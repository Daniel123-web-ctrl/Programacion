package algoritmos;

public class Main {

    public static void main(String[] args) {

        // Matriz de distancias entre las ciudades
        int[][] distancias = {
            {0, 35, 40, 45, 35}, // A
            {35, 0, 30, 35, 18}, // B
            {40, 30, 0, 20, 43}, // C
            {45, 35, 20, 0, 35}, // D
            {35, 18, 43, 35, 0}  // E
        };

        String[] ciudades = {"A", "B", "C", "D", "E"};

        boolean[] visitado = new boolean[5];

        int ciudadActual = 0; // Comenzamos en A
        int distanciaTotal = 0;

        visitado[ciudadActual] = true;

        System.out.println("RECORRIDO VORAZ");
        System.out.println("Inicio: " + ciudades[ciudadActual]);

        // Visitamos las ciudades restantes
        for (int paso = 1; paso < ciudades.length; paso++) {

            int siguienteCiudad = -1;
            int menorDistancia = Integer.MAX_VALUE;

            // Buscar la ciudad más próxima no visitada
            for (int i = 0; i < ciudades.length; i++) {

                if (!visitado[i] && distancias[ciudadActual][i] < menorDistancia) {

                    menorDistancia = distancias[ciudadActual][i];
                    siguienteCiudad = i;
                }
            }

            // Seleccionar la ciudad encontrada
            visitado[siguienteCiudad] = true;

            distanciaTotal += menorDistancia;

            System.out.println(
                ciudades[ciudadActual] + " -> " +
                ciudades[siguienteCiudad] + " = " +
                menorDistancia + " millas"
            );

            ciudadActual = siguienteCiudad;
        }

        // Regresar al punto de inicio
        int distanciaRegreso = distancias[ciudadActual][0];

        distanciaTotal += distanciaRegreso;

        System.out.println(
            ciudades[ciudadActual] + " -> A = " +
            distanciaRegreso + " millas"
        );

        System.out.println("--------------------------------");
        System.out.println("Distancia total: " + distanciaTotal + " millas");
    }
}