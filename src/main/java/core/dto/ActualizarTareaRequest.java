package core.dto;

public class ActualizarTareaRequest {

    private String titulo;
    private String descripcion;
    private String fecha;

    public ActualizarTareaRequest(String titulo, String descripcion, String fecha) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.fecha = fecha;
    }

    // Getters
    public String getTitulo() { return titulo; }
    public String getDescripcion() { return descripcion; }
    public String getFecha() { return fecha; }
}