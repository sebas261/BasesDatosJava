package bbdd;

import java.sql.*;

import java.text.SimpleDateFormat;
import java.util.*;

import modelos.Cuentas;
import modelos.Movimiento;
import modelos.Tarjeta;
import java.time.*;

import tarjetas.*;

public class BD_Tarjetas extends BD_Conector {

	private static Statement s; /* Se usa en todas las instrucciones que vaya a ejecutar en la BBDD */
	private static ResultSet reg; /* sólo en los select */

	public BD_Tarjetas(String file) {
		super(file);
	}

	public int añadir_Movimiento(Movimiento m) throws ErrorBaseDatos {
		String cadenaSQL = "INSERT INTO movimientos (tarjeta,cargado,importe,fecha) VALUES (" + m.getNumtarjeta() + ","
				+ m.isCargado() + "," + m.getImporte() + ",'" + m.getFecha() + "')";

		try {
			this.abrir();
			s = c.createStatement();
			int filas = s.executeUpdate(cadenaSQL);
			s.close();
			this.cerrar();
			return filas;
		} catch (SQLException e) {
			this.cerrar();
			throw new ErrorBaseDatos("No se puede realizar el alta movimiento");
		}
	}

	public LinkedList<Cuentas> verCuentas(String dni) throws ErrorBaseDatos {

		String cadenaSQL = "SELECT * FROM cuentas WHERE titular1='" + dni + "' OR titular2='" + dni + "' OR titular3='"
				+ dni + "'";
		LinkedList<Cuentas> cuen = null;
		try {
			this.abrir();
			s = c.createStatement();
			reg = s.executeQuery(cadenaSQL);
			while (reg.next()) {
				// La fecha que se extrae de la bbdd es sql.Date, hay que transformarla a
				// LocalDate
				// java.sql.Date f=reg.getDate("fechaMatricula");
				// LocalDate fBuena=f.toLocalDate();
				// listaCursos.add(new
				// Alumno(reg.getString("dni"),reg.getString("nombre"),reg.getString("curso"),reg.getInt("matricula"),reg.getString("telefono"),fBuena));
				cuen.add(new Cuentas(reg.getInt("número"), reg.getDouble("saldo"), reg.getDate("fecha").toLocalDate()));

			}
			s.close();
			this.cerrar();
			return cuen;
		} catch (SQLException e) {
			this.cerrar();
			throw new ErrorBaseDatos("no se encuentra las cuentas");
		}
	}

	public LinkedList<Movimiento> verMovimientos(int numero) throws ErrorBaseDatos {

		String cadenaSQL = "SELECT * FROM movimientos WHERE cargado=0 AND tarjeta=" + numero;
		LinkedList<Movimiento> mov = null;
		try {
			this.abrir();
			s = c.createStatement();
			reg = s.executeQuery(cadenaSQL);
			while (reg.next()) {
				// La fecha que se extrae de la bbdd es sql.Date, hay que transformarla a
				// LocalDate
				// java.sql.Date f=reg.getDate("fechaMatricula");
				// LocalDate fBuena=f.toLocalDate();
				// listaCursos.add(new
				// Alumno(reg.getString("dni"),reg.getString("nombre"),reg.getString("curso"),reg.getInt("matricula"),reg.getString("telefono"),fBuena));
				mov.add(new Movimiento(reg.getInt("numero"), reg.getInt("tarjeta"), reg.getInt("cargado"),
						reg.getDouble("importe"), reg.getDate("fecha").toLocalDate()));

			}
			s.close();
			this.cerrar();
			return mov;
		} catch (SQLException e) {
			this.cerrar();
			throw new ErrorBaseDatos("no se encuentra las cuentas");
		}
	}

	public boolean verCuentas2(int numero) throws ErrorBaseDatos {

		String cadenaSQL = "SELECT * FROM cuentas WHERE número=" + numero;

		try {
			this.abrir();
			s = c.createStatement();
			reg = s.executeQuery(cadenaSQL);
			if (reg.next()) {
				// La fecha que se extrae de la bbdd es sql.Date, hay que transformarla a
				// LocalDate
				// java.sql.Date f=reg.getDate("fechaMatricula");
				// LocalDate fBuena=f.toLocalDate();
				// listaCursos.add(new
				// Alumno(reg.getString("dni"),reg.getString("nombre"),reg.getString("curso"),reg.getInt("matricula"),reg.getString("telefono"),fBuena));
				return true;

			}
			s.close();
			this.cerrar();
			return false;
		} catch (SQLException e) {
			this.cerrar();
			throw new ErrorBaseDatos("no se encuentra las cuentas");
		}
	}

