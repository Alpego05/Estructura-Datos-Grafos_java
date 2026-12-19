package practicaGrafo;

import graphsDSESIUCLM.Element; //Cumple el contrato de la interfaz Element
//Donde en esta interfaz encontraremos solo String getID();
//Sirve para el grafo tenga una clase unica con la que identificar y buscar cada vertice o arista


public class DecoratedElement<T> implements Element {
	//Aqui veremos si ya hemos visita para no dar vueltas
	//Y desde que aeropuerto he llegado a el, para poder reconstruir el camino al final
	//Seria el profe que dirige el aeropuerto
	private T element; //Guarda el objeto aeropuerto
	private String id;  //Guarda el identificador unico
	private boolean visitado; //Marca si el nodo ya se ha visitado
	private DecoratedElement<T> anterior; //Guarda el nodo anterior desde el que llegamos 
	
	public DecoratedElement(T element, String id) {
		this.element = element;
	    this.id = id;
	    this.visitado = false; //Al principio nadie esta visitado
	    this.anterior = null; //Y nadie tiene padre     
	}
	
	public String getID() { //Metodo de la interfaz Element         
	    return id;
	  }
	
	public T getElement() {
	    return element;
	  }
	
	public boolean getVisited() {
	    return visitado;
	  }
	public void setVisited(boolean b) {
	    visitado = b;
	  }
	
	public DecoratedElement<T> getAnterior() {
	    return anterior;
	  }
	
	public void setAnterior(DecoratedElement<T> a) {
	    anterior = a;
	  }
	
	
	
	
	

}
