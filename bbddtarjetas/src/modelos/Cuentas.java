package modelos;

import java.time.LocalDate;

public class Cuentas {
private int numero;
private String titular1;
private String titular2;
private String titular3;
private double saldo;
private LocalDate fecha;
public Cuentas(int numero, String titular1, String titular2, String titular3, double saldo, LocalDate fecha) {
	super();
	this.numero = numero;
	this.titular1 = titular1;
	this.titular2 = titular2;
	this.titular3 = titular3;
	this.saldo = saldo;
	this.fecha = fecha;
}

public Cuentas(int numero, double saldo, LocalDate fecha) {
	super();
	this.numero = numero;
	this.saldo = saldo;
	this.fecha = fecha;
}

public int getNumero() {
	return numero;
}
public String getTitular1() {
	return titular1;
}
public String getTitular2() {
	return titular2;
}
public String getTitular3() {
	return titular3;
}
public double getSaldo() {
	return saldo;
}
public LocalDate getFecha() {
	return fecha;
}

@Override
public String toString() {
	return "Cuentas [numero=" + numero + ", titular1=" + titular1 + ", titular2=" + titular2 + ", titular3=" + titular3
			+ ", saldo=" + saldo + ", fecha=" + fecha + "]";
}


}
