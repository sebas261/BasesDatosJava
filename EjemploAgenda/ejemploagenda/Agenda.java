/*
 * agenda: Programa principal.
 */

package ejemploagenda;

import java.io.*;
import java.sql.SQLException;
import java.util.*;

import bbdd.BD_Conector;
import modelos.Contacto;
import bbdd.*;

public class Agenda {

	public static void main(String[] args) throws IOException, SQLException {

		Scanner sc = new Scanner(System.in);
		int opc = 0;
		String nombre = "", telefono = "", apellidos = "";
		Contacto ct;
		BD_Agenda bd = new BD_Agenda("agenda");

		do {
			System.out.println(
					"\n1.Nuevo Contacto\n2.Borrar Contacto\n3.Consultar teléfono\n4.Mostrar contactos\n5.Modificar\n6.Consultar nombre\n7.salir");
		
				opc = sc.nextInt();
			
			switch (opc) {
			case 1:
				sc.nextLine();//Limpiando buffer
				System.out.println("Introduce nombre");
				nombre = sc.nextLine();
				System.out.println("Introduce apellidos");
				apellidos = sc.nextLine();
				System.out.println("Introduce telefono");
				telefono = sc.nextLine();
				ct = new Contacto(nombre, apellidos, telefono);
				if (bd.añadir(ct))
					System.out.println("A�adido");
				else
					System.out.println("No se ha podido añadir");
				break;
				
			case 2:
				sc.nextLine(); //Limpiando buffer
				System.out.println("Introduce nombre");
				nombre = sc.nextLine();
				System.out.println("Introduce apellidos");
				apellidos = sc.nextLine();
				System.out.println("Introduce telefono");
				telefono = sc.nextLine();
				ct = new Contacto(nombre, apellidos, telefono);
				int filas = bd.borrar(ct);
				switch (filas) {
				case 0:
					System.out.println("No es contacto");
					break;
				case 1:
					System.out.println("Contacto elimindado");
					break;
				default:
					System.out.println("En este momento no podemos eliminar. Int�ntalo m�s tarde");
				}

				break;
			case 3:
				sc.nextLine(); //Limpiando buffer
				System.out.println("Introduce nombre");
				nombre = sc.nextLine();
				System.out.println("Introduce apellidos");
				apellidos = sc.nextLine();
				ct = new Contacto(nombre, apellidos);
				telefono = bd.buscarTelefono(ct);
				if (telefono == null)
					System.out.println("Por motivos t�cnicos no podemos obtener la información en este momento");
				else if (telefono.equals(""))
					System.out.println("No es contacto");
				else
					System.out.println("Su tel�fono es: " + telefono);
				break;
			case 4:
				ArrayList<Contacto> v = bd.mostrarContactos();
				for (int i = 0; i < v.size(); i++)
					System.out.println(v.get(i));
				break;
			case 5:
				sc.nextLine();
				System.out.println("Dime el telefono");
				String tel=sc.nextLine();
				System.out.println("Introduce nuevo nombre");
				String nom=sc.nextLine();
				System.out.println("nuevo apellido");
				String ape=sc.nextLine();
				ct=new Contacto(nom,ape,tel);
				filas = bd.modificar(ct);
				switch (filas) {
				case 0:
					System.out.println("No es contacto");
					break;
				case 1:
					System.out.println("Contacto modificado");
					break;
				default:
					System.out.println("En este momento no podemos modificar. Int�ntalo m�s tarde");
				}
			
			break;
			case 6:
				sc.nextLine(); //Limpiando buffer
				System.out.println("Introduce telefono");
				tel = sc.nextLine();
				
				nombre = bd.buscarNombre(tel);
				if (nombre == null)
					System.out.println("Por motivos t�cnicos no podemos obtener la información en este momento");
				else if (nombre.equals(""))
					System.out.println("No es contacto");
				else
					System.out.println("Su nombre es: " + nombre);
				break;
			case 7:
				sc.nextLine(); //Limpiando buffer
				System.out.println("Introduce telefono");
				tel = sc.nextLine();
				Contacto con;
				con= bd.buscarNombre1(tel);
				if (nombre == null)
					System.out.println("Por motivos t�cnicos no podemos obtener la información en este momento");
				else if (con.equals(null))
					System.out.println("No es contacto");
				else
					System.out.println("Su nombre es: " +con.toString());
				break;
			}
		} while (opc != 8);

	}

}
