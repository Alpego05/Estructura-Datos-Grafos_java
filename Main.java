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

//Lo dividiremos en dos mitades: primero aeropuertos (puntos)
//Donde la idea es crear un grafo vacio, leer el fichero de aeropuertos y
//por cada linea, metemos un vertice y por ultimo imprimimos cuantos vertices hay
//Que por los CVS tendria que salir 3257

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



	//Recibe la ruta del CSV (nombre) y el grafo ya creado (g) para meter los vertices
	 public static void leerAeropuertos (String nombre, Graph<DecoratedElement<Aeropuerto>, Interaction<Integer>> g ){
		 try {
			 Scanner f = new Scanner(new File(nombre)); //Abre el fichero para leerlo
			 f.nextLine(); //Lee y descarta la primera linea (la cabecera) iata,nombre,ciudad,pais
			 while (f.hasNextLine()) { //Bucle que se repite mientras quede alguna linea por leer
				  String[] p = partirLinea(f.nextLine()); //Lee una linea y la corta por las comas en un array p p0: codigo p1: nombre...
				 Aeropuerto a = new Aeropuerto(p[0], p[1], p[2], p[3]); //Crea el objeto con los 4 campos necesarios
				 g.insertVertex(new DecoratedElement<Aeropuerto>(a, p[0])); //Envuelve el aeropuerto en su DecoratedElement usando p0 como ID 
				 //y se inserta en el vertice del grafo 
			 }
			 f.close(); 
		 }catch (FileNotFoundException e) {
			 System.out.println("Fichero no encontrado");
		 }
	 }
	 
	 //Metodo para añadir aristas al grafo g
	 public static void leerRutas(String nombre, Graph<DecoratedElement<Aeropuerto>, Interaction<Integer>> g) {
		 try {
		      Scanner f = new Scanner(new File(nombre)); //Abre el fichero de rutas y lo lee linea a linea
		      f.nextLine(); //Lee y descarta la primera linea
		      int n = 0; //Contador para ID numerico de cada arista (Interaction)
		     //Lee una linea dle CSV de rutas, busca en g los dos vertices y crea la arista con new Interaction<Integer>(n, peso)
		      //Despues llama a g.insertEdge(), que añade esa arista a g
		      while (f.hasNextLine()) { //Bucle que recorre todas las lineas restantes del fichero 
		    	  n++; //Suma 1 al contador
		    	  String[] p = f.nextLine().split(","); //Divede la linea por comas en un array
		    	  int peso = Integer.parseInt(p[2]); //Convierte el texto del numero de aerolineas a un entero int
		    	  Vertex<DecoratedElement<Aeropuerto>> v1 = g.getVertex(p[0]); //Busca en el grafo el aeropuerto de origen
		    	  Vertex<DecoratedElement<Aeropuerto>> v2 = g.getVertex(p[1]); //Busca en el grafo el aeropuerto de destino
		    	  if (v1 != null && v2 != null) {
		    		  g.insertEdge(v1, v2, new Interaction<Integer>(n, peso));
		    	  }
		      }
		      f.close();
		      }catch (FileNotFoundException e) {
		    	  System.out.println("Fichero no encontrado");
		      }
	 }
	 
	//Para calcular el hub y el mas aislado
	//Vecinos: cuantas rutas tiene, quien tenga mas es el hub
	//Trafico: la suma de los pesos de sus rutas, quien tenga menos es el mas aislado
	 
	 //Recibe g que es el grafo con aeropuertos decorados en los vertices y trafico en las aristas
	 public static void estadisticas(Graph<DecoratedElement<Aeropuerto>, Interaction<Integer>> g) {
		 //Necesitamos 
		 int maxVecinos = -1; //Inicio bajo para que el primero aunque tenga 0 entre
		 int minTrafico = Integer.MAX_VALUE; //Tope alto para que el primero marque el minimo
		 List<String> hubs = new ArrayList<String>(); //Lista hubs
		 List<String> aislados = new ArrayList<String>(); //Lista aislados
		 
		 //Prepara el recorrido de aeropuertos
		 Iterator<Vertex<DecoratedElement<Aeropuerto>>> it = g.getVertices();
		 while (it.hasNext()) { //Sigue mientras quede algun aeropuerto
			 Vertex<DecoratedElement<Aeropuerto>> v = it.next(); //Coge el siguiente aeropuerto
			 int vecinos = 0; //Rutas de este aeropuerto desde 0
			 int trafico = 0; //Trafico de este aeropuerto desde 0
		
			 Iterator<Edge<Interaction<Integer>>> ie = g.incidentEdges(v); //Saca las rutas pegadas a ese aeropuerto
			 while (ie.hasNext()) { //Mientras quede alguna ruta sin contar
				 Edge<Interaction<Integer>> e = ie.next(); //Coge la siguiente ruta
				 vecinos++; //Suma 1 conexion directa
				 
				 //Se llama dos veces al mismo metodo porque tiene 2 capas
				 //Primero la arista 
				 //Y despues la Interaction que es donde se guarda el dato de la ruta 
				 trafico += e.getElement().getElement(); //Suma el trafico de esa ruta
			 }
			 //Vertice del aeropuerto actual, primero saca el DecoratedElement, luego el objeto Aeropuerto y lo pasa a texto
			 String nombre = v.getElement().getElement().toString();
			 
			 //Hubs: aeropuertos con mas conexiones
			 if (vecinos > maxVecinos) { //Si tiene mas conexiones que al maximo actual
				 maxVecinos = vecinos; //Actualiza el maximo de conexiones
				 hubs.clear(); //Vacia la lista de hubs anterioes
			     hubs.add(nombre); //Añade este aeropuerto como nuevo hub
				 
			     //Si empana con el maximo de conexiones
				}else if (vecinos == maxVecinos) {
					hubs.add(nombre); //Lo añade a la lista de hubs sin borrar lo demas
				}
			 
			 //Si este aeropuerto tiene menos trafico que el min actual
			 if (trafico < minTrafico) { 
				 minTrafico = trafico; //Actualiza el min de trafico
			        aislados.clear(); //Vacia la lista de aislados anteriores
			        aislados.add(nombre); //Añade este aeropuerto como nuevo aislado
			        
			        //Si empata con el minimo de trafico
			 }else if (trafico == minTrafico) {
				 //Lo añade a la lista de aislados sin borrar lo demas 
				 aislados.add(nombre);
			 }
		 }
		 
		 System.out.println("\nHub principal (" + maxVecinos + " destinos directos):"); //Cabecera
		 System.out.println("  " + hubs); //Muestra la lista entera de hubs
		 System.out.println("Más aislado (tráfico total " + minTrafico + "):"); //Cabecera
		 System.out.println("  " + aislados);  //Muestra la lista entera de aislados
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

	 
	 //Define el metodo que recibe el grafo g, el codigo del aeropuerto ded salida (origen) y el de llegada (destino)
	 public static void caminoMasCorto(Graph<DecoratedElement<Aeropuerto>, Interaction<Integer>> g,String origen, String destino) {
		 //Busca en el grafo el vertice correspondiente al aeropuerto origen
		 Vertex<DecoratedElement<Aeropuerto>> vOrigen = g.getVertex(origen);
		 
		 //Busca en el grafo el vertice que corresponde al aeropuerto destino
		 Vertex<DecoratedElement<Aeropuerto>> vDestino = g.getVertex(destino);
		 
		 //Comprueba si alguno de los dos códigos no existe en el grafo
		 if (vOrigen == null || vDestino == null) {
			 System.out.println("Alguno de los codigos no existe");
			 return;
		 }
			 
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
	 
	 //NUEVO. Prepara y lanza el DFS, e imprime el itinerario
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
		 
		 leerAeropuertos("src/practicaGrafo/openflights_aeropuertos.csv", g);
		 leerRutas("src/practicaGrafo/openflights_rutas.csv", g); 
		 
		 System.out.println("Aeropuertos: " + g.getN());
		 System.out.println("Rutas: " + g.getM()); 
		 
		 estadisticas(g); 
		 
		 //NUEVO: Pide origen y destino por teclado y repite mientras el usuario diga que si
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
