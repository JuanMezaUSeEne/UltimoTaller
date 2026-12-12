package audios;

public class EpisodioPodcast extends Audio {

    private String nombrePodcast;
    private int numeroEpisodio;

    public EpisodioPodcast(String titulo, String nombrePodcast,
                           int numeroEpisodio, String rutaSonido,
                           String rutaPortada,String tipo) {

        super(titulo, rutaSonido, rutaPortada,tipo);

        this.nombrePodcast = nombrePodcast;
        this.numeroEpisodio = numeroEpisodio;
    }

    public String getNombrePodcast() {
        return nombrePodcast;
    }

    public int getNumeroEpisodio() {
        return numeroEpisodio;
    }
    
    public int getNum() { return getNumeroEpisodio();}

    public void setNombrePodcast(String nombrePodcast) {
        this.nombrePodcast = nombrePodcast;
    }

    public void setNumeroEpisodio(int numeroEpisodio) {
        this.numeroEpisodio = numeroEpisodio;
    }

    @Override
    public void reproducir() {
        System.out.println("Reproduciendo podcast: " + nombrePodcast
                           + " - Episodio " + numeroEpisodio);
    }

    @Override
    public String getInformacion() {
        return nombrePodcast + " - Episodio " + numeroEpisodio
               + ": " + getTitulo();
    }
    public String getatr2() {
    	return nombrePodcast;
    }
}