	public int añadir_Tarjeta_credito(Tarjeta t) throws ErrorBaseDatos {

		String cadenaSQL = "INSERT INTO tarjetas VALUES (" + t.getNumero() + "," + t.getCuenta() + ",'" + t.getTitular()
				+ "'," + t.getLimite() + ",'C','" + LocalDate.now().plusYears(1) + "','" + t.getClave() + "'," + false
				+ ")";

		try {
			this.abrir();
			s = c.createStatement();
			int filas = s.executeUpdate(cadenaSQL);
			s.close();
			this.cerrar();
			return filas;
		} catch (SQLException e) {
			this.cerrar();
			throw new ErrorBaseDatos("No se pudo hacer la tarjeta");
		}
	}

	public int añadir_Tarjeta_debito(int cuenta, String titular, String clave) throws ErrorBaseDatos {
		int numero = 0;
		String cadenaSQL1 = "SELECT MAX(numero) FROM tarjetas";
		try {
			this.abrir();
			s = c.createStatement();
			reg = s.executeQuery(cadenaSQL1);
			if (reg.next()) {
				numero = reg.getInt("numero");
			}
			s.close();
			this.cerrar();

			String cadenaSQL2 = "SELECT cuenta FROM cuentas";
			this.abrir();
			s = c.createStatement();
			reg = s.executeQuery(cadenaSQL2);
			while (reg.next()) {
				if (reg.getInt("cuenta") == cuenta) {
					String cadenaSQL = "INSERT INTO tarjetas VALUES (" + numero + 1 + "," + cuenta + ",'" + titular
							+ "'," + 0 + ",'D','" + LocalDate.now().plusWeeks(6) + "','" + clave + "'," + false + ")";

					this.abrir();
					s = c.createStatement();
					int filas = s.executeUpdate(cadenaSQL);
					s.close();
					this.cerrar();
					return filas;
				}
			}
			return 0;
		} catch (SQLException e) {
			this.cerrar();
			throw new ErrorBaseDatos("No se pudo hacer la tarjeta");
		}
	}

	public String Sacar_dinero_debito(String clave, int tarjeta, double dinero) throws ErrorBaseDatos {
		int numero = 0;
		double saldo = 0;

		String cadenaSaldo = "SELECT saldo FROM cuentas WHERE numero=(SELECT cuenta FROM tarjetas WHERE numero="
				+ tarjeta + ")";
		try {
			this.abrir();
			s = c.createStatement();
			reg = s.executeQuery(cadenaSaldo);
			if (reg.next()) {
				saldo = reg.getDouble("saldo");
			}
			s.close();
			this.cerrar();
		} catch (SQLException e) {
			this.cerrar();
			throw new ErrorBaseDatos("No se encontro la cuenta asociada");
		}
		String cadenaSQL = "SELECT * FROM tarjetas WHERE numero=" + tarjeta + " AND clave='" + clave + "'";
		try {
			this.abrir();
			s = c.createStatement();
			reg = s.executeQuery(cadenaSQL);
			if (reg.next()) {
				if (reg.getString("tipo").equals("D") && reg.getInt("bloqueada") == 0 && (saldo - dinero) > 0) {

					if ((saldo - dinero) > 0) {
						String cadenaSQL2 = "UPDATE cuentas SET saldo=saldo-" + dinero
								+ " WHERE numero=(SELECT cuenta FROM tarjetas WHERE número=" + tarjeta + ")";
						try {
							this.abrir();
							s = c.createStatement();
							int filas = s.executeUpdate(cadenaSQL2);
							s.close();
							this.cerrar();
							if (filas == 0) {
								return "no se hizo el retiro";
							} else {
								return "retiro realizado";
							}
						} catch (SQLException e) {
							this.cerrar();
							throw new ErrorBaseDatos("No se pudo hacer la tarjeta");
						}
					} else {
						return "saldo insuficiente";
					}
				}
			}
			s.close();
			this.cerrar();
			return "no se pudo hacer el retiro";
		} catch (SQLException e) {
			this.cerrar();
			throw new ErrorBaseDatos("no se encuentra las cuentas");
		}
	}

