package core.dto;

public class TareaDto {

    private Long id;
    private String titulo;
    private String descripcion;
    private String fecha;
    private boolean completada;
    private Long usuarioId;
    private Long tipoTareaId;
    private String tipoTareaNombre;
    private String tipoTareaColor;

    public Long getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getDescripcion() { return descripcion; }
    public String getFecha() { return fecha; }
    public boolean isCompletada() { return completada; }
    public Long getUsuarioId() { return usuarioId; }
    public Long getTipoTareaId() { return tipoTareaId; }
    public String getTipoTareaNombre() { return tipoTareaNombre; }
    public String getTipoTareaColor() { return tipoTareaColor; }
}