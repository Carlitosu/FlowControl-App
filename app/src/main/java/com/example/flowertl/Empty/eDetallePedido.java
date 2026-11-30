package com.example.flowertl.Empty;

public class eDetallePedido {
    private int productoId;
    private String nombreProducto;
    private int cantidad;
    private double precioUnitario;
    private double subtotal;
    private String dedicatoria;
    private int envoltura;
    private int chocolates;
    private double extraUnitario;

    public String obtenerDedicatoria() { return dedicatoria == null ? "" : dedicatoria; }
    public boolean tieneEnvoltura() { return envoltura != 0; }
    public boolean tieneChocolates() { return chocolates != 0; }
    public double obtenerExtraUnitario() { return extraUnitario; }

    public int obtenerProductoId() { return productoId; }

    public String obtenerNombreProducto() { return nombreProducto; }

    public int obtenerCantidad() { return cantidad; }

    public double obtenerPrecioUnitario() { return precioUnitario; }

    public double obtenerSubtotal() { return subtotal; }
}