	public String Sacar_dinero_credito(String clave, int tarjeta, double dinero) throws ErrorBaseDatos {
		int numero = 0;
		String cadenaMov = "SELECT MAX(numero) FROM movimientos";
		try {
			this.abrir();
			s = c.createStatement();
			reg = s.executeQuery(cadenaMov);
			if (reg.next()) {
				numero = reg.getInt("numero");
			}
			s.close();
			this.cerrar();

			String cadenaSQL = "SELECT * FROM tarjetas WHERE numero=" + tarjeta + " AND clave='" + clave + "'";

			this.abrir();
			s = c.createStatement();
			reg = s.executeQuery(cadenaSQL);
			if (reg.next()) {
				if (reg.getString("tipo").equals("C") && reg.getInt("bloqueada") == 0
						&& reg.getInt("limite") > dinero) {
					String cadenaSQL2 = "INSERT INTO movimientos VALUES(" + numero + 1 + "," + tarjeta + "," + 0 + ","
							+ dinero + ",'" + LocalDate.now() + "')";
					try {
						this.abrir();
						s = c.createStatement();
						int filas = s.executeUpdate(cadenaSQL2);
						s.close();
						this.cerrar();
						if (filas == 0) {
							return "no se hizo el retiro";
						} else {
							return "retiro realizado";
						}
					} catch (SQLException e) {
						this.cerrar();
						throw new ErrorBaseDatos("No se pudo hacer la tarjeta");
					}
				}
			}
			s.close();
			this.cerrar();
			return "no se pudo hacer el retiro";
		} catch (SQLException e) {
			this.cerrar();
			throw new ErrorBaseDatos("no se encuentra las cuentas");
		}
	}

	public int CargarTarjeta(int tarjeta) throws ErrorBaseDatos {
		String cadenaCarga = "UPDATE movimientos SET cargado=1 WHERE tarjeta=" + tarjeta;
		try {
			this.abrir();
			s = c.createStatement();
			int filas = s.executeUpdate(cadenaCarga);
			s.close();
			this.cerrar();
			return filas;
		} catch (SQLException e) {
			this.cerrar();
			throw new ErrorBaseDatos("No se encuentran los movimientos");
		}

	}

	public LinkedList<Tarjeta> TitularTarjetas(String titular) throws ErrorBaseDatos {

		String cadenaSQL = "SELECT * FROM tarjetas WHERE titular='" + titular + "' AND caducidad>SYSDATE";
		LinkedList<Tarjeta> tar = null;
		try {
			this.abrir();
			s = c.createStatement();
			reg = s.executeQuery(cadenaSQL);
			while (reg.next()) {
				// La fecha que se extrae de la bbdd es sql.Date, hay que transformarla a
				// LocalDate
				// java.sql.Date f=reg.getDate("fechaMatricula");
				// LocalDate fBuena=f.toLocalDate();
				// listaCursos.add(new
				// Alumno(reg.getString("dni"),reg.getString("nombre"),reg.getString("curso"),reg.getInt("matricula"),reg.getString("telefono"),fBuena));
				tar.add(new Tarjeta(reg.getInt("numero"), reg.getInt("cuenta"), reg.getString("titular"),
						reg.getDouble("limite"), reg.getString("tipo"), reg.getDate("caducidad").toLocalDate(),
						reg.getString("clave"), reg.getInt("bloqueada")));

			}
			s.close();
			this.cerrar();
			return tar;
		} catch (SQLException e) {
			this.cerrar();
			throw new ErrorBaseDatos("no se encuentra las cuentas");
		}
	}

	public String TarjetasCuenta(int cuenta) throws ErrorBaseDatos {

		String cadenaSQL = "SELECT * FROM cuentas WHERE número=" + cuenta;
		String tar = null;
		try {
			this.abrir();
			s = c.createStatement();
			reg = s.executeQuery(cadenaSQL);
			if (reg.next()) {
				// La fecha que se extrae de la bbdd es sql.Date, hay que transformarla a
				// LocalDate
				// java.sql.Date f=reg.getDate("fechaMatricula");
				// LocalDate fBuena=f.toLocalDate();
				// listaCursos.add(new
				// Alumno(reg.getString("dni"),reg.getString("nombre"),reg.getString("curso"),reg.getInt("matricula"),reg.getString("telefono"),fBuena));
				tar = reg.getInt("número") + ", " + reg.getString("titular1") + ", " + reg.getString("titular2") + ", "
						+ reg.getString("titular3") + ", " + reg.getDouble("saldo") + ", "
						+ reg.getDate("fecha").toLocalDate();

			}
			s.close();
			this.cerrar();
			return tar;
		} catch (SQLException e) {
			this.cerrar();
			throw new ErrorBaseDatos("no se encuentra las cuentas");
		}
	}

