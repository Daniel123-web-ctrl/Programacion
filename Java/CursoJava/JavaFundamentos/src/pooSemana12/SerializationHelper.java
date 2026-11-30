import java.io.*;

public class SerializationHelper {

    public static void serialize(Object objeto, String ruta, String nombreArchivo) {
        String rutaCompleta = ruta + File.separator + nombreArchivo;
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(rutaCompleta))) {
            oos.writeObject(objeto);
            System.out.println("Objeto guardado correctamente.");
        } catch (IOException e) {
            System.out.println("Error al serializar: " + e.getMessage());
        }
    }

    public static Object deserialize(String rutaArchivo) {
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(rutaArchivo))) {
            return ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error al deserializar: " + e.getMessage());
            return null;
        }
    }
}