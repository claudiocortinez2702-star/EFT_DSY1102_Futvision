package cl.duoc.futvision.model;

import java.time.LocalDate;

public abstract class VentaArticulo implements Boletable {
    private int idVenta;
    private String codigoArticulo;
    private String nombreArticulo;
    private String marca;
    private double precioUnitario;
    private int cantidad;
    private LocalDate fechaVenta;
    private String estado;
    private Cliente cliente;

    public VentaArticulo() {
        this.fechaVenta = LocalDate.now();
        this.estado = "REGISTRADA";
    }

    public VentaArticulo(int idVenta, String codigoArticulo, String nombreArticulo, String marca,
                         double precioUnitario, int cantidad, LocalDate fechaVenta,
                         String estado, Cliente cliente) {
        this.idVenta = idVenta;
        setCodigoArticulo(codigoArticulo);
        setNombreArticulo(nombreArticulo);
        setMarca(marca);
        setPrecioUnitario(precioUnitario);
        setCantidad(cantidad);
        this.fechaVenta = (fechaVenta != null) ? fechaVenta : LocalDate.now();
        setEstado(estado);
        setCliente(cliente);
    }

    public abstract String getTipoArticulo();
    public abstract String getDetalleEspecifico();

    @Override
    public double calcularSubtotal() {
        return precioUnitario * cantidad;
    }

    @Override
    public double calcularIva() {
        return Math.round(calcularSubtotal() * IVA);
    }

    @Override
    public double calcularTotal() {
        return calcularSubtotal() + calcularIva();
    }

    @Override
    public String generarDetalleBoleta() {
        return String.format(
                "FUTVISION - BOLETA #%d | Fecha: %s | Cliente: %s (%s) | [%s] %s (%s) x%d | Neto: $%.0f | IVA: $%.0f | Total: $%.0f",
                idVenta, fechaVenta, cliente.getNombre(), cliente.getRut(),
                getTipoArticulo(), nombreArticulo, getDetalleEspecifico(),
                cantidad, calcularSubtotal(), calcularIva(), calcularTotal()
        );
    }

    public int getIdVenta() {
        return idVenta;
    }

    public void setIdVenta(int idVenta) {
        this.idVenta = idVenta;
    }

    public String getCodigoArticulo() {
        return codigoArticulo;
    }

    public void setCodigoArticulo(String codigoArticulo) {
        if (codigoArticulo == null || codigoArticulo.trim().isEmpty()) {
            throw new IllegalArgumentException("El código del artículo es obligatorio.");
        }
        this.codigoArticulo = codigoArticulo.trim().toUpperCase();
    }

    public String getNombreArticulo() {
        return nombreArticulo;
    }

    public void setNombreArticulo(String nombreArticulo) {
        if (nombreArticulo == null || nombreArticulo.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del artículo es obligatorio.");
        }
        this.nombreArticulo = nombreArticulo.trim();
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = (marca != null && !marca.trim().isEmpty()) ? marca.trim() : "Genérica";
    }

    public double getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(double precioUnitario) {
        if (precioUnitario <= 0) {
            throw new IllegalArgumentException("El precio unitario debe ser mayor a 0.");
        }
        this.precioUnitario = precioUnitario;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser al menos 1.");
        }
        this.cantidad = cantidad;
    }

    public LocalDate getFechaVenta() {
        return fechaVenta;
    }

    public void setFechaVenta(LocalDate fechaVenta) {
        this.fechaVenta = (fechaVenta != null) ? fechaVenta : LocalDate.now();
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null) {
            this.estado = "REGISTRADA";
            return;
        }
        String est = estado.trim().toUpperCase();
        if (est.equals("REGISTRADA") || est.equals("PAGADA") || est.equals("ENTREGADA")) {
            this.estado = est;
        } else {
            this.estado = "REGISTRADA";
        }
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Debe asociar un cliente a la venta.");
        }
        this.cliente = cliente;
    }
}