	public int MovimientosArchivo(Movimiento m) throws ErrorBaseDatos {
		String cadenaSQL = "INSERT INTO movimientos VALUES (?,?,?,?,?)";

		try {
			PreparedStatement p = c.prepareStatement(cadenaSQL);
			this.abrir();
			p.setInt(1, m.getNumero());
			p.setInt(2, m.getNumtarjeta());
			p.setInt(3, m.getCargado());
			p.setDouble(4, m.getImporte());
			p.setDate(5, java.sql.Date.valueOf(m.getFecha()));

			int filas = p.executeUpdate();
			
			this.cerrar();
			return filas;
		} catch (SQLException e) {
			this.cerrar();
			throw new ErrorBaseDatos("No se puede realizar el alta movimiento");
		}
	}

	/*
	 * public int añadir_Alumno( Alumno al) throws ErrorBaseDatos{ String
	 * cadenaSQL="INSERT INTO alumnos VALUES('" + al.getNombre() + "','" +
	 * al.getDni()+"','"+ al.getTelenono() +"',"+ al.getMatricula()+",'"+
	 * al.getCurso()+"','"+al.getFechaMatricula()+"')";
	 * 
	 * try{ this.abrir(); s=c.createStatement(); int
	 * filas=s.executeUpdate(cadenaSQL); s.close(); this.cerrar(); return filas; }
	 * catch ( SQLException e){ this.cerrar(); throw new
	 * ErrorBaseDatos("No se puede realizar el alta"); } }
	 * 
	 * 
	 * public int añadir_Curso( Curso cur) throws ErrorBaseDatos{ String
	 * cadenaSQL="INSERT INTO cursos VALUES('" + cur.getCurso() + "','" +
	 * cur.getDescripcion()+"','"+cur.getAula()+"')";
	 * 
	 * try{ this.abrir(); s=c.createStatement(); int
	 * filas=s.executeUpdate(cadenaSQL); //Me va a devolver 0 ó 1 s.close();
	 * this.cerrar(); return filas; } catch ( SQLException e){ this.cerrar(); throw
	 * new ErrorBaseDatos("No se puede realizar el alta"); } }
	 * 
	 * public int borrar_Alumno(String dni) throws ErrorBaseDatos{ String
	 * cadenaSQL="DELETE from alumnos where dni='"+dni+"'"; try{ this.abrir();
	 * s=c.createStatement(); int filas=s.executeUpdate(cadenaSQL); //Me va a
	 * devolver 0 ó 1 s.close(); this.cerrar(); return filas; } catch ( SQLException
	 * e){ this.cerrar(); throw new ErrorBaseDatos("No se puede realizar el alta");
	 * } }
	 * 
	 * 
	 * public Alumno buscar_Alumno(String dni) throws ErrorBaseDatos{ String
	 * cadenaSQL="SELECT * from alumnos WHERE dni='"+dni+"'"; Alumno al=null; try{
	 * this.abrir(); s=c.createStatement(); reg=s.executeQuery(cadenaSQL); if (
	 * reg.next()){ // La fecha que se extrae de la bbdd es sql.Date, hay que
	 * transformarla a LocalDate //java.sql.Date f=reg.getDate("fechaMatricula");
	 * //LocalDate fBuena=f.toLocalDate(); //listaCursos.add(new
	 * Alumno(reg.getString("dni"),reg.getString("nombre"),reg.getString("curso"),
	 * reg.getInt("matricula"),reg.getString("telefono"),fBuena)); al=new
	 * Alumno(reg.getString("dni"),reg.getString("nombre"),reg.getString("curso"),
	 * reg.getInt("matricula"),reg.getString("telefono"),reg.getDate(
	 * "fechaMatricula").toLocalDate());
	 * 
	 * } s.close(); this.cerrar(); return al; } catch ( SQLException e){
	 * this.cerrar(); throw new ErrorBaseDatos("Listando alumnos curso"); }
	 * 
	 * }
	 * 
	 * 
	 * public ArrayList<Alumno> buscar_Alumno_Mat(int mat) throws ErrorBaseDatos{
	 * String cadenaSQL="SELECT * from alumnos WHERE matricula >"+ mat;
	 * ArrayList<Alumno> alumnos=new ArrayList<Alumno>(); try{ this.abrir();
	 * s=c.createStatement(); reg=s.executeQuery(cadenaSQL); while ( reg.next()){ //
	 * La fecha que se extrae de la bbdd es sql.Date, hay que transformarla a
	 * LocalDate //java.sql.Date f=reg.getDate("fechaMatricula"); //LocalDate
	 * fBuena=f.toLocalDate(); //listaCursos.add(new
	 * Alumno(reg.getString("dni"),reg.getString("nombre"),reg.getString("curso"),
	 * reg.getInt("matricula"),reg.getString("telefono"),fBuena)); alumnos.add(new
	 * Alumno(reg.getString("dni"),reg.getString("nombre"),reg.getString("curso"),
	 * reg.getInt("matricula"),reg.getString("telefono"),reg.getDate(
	 * "fechaMatricula").toLocalDate()));
	 * 
	 * } s.close(); this.cerrar(); return alumnos; } catch ( SQLException e){
	 * this.cerrar(); throw new
	 * ErrorBaseDatos("Listando alumnos por matrícula superior"); }
	 * 
	 * }
	 * 
	 * public ArrayList<Alumno> listadoAlumnosCurso(String curso) throws
	 * ErrorBaseDatos{ String
	 * cadenaSQL="SELECT * from alumnos WHERE curso='"+curso+"'"; ArrayList<Alumno>
	 * listaCursos=new ArrayList<Alumno>(); try{ this.abrir();
	 * s=c.createStatement(); reg=s.executeQuery(cadenaSQL); while ( reg.next()){ //
	 * La fecha que se extrae de la bbdd es sql.Date, hay que transformarla a
	 * LocalDate //java.sql.Date f=reg.getDate("fechaMatricula"); //LocalDate
	 * fBuena=f.toLocalDate(); //listaCursos.add(new
	 * Alumno(reg.getString("dni"),reg.getString("nombre"),reg.getString("curso"),
	 * reg.getInt("matricula"),reg.getString("telefono"),fBuena));
	 * listaCursos.add(new
	 * Alumno(reg.getString("dni"),reg.getString("nombre"),reg.getString("curso"),
	 * reg.getInt("matricula"),reg.getString("telefono"),reg.getDate(
	 * "fechaMatricula").toLocalDate()));
	 * 
	 * } s.close(); this.cerrar(); return listaCursos; } catch ( SQLException e){
	 * this.cerrar(); throw new ErrorBaseDatos("Listando alumnos curso"); } }
	 * 
	 * 
	 * public Vector<String> listadoCursos() throws ErrorBaseDatos{ String
	 * cadenaSQL="SELECT curso from cursos"; Vector<String> listaCursos=new
	 * Vector<String>(); try{ this.abrir(); s=c.createStatement();
	 * reg=s.executeQuery(cadenaSQL); while ( reg.next()){
	 * listaCursos.add(reg.getString(1)); } s.close(); this.cerrar(); return
	 * listaCursos; } catch ( SQLException e){ //
	 * System.out.println(e.getMessage());
	 * 
	 * this.cerrar(); throw new ErrorBaseDatos("Listando cursos");
	 * 
	 * } }
	 * 
	 * public void listadoAlumnosPorCurso() throws ErrorBaseDatos{ String
	 * cadenaSQL="SELECT curso from cursos"; String curso=""; try{ this.abrir();
	 * s=c.createStatement(); reg=s.executeQuery(cadenaSQL); while ( reg.next()){
	 * curso=reg.getString(1); System.out.println("CURSO:"+curso); Statement
	 * s2=c.createStatement(); ResultSet
	 * reg2=s2.executeQuery("select nombre from alumnos where curso='"+curso+"'");
	 * while ( reg2.next()){ System.out.println("\t"+reg2.getString(1)); }
	 * s2.close(); } s.close(); this.cerrar(); return; } catch ( SQLException e){ //
	 * System.out.println(e.getMessage()); this.cerrar(); throw new
	 * ErrorBaseDatos("Listando cursos");
	 * 
	 * } }
	 */

}
