package cl.duoc.futvision.model;

public interface Boletable {
    double IVA = 0.19;

    double calcularSubtotal();
    double calcularIva();
    double calcularTotal();
    String generarDetalleBoleta();
}