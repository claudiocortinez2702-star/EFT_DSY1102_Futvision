package cl.duoc.futvision.model;

import java.time.LocalDate;

public class BalonFutbol extends VentaArticulo {
    private int numeroBalon;
    private String material;

    public BalonFutbol() {
        super();
    }

    public BalonFutbol(int idVenta, String codigoArticulo, String nombreArticulo, String marca,
                       double precioUnitario, int cantidad, LocalDate fechaVenta,
                       String estado, Cliente cliente, int numeroBalon, String material) {
        super(idVenta, codigoArticulo, nombreArticulo, marca, precioUnitario, cantidad, fechaVenta, estado, cliente);
        setNumeroBalon(numeroBalon);
        setMaterial(material);
    }

    @Override
    public String getTipoArticulo() {
        return "BALON";
    }

    @Override
    public String getDetalleEspecifico() {
        return "N° " + numeroBalon + " - " + material;
    }

    public int getNumeroBalon() {
        return numeroBalon;
    }

    public void setNumeroBalon(int numeroBalon) {
        if (numeroBalon < 3 || numeroBalon > 5) {
            throw new IllegalArgumentException("El número de balón debe ser 3, 4 o 5.");
        }
        this.numeroBalon = numeroBalon;
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        if (material == null || material.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe indicar el material del balón.");
        }
        this.material = material.trim();
    }
}