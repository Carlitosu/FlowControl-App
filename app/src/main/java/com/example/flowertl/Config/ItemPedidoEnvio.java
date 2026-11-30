package com.example.flowertl.Config;

// Un producto dentro de un pedido. Se envia a la API como JSON: [{"productoId": 1, "cantidad": 2}]
public class ItemPedidoEnvio {
    public int productoId;
    public int cantidad;

    public String dedicatoria;
    public boolean envoltura;
    public boolean chocolates;

    public ItemPedidoEnvio(int productoId, int cantidad, String dedicatoria, boolean envoltura, boolean chocolates) {
        this.dedicatoria = dedicatoria;
        this.envoltura = envoltura;
        this.chocolates = chocolates;
        this.productoId = productoId;
        this.cantidad = cantidad;
    }
}
