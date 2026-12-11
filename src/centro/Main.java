//Juan Meza - 21297106-5 - ICCI

package centro;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        // Obtener la biblioteca Singleton
        Biblioteca biblioteca = Biblioteca.getInstancia();

        // Leer el archivo biblioteca.txt
        try (Scanner lector = new Scanner(new File("biblioteca.txt"))) {
            while (lector.hasNextLine()) {
                String linea = lector.nextLine();
                if (!linea.trim().isEmpty()) {
                    biblioteca.agregarAudio(linea);
                }
            }
            System.out.println("Biblioteca cargada correctamente.");
        } catch (FileNotFoundException e) {
            System.out.println("No se encontró el archivo biblioteca.txt.");
        }

        // Lanzar la interfaz gráfica
        new Gui().iniciar();
    for(int i = 0; i<biblioteca.getAudios().size();i++) {
    	System.out.println(biblioteca.getAudios().get(i).getTitulo());
    }
    }
}