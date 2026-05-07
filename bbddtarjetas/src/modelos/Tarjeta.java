package modelos;

import java.time.LocalDate;

public class Tarjeta {
	private int numero;
	private int cuenta;
	private String titular;
	private double limite;
	private String tipo;
	private LocalDate caducidad;
	private String clave;
	private int bloqueada;
	public Tarjeta(int numero, int cuenta, String titular, double limite, String tipo, LocalDate caducidad, String clave) {
		super();
		this.numero = numero;
		this.cuenta = cuenta;
		this.titular = titular;
		this.limite = limite;
		this.tipo = tipo;
		this.caducidad = caducidad;
		this.clave = clave;
		this.bloqueada = 0;
	}
	public Tarjeta(int numero, int cuenta, String titular, double limite, String clave) {
		super();
		this.numero = numero;
		this.cuenta = cuenta;
		this.titular = titular;
		this.limite = limite;
		this.clave = clave;
		this.bloqueada = 0;
	}
	
	public Tarjeta(int numero, int cuenta, String titular, double limite, String tipo, LocalDate caducidad,
			String clave, int bloqueada) {
		super();
		this.numero = numero;
		this.cuenta = cuenta;
		this.titular = titular;
		this.limite = limite;
		this.tipo = tipo;
		this.caducidad = caducidad;
		this.clave = clave;
		this.bloqueada = bloqueada;
	}
	public int getNumero() {
		return numero;
	}
	public int getCuenta() {
		return cuenta;
	}
	public String getTitular() {
		return titular;
	}
	public double getLimite() {
		return limite;
	}
	public String getTipo() {
		return tipo;
	}
	public LocalDate getCaducidad() {
		return caducidad;
	}
	public String getClave() {
		return clave;
	}
	public int isBloqueada() {
		return bloqueada;
	}
	
	
}
