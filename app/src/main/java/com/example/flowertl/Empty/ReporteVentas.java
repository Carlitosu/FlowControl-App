package com.example.flowertl.Empty;

import java.math.BigDecimal;
import java.util.List;

public final class ReporteVentas {
    public String desde;
    public String hasta;
    public long pedidos;
    public BigDecimal total;
    public List<ProductoVendido> productos;

    public static final class ProductoVendido {
        public String nombre;
        public long unidades;
        public BigDecimal monto;
    }
}
