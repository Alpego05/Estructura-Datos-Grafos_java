package practicaGrafo; 

import graphsDSESIUCLM.Edge;
import java.util.ArrayList;
import java.util.List;
import java.util.Iterator;
import graphsDSESIUCLM.Graph;
import graphsDSESIUCLM.TreeMapGraph;
import graphsDSESIUCLM.Vertex;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;
import java.util.LinkedList;
import java.util.Queue;

public class Main {

	 //Corta una linea del CSV por comas, pero respeta las comas que esten dentro de comillas
	 //Ejemplo: AMQ,"Pattimura Airport, Ambon",Ambon,Indonesia  -> 4 campos y no 5
	 public static String[] partirLinea(String linea) {
		 List<String> campos = new ArrayList<String>(); //Aqui se van guardando los campos
		 StringBuilder actual = new StringBuilder(); //Campo que se esta leyendo ahora mismo
		 boolean dentroComillas = false; //Indica si estamos dentro de unas comillas
		 for (int i = 0; i < linea.length(); i++) { //Recorre la linea caracter a caracter
			 char c = linea.charAt(i);
			 if (c == '"') { //Si es una comilla, entra o sale del modo comillas y no se guarda
				 dentroComillas = !dentroComillas;
			 }else if (c == ',' && !dentroComillas) { //Coma fuera de comillas: termina el campo
				 campos.add(actual.toString());
				 actual = new StringBuilder(); //Empieza un campo nuevo
			 }else {
				 actual.append(c); //Cualquier otro caracter se añade al campo actual
			 }
		 }
		 campos.add(actual.toString()); //Añade el ultimo campo, que no termina en coma
		 return campos.toArray(new String[0]); //Lo devuelve como array, igual que hacia split
	 }

	 public static void leerAeropuertos (String nombre, Graph<DecoratedElement<Aeropuerto>, Interaction<Integer>> g ){
		 try {
			 Scanner f = new Scanner(new File(nombre)); 
			 f.nextLine(); 
			 while (f.hasNextLine()) { 
				 String[] p = partirLinea(f.nextLine()); //CAMBIADO: antes era split(","), que rompia los nombres con comas
				 Aeropuerto a = new Aeropuerto(p[0], p[1], p[2], p[3]); 
				 g.insertVertex(new DecoratedElement<Aeropuerto>(a, p[0])); 
			 }
			 f.close(); 
		 }catch (FileNotFoundException e) {
			 System.out.println("Fichero no encontrado");
		 }
	 }
	 
	 public static void leerRutas(String nombre, Graph<DecoratedElement<Aeropuerto>, Interaction<Integer>> g) {
		 try {
		      Scanner f = new Scanner(new File(nombre)); 
		      f.nextLine(); 
		      int n = 0; 
		      while (f.hasNextLine()) { 
		    	  n++; 
		    	  String[] p = f.nextLine().split(","); 
		    	  int peso = Integer.parseInt(p[2]); 
		    	  Vertex<DecoratedElement<Aeropuerto>> v1 = g.getVertex(p[0]); 
		    	  Vertex<DecoratedElement<Aeropuerto>> v2 = g.getVertex(p[1]); 
		    	  //CAMBIADO: solo inserta la arista si los dos aeropuertos existen en el grafo
		    	  if (v1 != null && v2 != null) {
		    		  g.insertEdge(v1, v2, new Interaction<Integer>(n, peso));
		    	  }
		      }
		      f.close();
		      }catch (FileNotFoundException e) {
		    	  System.out.println("Fichero no encontrado");
		      }
	 }
	 
	 //Apartado a): SIN CAMBIOS
	 public static void estadisticas(Graph<DecoratedElement<Aeropuerto>, Interaction<Integer>> g) {
		 int maxVecinos = -1; 
		 int minTrafico = Integer.MAX_VALUE; 
		 List<String> hubs = new ArrayList<String>(); 
		 List<String> aislados = new ArrayList<String>(); 
		 
		 Iterator<Vertex<DecoratedElement<Aeropuerto>>> it = g.getVertices();
		 while (it.hasNext()) { 
			 Vertex<DecoratedElement<Aeropuerto>> v = it.next(); 
			 int vecinos = 0; 
			 int trafico = 0; 
		
			 Iterator<Edge<Interaction<Integer>>> ie = g.incidentEdges(v); 
			 while (ie.hasNext()) { 
				 Edge<Interaction<Integer>> e = ie.next(); 
				 vecinos++; 
				 trafico += e.getElement().getElement(); 
			 }
			 String nombre = v.getElement().getElement().toString();
			 
			 if (vecinos > maxVecinos) { 
				 maxVecinos = vecinos; 
				 hubs.clear(); 
			     hubs.add(nombre); 
				}else if (vecinos == maxVecinos) {
					hubs.add(nombre); 
				}
			 
			 if (trafico < minTrafico) { 
				 minTrafico = trafico; 
			        aislados.clear(); 
			        aislados.add(nombre); 
			 }else if (trafico == minTrafico) {
				 aislados.add(nombre);
			 }
		 }
		 
		 System.out.println("\nHub principal (" + maxVecinos + " destinos directos):"); 
		 System.out.println("  " + hubs); 
		 System.out.println("Más aislado (tráfico total " + minTrafico + "):"); 
		 System.out.println("  " + aislados);  
	 }
	 
