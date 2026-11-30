import java.text.SimpleDateFormat;
import java.util.Date;

public class Main {
    public static void main(String[] args) throws Exception {
        Date fecha = new SimpleDateFormat("dd/MM/yyyy").parse("04/04/1991");
        Movie pelicula = new Movie("The Silence of the Lambs", "Thriller", 19000000, fecha);

        // Guardar
        SerializationHelper.serialize(pelicula, ".", "movie.ser");

        // Leer
        Movie leida = (Movie) SerializationHelper.deserialize("./movie.ser");
        System.out.println(leida);
    }
}