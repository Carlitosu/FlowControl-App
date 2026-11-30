package com.example.flowertl.View;

import android.text.InputType;
import android.text.InputFilter;
import android.widget.CheckBox;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import com.example.flowertl.R;
import com.example.flowertl.Config.IdRegistro;
import com.example.flowertl.Config.ItemPedidoEnvio;
import com.example.flowertl.Config.RespuestaCallback;
import com.example.flowertl.Controller.ControladorCliente;
import com.example.flowertl.Controller.ControladorLogin;
import com.example.flowertl.Controller.ControladorPedido;
import com.example.flowertl.Controller.ControladorProducto;
import com.example.flowertl.Empty.eCliente;
import com.example.flowertl.Empty.eProducto;
import com.example.flowertl.Empty.ePedido;
import com.example.flowertl.Empty.eDetallePedido;
import java.util.LinkedHashMap;
import java.util.Map;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

final class FormularioPedido {
    private final ActividadPedidos actividad;
    private final ControladorLogin sesion;
    private final ControladorPedido pedidos;
    private final Runnable actualizarLista;
    private boolean cargando;
    private ePedido pedido;

    FormularioPedido(ActividadPedidos actividad, ControladorLogin sesion,
                     ControladorPedido pedidos, Runnable actualizarLista) {
        this.actividad = actividad;
        this.sesion = sesion;
        this.pedidos = pedidos;
        this.actualizarLista = actualizarLista;
    }

    void abrirEdicion(ePedido pedido) {
        this.pedido = pedido;
        cargarProductos(java.util.Collections.emptyList());
    }

    void abrir() {
        if (cargando) return;
        cargando = true;
        new ControladorCliente().listarClientes(new RespuestaCallback<List<eCliente>>() {
            public void onExito(List<eCliente> clientes) {
                if (clientes == null || clientes.isEmpty()) {
                    errorCarga("Registra un cliente antes de crear un pedido");
                    return;
                }
                cargarProductos(clientes);
            }

            public void onError(String mensaje) {
                errorCarga(mensaje);
            }
        });
    }

    private void cargarProductos(List<eCliente> clientes) {
        new ControladorProducto().listarProductos(new RespuestaCallback<List<eProducto>>() {
            public void onExito(List<eProducto> datos) {
                cargando = false;
                if (actividad.isFinishing() || actividad.isDestroyed()) return;
                Map<Integer, eProducto> disponibles = new LinkedHashMap<>();
                if (datos != null) {
                    for (eProducto p : datos) disponibles.put(p.obtenerId(), p);
                }
                if (pedido != null) {
                    for (eDetallePedido detalle : pedido.obtenerDetalles()) {
                        if (!disponibles.containsKey(detalle.obtenerProductoId())) {
                            disponibles.put(detalle.obtenerProductoId(), new eProducto(
                                detalle.obtenerProductoId(), detalle.obtenerNombreProducto(), "",
                                detalle.obtenerPrecioUnitario(), 0, ""));
                        }
                    }
                }
                if (disponibles.isEmpty()) {
                    mostrar("Agrega productos antes de crear un pedido");
                    return;
                }
                mostrarFormulario(clientes, new ArrayList<>(disponibles.values()));
            }

            public void onError(String mensaje) {
                errorCarga(mensaje);
            }
        });
    }

