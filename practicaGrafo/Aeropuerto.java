package practicaGrafo;

public class Aeropuerto {
	
	private String iata;
	private String nombre; 
	private String ciudad;
	private String pais;
	
	public Aeropuerto(String iata, String nombre, String ciudad, String pais) {
		this.iata = iata;
	    this.nombre = nombre;
	    this.ciudad = ciudad;
	    this.pais = pais;
	    
	}
	
	public String getIata() {
        return iata;
    }
	
	public String getNombre() {
        return nombre;
    }
	
	public String getCiudad() {
        return ciudad;
    }
	
	public String getPais() {
        return pais;
    }
	
	public String toString() {
	    return iata + " - " + nombre + " (" + ciudad + ", " + pais + ")";
	  }
	
}
