package audios;

public abstract class Audio {

    private String titulo;
    private String rutaSonido;
    private String rutaPortada;
    private double duracion;

    public Audio(String titulo, String rutaSonido, String rutaPortada) {
        this.titulo = titulo;
        this.rutaSonido = rutaSonido;
        this.rutaPortada = rutaPortada;
        this.duracion = 0;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getRutaSonido() {
        return rutaSonido;
    }

    public String getRutaPortada() {
        return rutaPortada;
    }

    public double getDuracion() {
        return duracion;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public void setRutaSonido(String rutaSonido) {
        this.rutaSonido = rutaSonido;
    }

    public void setRutaPortada(String rutaPortada) {
        this.rutaPortada = rutaPortada;
    }

    public void setDuracion(double duracion) {
        this.duracion = duracion;
    }

    public abstract void reproducir();

    public abstract String getInformacion();
}
