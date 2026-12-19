package practicaGrafo;

import graphsDSESIUCLM.Element; 

public class Interaction<E>  implements Element {
	//Cada ruta(arista) tiene que guardar su peso (cuantas areolineas tiene)
	//Se necesita un ID, igual que con los vertices
	//Entonces aqui se guardaran las dos cosas: El numero de lina del CSV (ID de la arista)
	//Y el peso (numero de aerolineas)
	
		private Integer nLinea; //Guarda el num de linea como objeto
		private E peso; //Guarda el peso de la ruta con el tipo generico E
		
		public Interaction(int n, E p) {
		    nLinea = n;
		    peso = p;
		  }
		
		public String getID() {  
			return nLinea.toString();
		}
		
		public E getElement() {         
		    return peso;
		  }
		
	}
	

