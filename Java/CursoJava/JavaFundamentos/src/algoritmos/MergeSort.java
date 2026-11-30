package algoritmos;

import java.util.Arrays;

public class MergeSort {

    public static void mergeSort(int[] a, int inicio, int fin) {
        if (inicio >= fin) return; //caso base:condición que permite terminar las llamadas recursivas.

        int medio = (inicio + fin) / 2;
        mergeSort(a, inicio, medio);
        mergeSort(a, medio + 1, fin);
        merge(a, inicio, medio, fin);
    }

    private static void merge(int[] a, int inicio, int medio, int fin) {
        int[] temp = new int[fin - inicio + 1];
        int i = inicio, j = medio + 1, k = 0;

        while (i <= medio && j <= fin) {
            if (a[i] <= a[j]) temp[k++] = a[i++];
            else              temp[k++] = a[j++];
        }
        while (i <= medio) temp[k++] = a[i++];
        while (j <= fin)   temp[k++] = a[j++];

        for (k = 0; k < temp.length; k++) {
            a[inicio + k] = temp[k];
        }
    }

    public static void main(String[] args) {
        // ARREGLO DESORDENADO
        System.out.println(String.format("indice  : %d  %d  %d %d %d",0, 1, 2, 3, 4));
        System.out.println(String.format("valores : %d %d %d %d %d",8, 27, 43, 3, 9));
        
        int[] datos = {8, 27, 43, 3, 9};
       // System.out.println("Arreglo Desordenado: " + Arrays.toString(datos));

        mergeSort(datos, 0, datos.length - 1);

        // ARREGLO ORDENADO
        //System.out.println("Arreglo Ordenado:    " + Arrays.toString(datos));
    }
}