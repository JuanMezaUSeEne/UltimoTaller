package audios;

import audios.Audio;
import audios.Cancion;
import audios.EpisodioPodcast;

public class AudioFactory {

    public static Audio crearAudio(String linea) {
    	
        String[] datos = linea.split(";", -1);

        if (datos.length != 6) {
            return null;
        }

        String tipo = datos[0].trim();
        System.out.println(tipo+(tipo.equals("cancion")));
        switch (tipo.toLowerCase()) {

            case "cancion":

                return new Cancion(datos[1].trim(),datos[2].trim(),datos[3].trim(),datos[4].trim(),datos[5].trim(),datos[0].trim());

            case "podcast":

                try {
                    return new EpisodioPodcast(datos[1].trim(),datos[2].trim(),Integer.parseInt(datos[3].trim()),datos[4].trim(),datos[5].trim(),datos[0].trim());

                } catch (NumberFormatException e) {
                    return null;
                }

            default:
                return null;
        }
    }
}