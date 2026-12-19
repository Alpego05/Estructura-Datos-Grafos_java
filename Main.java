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
	//Recibe la ruta del CSV (nombre) y el grafo ya creado (g) para meter los vertices
	 public static void leerAeropuertos (String nombre, Graph<DecoratedElement<Aeropuerto>, Interaction<Integer>> g ){
		 try {
			 Scanner f = new Scanner(new File(nombre)); //Abre el fichero para leerlo
			 f.nextLine(); //Lee y descarta la primera linea (la cabecera) iata,nombre,ciudad,pais
			 while (f.hasNextLine()) { //Bucle que se repite mientras quede alguna linea por leer
				 String[] p = f.nextLine().split(","); //Lee una linea y la corta por las comas en un array p p0: codigo p1: nombre...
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
		    	  g.insertEdge(v1, v2, new Interaction<Integer>(n, peso));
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
	 }
	  
		 
	
	 
	 public static void main (String[] args) {
		 //CREACION DEL GRAFO, indicando que vertices son DecoratedElement<Aeropuerto> y las aristas son Interaction<Integer>
		 Graph<DecoratedElement<Aeropuerto>, Interaction<Integer>> g = new TreeMapGraph<DecoratedElement<Aeropuerto>, Interaction<Integer>>();
		 
		 leerAeropuertos("src/practicaGrafo/openflights_aeropuertos.csv", g);//Rellena el grafo con todos los aeropuertos del CSV
		 leerRutas("src/practicaGrafo/openflights_rutas.csv", g); //Rellena el grafo con las rutas 
		 
		 System.out.println("Aeropuertos: " + g.getN());
		 System.out.println("Rutas: " + g.getM()); 
		 
		 estadisticas(g); //Llama al metodo pasando por el grafo ya cargado
	 }
}
