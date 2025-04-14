package ar.edu.utn.frba.dds.domain;

public class Categoria {
    private String descripcion;

    public Categoria(String descripcion) {
        this.descripcion = descripcion;
    }
    public String getDescripcion() {return descripcion;}
    public void setDescripcion(String descripcion) {this.descripcion = descripcion;}
}
