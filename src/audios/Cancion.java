package audios;


public class Cancion extends Audio {

    private String artista;
    private String genero;

    public Cancion(String titulo, String artista, String genero,
                   String rutaSonido, String rutaPortada,String  tipo) {

        super(titulo, rutaSonido, rutaPortada, tipo);

        this.artista = artista;
        this.genero = genero;
    }

    public String getArtista() {
        return artista;
    }

    public String getGenero() {
        return genero;
    }

    public void setArtista(String artista) {
        this.artista = artista;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    @Override
    public void reproducir() {
        System.out.println("Reproduciendo canción: " + getTitulo());
    }

    @Override
    public String getInformacion() {
        return getTitulo() + " - " + artista + " (" + genero + ")";
    }

    public String getatr2() {
    	return genero;
    }
}
