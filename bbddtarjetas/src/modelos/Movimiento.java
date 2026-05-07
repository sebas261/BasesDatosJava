package modelos;

import java.time.LocalDate;

public class Movimiento {
	private int numero;
	private int numtarjeta;
	private int cargado;
	private double importe;
	private LocalDate fecha;
	
	
	public Movimiento(int numero, int numtarjeta, int cargado, double importe, LocalDate fecha) {
		super();
		this.numero = numero;
		this.numtarjeta = numtarjeta;
		this.cargado = cargado;
		this.importe = importe;
		this.fecha = fecha;
	}

	public Movimiento(int numtarjeta, double importe) {
		super();
		this.numtarjeta = numtarjeta;
		this.cargado =0;
		this.importe = importe;
		this.fecha = LocalDate.now();
	}

	public int getNumtarjeta() {
		return numtarjeta;
	}

	public double isCargado() {
		return cargado;
	}

	public double getImporte() {
		return importe;
	}

	public LocalDate getFecha() {
		return fecha;
	}

	public int getNumero() {
		return numero;
	}

	public int getCargado() {
		return cargado;
	}

	@Override
	public String toString() {
		return "Movimiento [numero=" + numero + ", numtarjeta=" + numtarjeta + ", cargado=" + cargado + ", importe="
				+ importe + ", fecha=" + fecha + "]";
	}
	
	
	
	
	

}