	 //Deja todos los aeropuertos como "no visitados" y sin anterior
	 //Hay que llamarlo antes de cada busqueda, si no quedarian marcas de la busqueda anterior
	 public static void reiniciar(Graph<DecoratedElement<Aeropuerto>, Interaction<Integer>> g) {
		 Iterator<Vertex<DecoratedElement<Aeropuerto>>> it = g.getVertices(); //Recorre todos los aeropuertos
		 while (it.hasNext()) {
			 DecoratedElement<Aeropuerto> d = it.next().getElement(); //Saca el DecoratedElement del vertice
			 d.setVisited(false); //Nadie visitado
			 d.setAnterior(null); //Nadie tiene anterior
		 }
	 }
	 
	 //Reconstruye el camino yendo de destino hacia atras con getAnterior() y lo imprime en orden
	 public static void imprimirCamino(DecoratedElement<Aeropuerto> destino) {
		 LinkedList<DecoratedElement<Aeropuerto>> camino = new LinkedList<DecoratedElement<Aeropuerto>>();
		 DecoratedElement<Aeropuerto> actual = destino; //Empieza por el final
		 while (actual != null) { //El origen no tiene anterior, asi que ahi se para
			 camino.addFirst(actual); //Se mete al principio para que quede ordenado de origen a destino
			 actual = actual.getAnterior(); //Retrocede un paso
		 }
		 for (DecoratedElement<Aeropuerto> d : camino) {
			 System.out.println("  " + d.getElement().toString()); //Imprime cada aeropuerto del camino
		 }
		 System.out.println("Vuelos: " + (camino.size() - 1)); //Vuelos = aeropuertos - 1
	 }
	 
	 //Apartado b): camino con menos escalas usando BFS (recorrido en anchura con una cola)
	 public static void caminoMasCorto(Graph<DecoratedElement<Aeropuerto>, Interaction<Integer>> g,String origen, String destino) {
		 Vertex<DecoratedElement<Aeropuerto>> vOrigen = g.getVertex(origen);
		 Vertex<DecoratedElement<Aeropuerto>> vDestino = g.getVertex(destino);
		 
		 if (vOrigen == null || vDestino == null) {
			 System.out.println("Alguno de los codigos no existe");
			 return;
		 }
		 
		 reiniciar(g); //Limpia las marcas de busquedas anteriores
		 Queue<Vertex<DecoratedElement<Aeropuerto>>> cola = new LinkedList<Vertex<DecoratedElement<Aeropuerto>>>(); //Cola del BFS
		 vOrigen.getElement().setVisited(true); //Marca el origen como visitado
		 cola.add(vOrigen); //Y lo mete en la cola
		 boolean encontrado = false; //Pasa a true cuando llegamos al destino
		 
		 while (!cola.isEmpty() && !encontrado) { //Mientras haya aeropuertos por explorar y no hayamos llegado
			 Vertex<DecoratedElement<Aeropuerto>> v = cola.poll(); //Saca el primero de la cola
			 Iterator<Edge<Interaction<Integer>>> ie = g.incidentEdges(v); //Sus rutas
			 while (ie.hasNext() && !encontrado) {
				 Edge<Interaction<Integer>> e = ie.next(); //Siguiente ruta
				 Vertex<DecoratedElement<Aeropuerto>> w = g.opposite(v, e); //Aeropuerto del otro extremo de la ruta
				 DecoratedElement<Aeropuerto> dw = w.getElement();
				 if (!dw.getVisited()) { //Solo si no lo hemos visitado ya
					 dw.setVisited(true); //Lo marca
					 dw.setAnterior(v.getElement()); //Guarda desde donde hemos llegado, para reconstruir el camino
					 if (dw.getID().equals(destino)) { //Si es el destino, termina
						 encontrado = true;
					 }else {
						 cola.add(w); //Si no, lo mete en la cola para explorarlo despues
					 }
				 }
			 }
		 }
		 
		 if (encontrado) {
			 System.out.println("Camino con menos escalas:");
			 imprimirCamino(vDestino.getElement());
		 }else {
			 System.out.println("No hay ruta entre " + origen + " y " + destino);
		 }
	 }
	 
