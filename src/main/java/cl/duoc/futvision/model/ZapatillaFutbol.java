package cl.duoc.futvision.model;

import java.time.LocalDate;

public class ZapatillaFutbol extends VentaArticulo {
    private double talla;
    private String tipoSuela;

    public ZapatillaFutbol() {
        super();
    }

    public ZapatillaFutbol(int idVenta, String codigoArticulo, String nombreArticulo, String marca,
                           double precioUnitario, int cantidad, LocalDate fechaVenta,
                           String estado, Cliente cliente, double talla, String tipoSuela) {
        super(idVenta, codigoArticulo, nombreArticulo, marca, precioUnitario, cantidad, fechaVenta, estado, cliente);
        setTalla(talla);
        setTipoSuela(tipoSuela);
    }

    @Override
    public String getTipoArticulo() {
        return "ZAPATILLA";
    }

    @Override
    public String getDetalleEspecifico() {
        return "Talla " + talla + " - Suela " + tipoSuela;
    }

    public double getTalla() {
        return talla;
    }

    public void setTalla(double talla) {
        if (talla < 34 || talla > 47) {
            throw new IllegalArgumentException("La talla de zapatilla debe estar entre 34 y 47.");
        }
        this.talla = talla;
    }

    public String getTipoSuela() {
        return tipoSuela;
    }

    public void setTipoSuela(String tipoSuela) {
        if (tipoSuela == null || tipoSuela.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe indicar el tipo de suela (FG, TF o IC).");
        }
        this.tipoSuela = tipoSuela.trim().toUpperCase();
    }
}