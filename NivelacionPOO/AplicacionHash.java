package NivelacionPOO;


/**
*
* @author C28632
*/
public class AplicacionHash {

   public static void main(String[] args) {
                            //0      1    2      3     4      5    6      7  
       String elementos[] = {"10", "30", "45", "21", "78", "100", "48", "200"};

       String[] tablaHash = new String[8];

       // Inserción
       /////////////////////////////////////////////////////////////////
       for (String elemento : elementos) {
        /*for(int i=0; i<elementos.lenght();i++)
            elemento=elementos[i]*/
           int numero = Integer.parseInt(elemento);
           int indiceOriginal = numero % 7; //3
           int indice = indiceOriginal;

           System.out.println("El indice es " + indiceOriginal + " para el elemento " + elemento);

           while (tablaHash[indice] != null) {

               int nuevoIndice = indice + 1;

               System.out.println("Ocurrio una colision en el indice " + indice + " cambiando al indice " + nuevoIndice);

               indice = nuevoIndice;
           }

           tablaHash[indice] = elemento;

           System.out.println();
       }   //////////////////////////////////////////////////////////////////

       // Mostrar tabla hash
       System.out.println("TABLA HASH");
       System.out.println("Indice\tValor");

       for (int i = 0; i < tablaHash.length; i++) {
           System.out.println(i + "\t" + tablaHash[i]);
       }

       // Búsqueda
       String buscar = "100";

       System.out.println("\nBUSQUEDA");

       boolean encontrado = false;

       for (int i = 0; i < tablaHash.length; i++) {

           if (buscar.equals(tablaHash[i])) {

               System.out.println("El elemento " + buscar + " fue encontrado en el indice " + i);

               encontrado = true;
               break;
           }
       }

       if (!encontrado) {
           System.out.println("Elemento no encontrado");
       }
   }
}