	 //Apartado c): itinerario con DFS (recorrido en profundidad)
	 //Desde cada aeropuerto va al vecino NO visitado cuya ruta tenga menos aerolineas
	 //Si se queda sin salida, vuelve atras (retrocede en la recursion) y prueba otro vecino
	 //Devuelve true si ha llegado al destino
	 public static boolean dfs(Graph<DecoratedElement<Aeropuerto>, Interaction<Integer>> g, Vertex<DecoratedElement<Aeropuerto>> v, String destino) {
		 v.getElement().setVisited(true); //Marca el aeropuerto actual como visitado
		 if (v.getElement().getID().equals(destino)) { //Si es el destino, hemos terminado
			 return true;
		 }
		 
		 boolean encontrado = false; //Pasa a true si algun vecino consigue llegar al destino
		 boolean sinSalida = false; //Pasa a true cuando ya no quedan vecinos sin visitar
		 while (!encontrado && !sinSalida) {
			 Vertex<DecoratedElement<Aeropuerto>> mejor = null; //Mejor vecino encontrado
			 int pesoMin = Integer.MAX_VALUE; //Menor peso encontrado
			 
			 Iterator<Edge<Interaction<Integer>>> ie = g.incidentEdges(v); //Rutas del aeropuerto actual
			 while (ie.hasNext()) {
				 Edge<Interaction<Integer>> e = ie.next();
				 Vertex<DecoratedElement<Aeropuerto>> w = g.opposite(v, e); //Vecino
				 int peso = e.getElement().getElement(); //Aerolineas de esa ruta
				 //Con < estricto, si hay empate se queda el primero encontrado, como pide el enunciado
				 if (!w.getElement().getVisited() && peso < pesoMin) {
					 pesoMin = peso;
					 mejor = w;
				 }
			 }
			 
			 if (mejor == null) { //Ningun vecino libre: callejon sin salida
				 sinSalida = true;
			 }else {
				 mejor.getElement().setAnterior(v.getElement()); //Guarda desde donde llegamos
				 encontrado = dfs(g, mejor, destino); //Llamada recursiva al vecino elegido
			 }
		 }
		 return encontrado;
	 }
	 
	 //Prepara y lanza el DFS, e imprime el itinerario
	 public static void itinerario(Graph<DecoratedElement<Aeropuerto>, Interaction<Integer>> g, String origen, String destino) {
		 Vertex<DecoratedElement<Aeropuerto>> vOrigen = g.getVertex(origen);
		 Vertex<DecoratedElement<Aeropuerto>> vDestino = g.getVertex(destino);
		 
		 if (vOrigen == null || vDestino == null) {
			 System.out.println("Alguno de los codigos no existe");
			 return;
		 }
		 
		 reiniciar(g); //Limpia las marcas de la busqueda anterior
		 if (dfs(g, vOrigen, destino)) {
			 System.out.println("Itinerario por rutas de menor densidad:");
			 imprimirCamino(vDestino.getElement());
		 }else {
			 System.out.println("No hay itinerario entre " + origen + " y " + destino);
		 }
	 }
	 
	 public static void main (String[] args) {
		 Graph<DecoratedElement<Aeropuerto>, Interaction<Integer>> g = new TreeMapGraph<DecoratedElement<Aeropuerto>, Interaction<Integer>>();
		 
		 leerAeropuertos("practicaGrafo/openflights_aeropuertos.csv", g);
		 leerRutas("practicaGrafo/openflights_rutas.csv", g); 
		 
		 System.out.println("Aeropuertos: " + g.getN());
		 System.out.println("Rutas: " + g.getM()); 
		 
		 estadisticas(g); 
		 
		 //Pide origen y destino por teclado y repite mientras el usuario diga que si
		 Scanner teclado = new Scanner(System.in);
		 String seguir = "s";
		 while (seguir.equalsIgnoreCase("s")) {
			 System.out.print("\nAeropuerto origen (IATA): ");
			 String origen = teclado.nextLine().trim().toUpperCase(); //Quita espacios y pasa a mayusculas
			 System.out.print("Aeropuerto destino (IATA): ");
			 String destino = teclado.nextLine().trim().toUpperCase();
			 
			 System.out.println();
			 caminoMasCorto(g, origen, destino); //Apartado b)
			 System.out.println();
			 itinerario(g, origen, destino); //Apartado c)
			 
			 System.out.print("\n¿Otra busqueda? (s/n): ");
			 seguir = teclado.nextLine().trim();
		 }
		 teclado.close();
	 }
}
