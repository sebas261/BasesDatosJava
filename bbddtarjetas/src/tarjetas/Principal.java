package tarjetas;

import java.io.*;
import java.nio.charset.Charset;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.sql.*;

import bbdd.*;
import modelos.*;

public class Principal {

	/**
	 * @param args
	 */
	public static void main(String[] args) {

		Scanner sLeer = new Scanner(System.in);
		int opc = 0;
		Statement s;
		BD_Tarjetas bd = new BD_Tarjetas("mysql-properties.xml");

		do {
			System.out.println("\n\nGESTI�N TARJETAS");
			System.out.println("***************");
			System.out.println("0.Alta movimiento\n1.alta tarjeta(credito)\n2.alta tarjeta(debito)"
					+ "\n3.Sacar dinero(debito)\n4.Sacar dinero(credito)\n5.Ver movimientos"
					+ "\n6.Informacion de cuenta\n7.Cargar datos");

			System.out.print("\tTeclea opci�n: ");
			try {
				opc = sLeer.nextInt();
			}

			catch (InputMismatchException e) {
				System.out.println("Debes introducir n�mero 1-5");
				opc = 0;
			}

			sLeer.nextLine();
			switch (opc) {
			case 0:
				System.out.println("\n\nALTA MOVIMIENTO");
				System.out.println("Anota número de tarjeta:");
				int numTarjeta = sLeer.nextInt();
				System.out.println("Anota importe del movimiento:");
				double importe = sLeer.nextDouble();

				Movimiento m = new Movimiento(numTarjeta, importe);
				try {
					int filas = bd.añadir_Movimiento(m);
					if (filas == 0)
						System.out.println("No se ha dado de alta el movimiento. Avise a sistemas");
					else
						System.out.println("Moviento dado de alta");
				} catch (ErrorBaseDatos e) {
					// TODO Auto-generated catch block
					System.out.println(e.getMessage() + " Avise a sistemas");
				}

				break;
			case 1:
				boolean num = false;
				System.out.println("DNI");
				String dni = sLeer.nextLine();
				LinkedList<Cuentas> cuen;
				try {
					cuen = bd.verCuentas(dni);
					for (int i = 0; i < cuen.size(); i++) {
						System.out.println(cuen.get(i).toString());
					}
					System.out.println("escribe el numero de cuenta que quieres");
					int cuenta = sLeer.nextInt();
					for (int i = 0; i < cuen.size(); i++) {
						if (cuen.get(i).getNumero() == cuenta) {
							num = true;
							break;
						}
					}
					if (!num) {
						System.out.println("no existe esa cuenta");
					} else {
						System.out.println("numero de la tarjeta");
						int tar = sLeer.nextInt();
						System.out.println("Titular");
						String titular = sLeer.nextLine();
						System.out.println("limite");
						int limite = sLeer.nextInt();
						System.out.println("Clave(4 digitos maximo)");
						String clave = sLeer.nextLine();

						Tarjeta t = new Tarjeta(tar, cuenta, titular, limite, clave);
						try {
							int filas = bd.añadir_Tarjeta_credito(t);
							if (filas == 0)
								System.out.println("No se ha dado de alta la tarjeta");
							else
								System.out.println("Tarjeta dada de alta");
						} catch (ErrorBaseDatos e) {
							// TODO Auto-generated catch block
							System.out.println(e.getMessage() + " Avise a sistemas");
						}
					}
				} catch (ErrorBaseDatos e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}

				break;
			case 2:
				boolean conto = false;
				System.out.println("escribe el numero de cuenta que quieres");
				int cuenta = sLeer.nextInt();
				try {
					conto = bd.verCuentas2(cuenta);
					if (!conto) {
						System.out.println("no se encuentra la cuenta");
						break;
					} else {
						System.out.println("Titular");
						String titular = sLeer.nextLine();
						System.out.println("Clave(4 digitos maximo)");
						String clave = sLeer.nextLine();
						try {
							int filas = bd.añadir_Tarjeta_debito(cuenta, titular, clave);
							if (filas == 0)
								System.out.println("No se ha dado de alta la tarjeta");
							else
								System.out.println("Tarjeta dada de alta");
						} catch (ErrorBaseDatos e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}
						break;
					}
				} catch (ErrorBaseDatos e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
					break;
				}
			case 3:
				System.out.println("dime el numero de la tarjeta");
				int tarjeta = sLeer.nextInt();
				System.out.println("su contraseña");
				String clave = sLeer.nextLine();
				System.out.println("que cantidad quieres sacar?");
				double dinero = sLeer.nextDouble();
				try {
					String confirma = bd.Sacar_dinero_debito(clave, tarjeta, dinero);
					System.out.println(confirma);
				} catch (ErrorBaseDatos e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				break;

			case 4:
				System.out.println("dime el numero de la tarjeta");
				tarjeta = sLeer.nextInt();
				System.out.println("su contraseña");
				clave = sLeer.nextLine();
				System.out.println("que cantidad quieres sacar?");
				dinero = sLeer.nextDouble();
				try {
					String confirma = bd.Sacar_dinero_credito(clave, tarjeta, dinero);
					System.out.println(confirma);
				} catch (ErrorBaseDatos e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				break;
			case 5:
				System.out.println("dime el numero de la tarjeta");
				tarjeta = sLeer.nextInt();
				try {
					LinkedList<Movimiento> mov = bd.verMovimientos(tarjeta);
					for (int i = 0; i < mov.size(); i++) {
						System.out.println(mov.get(i).toString());
					}
					System.out.println("quieres que todos los movimientos se te carguen a la cuenta?(s/n)");
					char aceptar=sLeer.nextLine().charAt(0);
					switch(aceptar) {
					case 's':
						try {
							int filas=bd.CargarTarjeta(tarjeta);
							if (filas == 0)
								System.out.println("No se encontraron movimientos");
							else
								System.out.println("cargo de tarjeta realizado");
						} catch (ErrorBaseDatos e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}
						break;
					case 'n':
						System.out.println("seguiras deviendo dinero");
						break;
					}
				} catch (ErrorBaseDatos e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				break;
			case 6:
				System.out.println("nombre del titular");
				String nombre=sLeer.nextLine();
				try {
					LinkedList<Tarjeta> tar = bd.TitularTarjetas(nombre);
					for (int i = 0; i < tar.size(); i++) {
						System.out.println(tar.get(i).toString());
						String cuent=bd.TarjetasCuenta(tar.get(i).getNumero());
						System.out.println(cuent);
					}
					break;
				} catch (ErrorBaseDatos e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				break;
			case 7:
				Charset charset = Charset.forName("UTF-8");
				System.out.println("dime la ruta del archivo");
				String ruta=sLeer.nextLine();
				Path locat=Paths.get(ruta);
				BufferedReader reader = null;
				BufferedWriter writer = null;
				try {
					DirectoryStream<Path> stream = Files.newDirectoryStream(locat);
					for(Path path : stream) {
						if(!Files.isDirectory(path)){
							if(path.getFileName().toString().equalsIgnoreCase("movimientos.txt")) {
								reader=Files.newBufferedReader(path,charset);
								String line=null;
								while((line=reader.readLine())!=null) {
									if(line.isEmpty()) {
										
									}
									else {
										String datos[]=line.split(",");
										try {
											
										}catch(NumberFormatException e) {
											System.out.println("compruebe que no haya puesto caracteres en valores numericos");
										}catch(IllegalFormatException e) {
											System.out.println("formato incorrecto");
										}catch(DateTimeParseException e) {
											System.out.println("formato de fecha incorrecto");
										}
										
									}
								}
							}
						}
					}
				}catch(IOException e) {
					System.err.println("Error permisos "+locat);
				}
				break;
			default:
				System.out.println("Opción incorrecta");
			}

		} while (opc != 11);

	}

}
