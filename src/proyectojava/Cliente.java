package proyectojava;

public class Cliente {

    private int id;
    private String nombre;
    private String telefono;
    private String correo;

    public Cliente() {
    }

    public Cliente(int var1, String var2, String var3, String var4) {
        this.id = var1;
        this.nombre = var2;
        this.telefono = var3;
        this.correo = var4;
    }

    public int getId() {
        return this.id;
    }

    public void setId(int var1) {
        this.id = var1;
    }

    public String getNombre() {
        return this.nombre;
    }

    public void setNombre(String var1) {
        this.nombre = var1;
    }

    public String getTelefono() {
        return this.telefono;
    }

    public void setTelefono(String var1) {
        this.telefono = var1;
    }

    public String getCorreo() {
        return this.correo;
    }

    public void setCorreo(String var1) {
        this.correo = var1;
    }

    public String toString() {
        return "Cliente{id=" + this.id + ", nombre='" + this.nombre + "', telefono='" + this.telefono + "', correo='" + this.correo + "'}";
    }
}
