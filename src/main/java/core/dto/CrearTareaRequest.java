package core.dto;

public class CrearTareaRequest {

    private String titulo;
    private String descripcion;
    private String fecha;
    private Long tipoTareaId;

    public CrearTareaRequest(String titulo, String descripcion, String fecha, Long tipoTareaId) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.fecha = fecha;
        this.tipoTareaId = tipoTareaId;
    }

    public String getTitulo() { return titulo; }
    public String getDescripcion() { return descripcion; }
    public String getFecha() { return fecha; }
    public Long getTipoTareaId() { return tipoTareaId; }
}