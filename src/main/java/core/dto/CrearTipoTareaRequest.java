package core.dto;

public class CrearTipoTareaRequest {

    private String nombre;
    private String descripcion;
    private String color;

    public CrearTipoTareaRequest(String nombre, String descripcion, String color) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.color = color;
    }

    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public String getColor() { return color; }
}