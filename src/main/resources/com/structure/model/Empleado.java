package resources.com.structure.model;
import resources.com.structure.exceptions.DatosNoCorrectosException;
public class Empleado {
    public String nombre;
    public String dni;
    public char sexo;
    private int categoria;
    public int anyos;

    public Empleado(String nombre, String dni, char sexo, int categoria, int anyos) throws DatosNoCorrectosException{
        this.nombre = nombre;
        this.dni = dni;
        this.sexo = sexo;
        if(categoria >=1 && categoria <= 10 && anyos >= 0){
            this.categoria = categoria;
            this.anyos = anyos;
        }
        else{
            throw new DatosNoCorrectosException("Datos no correctos");
        }
    }

    public Empleado(String nombre, String dni, char sexo) {
        this.nombre = nombre;
        this.dni = dni;
        this.sexo = sexo;
        this.categoria = 1;
        this.anyos = 0;
    }

    public Empleado() {
        // TODO Auto-generated constructor stub
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public char getSexo() {
        return sexo;
    }

    public void setSexo(char sexo) {
        this.sexo = sexo;
    }

    public int getCategoria() {
        return categoria;
    }

    public void setCategoria(int categoria) {
        this.categoria = categoria;
    }

    public int getAnyos() {
        return anyos;
    }

    public void setAnyos(int anyos) {
        this.anyos = anyos;
    }

    public void incrAnyo(){this.anyos++;}

    public void imprime() {
        System.out.println("Nombre: " + nombre + ", Dni: " + dni + ", Sexo: " + sexo + ", Categoria: " + categoria + ", Anyos trabajados: " + anyos);
    }
}