    private void mostrarFormulario(List<eCliente> clientes, List<eProducto> productos) {
        ScrollView scroll = new ScrollView(actividad);
        LinearLayout contenido = new LinearLayout(actividad);
        contenido.setOrientation(LinearLayout.VERTICAL);
        int margen = Math.round(24 * actividad.getResources().getDisplayMetrics().density);
        contenido.setPadding(margen, margen / 2, margen, margen / 2);
        scroll.addView(contenido);

        List<String> nombres = new ArrayList<>();
        for (eCliente cliente : clientes) {
            nombres.add(cliente.obtenerNombre() + " · " + cliente.obtenerIdentidad());
        }
        Spinner selector = EstiloFlowControl.selector(actividad);
        ArrayAdapter<String> adaptador = new ArrayAdapter<>(actividad,
            android.R.layout.simple_spinner_item, nombres);
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        selector.setAdapter(adaptador);
        etiqueta(contenido, "Cliente");
        if (pedido == null) {
            EstiloFlowControl.agregarSelector(contenido, selector);
        } else {
            etiqueta(contenido, pedido.obtenerClienteNombre());
        }
        Map<Integer, eDetallePedido> anteriores = new LinkedHashMap<>();
        List<ItemPedidoEnvio> originales = new ArrayList<>();
        if (pedido != null) {
            for (eDetallePedido detalle : pedido.obtenerDetalles()) {
                anteriores.put(detalle.obtenerProductoId(), detalle);
                originales.add(new ItemPedidoEnvio(detalle.obtenerProductoId(), detalle.obtenerCantidad(),
                    detalle.obtenerDedicatoria(), detalle.tieneEnvoltura(), detalle.tieneChocolates()));
            }
        }

        List<EditText> cantidades = new ArrayList<>();
        List<EditText> dedicatorias = new ArrayList<>();
        List<CheckBox> envolturas = new ArrayList<>();
        List<CheckBox> chocolates = new ArrayList<>();
        etiqueta(contenido, "Indica la cantidad de cada producto que quieras pedir");
        for (eProducto producto : productos) {
            eDetallePedido anterior = anteriores.get(producto.obtenerId());
            double precio = anterior == null ? producto.obtenerPrecio() : anterior.obtenerPrecioUnitario();
            long disponible = (long) producto.obtenerExistencias() + (anterior == null ? 0 : anterior.obtenerCantidad());
            etiqueta(contenido, producto.obtenerNombre() + " · L. "
                + BigDecimal.valueOf(precio).setScale(2, java.math.RoundingMode.HALF_UP)
                + " · disponibles " + disponible);
            EditText cantidad = EstiloFlowControl.campo(actividad);
            cantidad.setInputType(InputType.TYPE_CLASS_NUMBER);
            cantidad.setHint("Cantidad");
            if (anterior != null) cantidad.setText(String.valueOf(anterior.obtenerCantidad()));
            contenido.addView(cantidad);
            cantidades.add(cantidad);

            Button personalizar = EstiloFlowControl.boton(actividad, actividad.getString(R.string.btn_personalizar),
                R.style.Widget_FlowControl_Button_Secondary);
            personalizar.setContentDescription(actividad.getString(R.string.accion_personalizar, producto.obtenerNombre()));
            contenido.addView(personalizar);
            LinearLayout opciones = new LinearLayout(actividad);
            opciones.setOrientation(LinearLayout.VERTICAL);
            contenido.addView(opciones);
            personalizar.setOnClickListener(v -> opciones.setVisibility(
                opciones.getVisibility() == android.view.View.GONE ? android.view.View.VISIBLE : android.view.View.GONE));
            EditText dedicatoria = EstiloFlowControl.campo(actividad);
            dedicatoria.setHint("Escribe tu mensaje");
            dedicatoria.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
            dedicatoria.setFilters(new InputFilter[]{new InputFilter.LengthFilter(240)});
            CheckBox envoltura = new CheckBox(actividad);
            envoltura.setText("Envoltura especial (+L. 15 por unidad)");
            CheckBox chocolate = new CheckBox(actividad);
            chocolate.setText("Chocolates (+L. 35 por unidad)");
            if (anterior != null) {
                dedicatoria.setText(anterior.obtenerDedicatoria());
                envoltura.setChecked(anterior.tieneEnvoltura());
                chocolate.setChecked(anterior.tieneChocolates());
            }
            etiqueta(opciones, "Dedicatoria (sin costo)");
            opciones.addView(dedicatoria);
            opciones.addView(envoltura);
            opciones.addView(chocolate);
            if (dedicatoria.length() == 0 && !envoltura.isChecked() && !chocolate.isChecked()) {
                opciones.setVisibility(android.view.View.GONE);
            }
            dedicatorias.add(dedicatoria);
            envolturas.add(envoltura);
            chocolates.add(chocolate);
        }

        AlertDialog dialogo = EstiloFlowControl.dialogo(actividad)
            .setTitle(pedido == null ? actividad.getString(R.string.nuevo_pedido) : "Editar pedido")
            .setView(scroll)
            .setNegativeButton(R.string.btn_cancelar, null)
            .setPositiveButton(R.string.btn_guardar, null)
            .show();
        Button guardar = dialogo.getButton(AlertDialog.BUTTON_POSITIVE);
        Button cancelar = dialogo.getButton(AlertDialog.BUTTON_NEGATIVE);
        guardar.setOnClickListener(v -> {
            List<ItemPedidoEnvio> items = new ArrayList<>();
            for (int i = 0; i < productos.size(); i++) {
                EditText campo = cantidades.get(i);
                String texto = campo.getText().toString().trim();
                if (texto.isEmpty()) continue;
                int cantidad;
                try {
                    cantidad = Integer.parseInt(texto);
                } catch (NumberFormatException e) {
                    campo.setError("Escribe una cantidad válida");
                    campo.requestFocus();
                    return;
                }
                eProducto producto = productos.get(i);
                eDetallePedido anterior = anteriores.get(producto.obtenerId());
                long limite = (long) producto.obtenerExistencias() + (anterior == null ? 0 : anterior.obtenerCantidad());
                if (cantidad < 0 || cantidad > limite) {
                    campo.setError("Cantidad fuera de las existencias disponibles");
                    campo.requestFocus();
                    return;
                }
                if (cantidad > 0) {
                    items.add(new ItemPedidoEnvio(producto.obtenerId(), cantidad,
                        dedicatorias.get(i).getText().toString().trim(),
                        envolturas.get(i).isChecked(), chocolates.get(i).isChecked()));
                }
            }
            guardar.setEnabled(false);
            cancelar.setEnabled(false);
            dialogo.setCancelable(false);
            if (pedido != null) {
                pedidos.editar(pedido.obtenerId(), items, originales, new RespuestaCallback<Void>() {
                    public void onExito(Void resultado) {
                        completar(dialogo, "Pedido actualizado");
                    }

                    public void onError(String mensaje) {
                        recuperar(dialogo, guardar, cancelar, mensaje);
                    }
                });
                return;
            }
            int clienteId = clientes.get(selector.getSelectedItemPosition()).obtenerId();
            pedidos.registrar(clienteId, sesion.obtenerNombreUsuarioLogueado(), items,
                new RespuestaCallback<IdRegistro>() {
                    public void onExito(IdRegistro resultado) {
                        completar(dialogo, "Pedido registrado correctamente");
                    }

                    public void onError(String mensaje) {
                        recuperar(dialogo, guardar, cancelar, mensaje);
                    }
                });
        });
    }

    private void completar(AlertDialog dialogo, String mensaje) {
        if (actividad.isFinishing() || actividad.isDestroyed()) return;
        dialogo.dismiss();
        mostrar(mensaje);
        actualizarLista.run();
    }

    private void recuperar(AlertDialog dialogo, Button guardar, Button cancelar, String mensaje) {
        if (actividad.isFinishing() || actividad.isDestroyed()) return;
        guardar.setEnabled(true);
        cancelar.setEnabled(true);
        dialogo.setCancelable(true);
        mostrar(mensaje);
    }

    private void etiqueta(LinearLayout contenido, String texto) {
        TextView etiqueta = new TextView(actividad);
        etiqueta.setText(texto);
        contenido.addView(etiqueta);
    }

    private void errorCarga(String mensaje) {
        cargando = false;
        mostrar(mensaje);
    }

    private void mostrar(String mensaje) {
        if (!actividad.isFinishing() && !actividad.isDestroyed()) {
            Toast.makeText(actividad, mensaje, Toast.LENGTH_LONG).show();
        }
    }
}
