package com.example.flowertl.View;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.flowertl.R;
import com.example.flowertl.Config.RespuestaCallback;
import com.example.flowertl.Controller.ControladorLogin;
import com.example.flowertl.Controller.ControladorPedido;
import com.example.flowertl.Empty.eDetallePedido;
import com.example.flowertl.Empty.ePedido;
import java.util.List;
import java.util.Locale;

public class ActividadPedidos extends PantallaFlowControl {
    Button btnRegresar, btnCerrarSesion;
    RecyclerView rvPedidos;
    TextView lblVacio;
    ControladorLogin controladorLogin;
    ControladorPedido controladorPedido;
    AdaptadorPedidos adaptador;
    private String filtroCliente = "";
    private String filtroFecha = "";
    private String filtroEstado = "";
    private int consulta;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pedidos);

        controladorLogin = new ControladorLogin(this);
        controladorPedido = new ControladorPedido();

        rvPedidos = findViewById(R.id.rvPedidos);
        lblVacio = findViewById(R.id.lblPedidosVacios);
        btnRegresar = findViewById(R.id.btnRegresar);
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion);

        adaptador = new AdaptadorPedidos(this::mostrarOpciones);
        rvPedidos.setLayoutManager(new LinearLayoutManager(this));
        rvPedidos.setAdapter(adaptador);

        btnRegresar.setOnClickListener(v -> finish());
        findViewById(R.id.btnFiltrarPedidos).setOnClickListener(v -> mostrarFiltros());
        if (controladorLogin.esCliente()) {
            TextView titulo = findViewById(R.id.lblTituloPedidos);
            titulo.setText("Mi historial de pedidos");
        } else {
            LinearLayout principal = findViewById(R.id.accionPrincipalPedidos);
            agregarAccion(principal, R.id.btnNuevoPedido, R.string.nuevo_pedido, true,
                () -> new FormularioPedido(this, controladorLogin, controladorPedido, this::cargarPedidos).abrir());
            LinearLayout secundarias = findViewById(R.id.accionesPedidos);
            agregarAccion(secundarias, R.id.btnReportes, R.string.btn_reportes, false,
                () -> startActivity(new Intent(this, ActividadReportes.class)));
        }

        btnCerrarSesion.setOnClickListener(v -> {
            controladorLogin.cerrarSesion();
            Intent intent = new Intent(this, ActividadLogin.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarPedidos();
    }

    private void agregarAccion(LinearLayout acciones, int id, int etiqueta, boolean principal, Runnable accion) {
        Button boton = EstiloFlowControl.boton(this, getString(etiqueta), principal
            ? R.style.Widget_FlowControl_Button_Primary : R.style.Widget_FlowControl_Button_Secondary);
        boton.setId(id);
        LinearLayout.LayoutParams espacio;
        if (principal) {
            espacio = new LinearLayout.LayoutParams(-1, -2);
            espacio.bottomMargin = EstiloFlowControl.dp(this, 8);
        } else {
            espacio = new LinearLayout.LayoutParams(0, -1, 1);
            espacio.setMarginStart(EstiloFlowControl.dp(this, 8));
        }
        acciones.addView(boton, espacio);
        boton.setOnClickListener(v -> accion.run());
    }

    private void cargarPedidos() {
        int solicitud = ++consulta;
        controladorPedido.listar(filtroCliente, filtroFecha, filtroEstado, new RespuestaCallback<List<ePedido>>() {
            @Override
            public void onExito(List<ePedido> pedidos) {
                if (solicitud != consulta || isFinishing() || isDestroyed()) return;
                boolean filtrado = !filtroCliente.isEmpty() || !filtroFecha.isEmpty() || !filtroEstado.isEmpty();
                lblVacio.setText(filtrado ? "No hay pedidos que coincidan con los filtros" : "Todavía no hay pedidos");
                adaptador.establecerDatos(pedidos);
                lblVacio.setVisibility(pedidos.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String mensaje) {
                if (solicitud == consulta && !isFinishing() && !isDestroyed()) mostrar(mensaje);
            }
        });
    }

    private void mostrarOpciones(ePedido pedido) {
        if (controladorLogin.esCliente()) {
            verDetalle(pedido.obtenerId());
            return;
        }
        List<String> opciones = new ArrayList<>(Arrays.asList(
            getString(R.string.opcion_ver_detalle),
            getString(R.string.opcion_cambiar_estado),
            getString(R.string.opcion_eliminar)));
        if ("Pendiente".equals(pedido.obtenerEstado())) opciones.add("Editar pedido");
        EstiloFlowControl.dialogo(this)
            .setTitle("Pedido #" + pedido.obtenerId())
            .setItems(opciones.toArray(new String[0]), (dialogo, posicion) -> {
                if (posicion == 0) {
                    verDetalle(pedido.obtenerId());
                } else if (posicion == 1) {
                    elegirEstado(pedido.obtenerId());
                } else if (posicion == 2) {
                    confirmarEliminar(pedido.obtenerId());
                } else {
                    editarPedido(pedido.obtenerId());
                }
            })
            .setNegativeButton(R.string.btn_cancelar, null)
            .show();
    }

    private void mostrarFiltros() {
        LinearLayout campos = new LinearLayout(this);
        campos.setOrientation(LinearLayout.VERTICAL);
        int margen = Math.round(24 * getResources().getDisplayMetrics().density);
        campos.setPadding(margen, margen / 2, margen, 0);
        EditText cliente = EstiloFlowControl.campo(this);
        cliente.setHint("Nombre del cliente");
        cliente.setSingleLine();
        cliente.setText(filtroCliente);
        if (!controladorLogin.esCliente()) campos.addView(cliente);

        Button fecha = EstiloFlowControl.boton(this, "", R.style.Widget_FlowControl_Button_Secondary);
        String[] elegida = {filtroFecha};
        fecha.setText(elegida[0].isEmpty() ? "Elegir fecha" : elegida[0]);
        fecha.setOnClickListener(v -> {
            Calendar hoy = Calendar.getInstance();
            new DatePickerDialog(this, (vista, anio, mes, dia) -> {
                elegida[0] = String.format(Locale.US, "%04d-%02d-%02d", anio, mes + 1, dia);
                fecha.setText(elegida[0]);
            }, hoy.get(Calendar.YEAR), hoy.get(Calendar.MONTH), hoy.get(Calendar.DAY_OF_MONTH)).show();
        });
        campos.addView(fecha);
        Button quitarFecha = EstiloFlowControl.boton(this, "", R.style.Widget_FlowControl_Button_Secondary);
        quitarFecha.setText("Quitar fecha");
        quitarFecha.setOnClickListener(v -> {
            elegida[0] = "";
            fecha.setText("Elegir fecha");
        });
        campos.addView(quitarFecha);

        List<String> estados = new ArrayList<>();
        estados.add("Todos los estados");
        estados.addAll(Arrays.asList(getResources().getStringArray(R.array.estados_pedido)));
        Spinner estado = EstiloFlowControl.selector(this);
        ArrayAdapter<String> opciones = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, estados);
        estado.setAdapter(opciones);
        estado.setSelection(Math.max(0, estados.indexOf(filtroEstado)));
        EstiloFlowControl.agregarSelector(campos, estado);
        android.widget.ScrollView scroll = new android.widget.ScrollView(this);
        scroll.addView(campos);
        EstiloFlowControl.dialogo(this)
            .setTitle("Filtrar pedidos")
            .setView(scroll)
            .setNegativeButton(R.string.btn_cancelar, null)
            .setNeutralButton("Limpiar filtros", (dialogo, opcion) -> {
                filtroCliente = "";
                filtroFecha = "";
                filtroEstado = "";
                cargarPedidos();
            })
            .setPositiveButton("Buscar", (dialogo, opcion) -> {
                filtroCliente = cliente.getText().toString().trim();
                filtroFecha = elegida[0];
                filtroEstado = estado.getSelectedItemPosition() == 0 ? "" : estado.getSelectedItem().toString();
                cargarPedidos();
            })
            .show();
    }

    private void editarPedido(int id) {
        controladorPedido.obtenerDetalle(id, new RespuestaCallback<ePedido>() {
            public void onExito(ePedido pedido) {
                if (isFinishing() || isDestroyed()) return;
                if (!"Pendiente".equals(pedido.obtenerEstado())) {
                    mostrar("Solo se pueden editar pedidos pendientes");
                    cargarPedidos();
                    return;
                }
                new FormularioPedido(ActividadPedidos.this, controladorLogin, controladorPedido,
                    ActividadPedidos.this::cargarPedidos).abrirEdicion(pedido);
            }

            public void onError(String mensaje) {
                mostrar(mensaje);
            }
        });
    }

    private void verDetalle(int id) {
        controladorPedido.obtenerDetalle(id, new RespuestaCallback<ePedido>() {
            @Override
            public void onExito(ePedido pedido) {
                EstiloFlowControl.dialogo(ActividadPedidos.this)
                    .setTitle(R.string.titulo_detalle_pedido)
                    .setMessage(construirDetalle(pedido))
                    .setPositiveButton(R.string.btn_cerrar, null)
                    .show();
            }

            @Override
            public void onError(String mensaje) {
                mostrar(mensaje);
            }
        });
    }

    private String construirDetalle(ePedido pedido) {
        StringBuilder texto = new StringBuilder();
        texto.append("Cliente: ").append(pedido.obtenerClienteNombre()).append("\n");
        texto.append("Fecha: ").append(pedido.obtenerFecha()).append("\n");
        texto.append("Estado: ").append(pedido.obtenerEstado()).append("\n\n");
        if (pedido.obtenerDetalles() != null) {
            for (eDetallePedido d : pedido.obtenerDetalles()) {
                texto.append(d.obtenerNombreProducto())
                     .append("  x")
                     .append(d.obtenerCantidad())
                     .append("  =  L. ")
                     .append(String.format(Locale.US, "%.2f", d.obtenerSubtotal()))
                     .append("\n");
                if (!d.obtenerDedicatoria().isEmpty()) {
                    texto.append("  Dedicatoria: ").append(d.obtenerDedicatoria()).append("\n");
                }
                if (d.tieneEnvoltura()) texto.append("  Envoltura especial\n");
                if (d.tieneChocolates()) texto.append("  Chocolates\n");
                if (d.obtenerExtraUnitario() > 0) {
                    texto.append(String.format(Locale.US, "  Extras por unidad: L. %.2f\n", d.obtenerExtraUnitario()));
                }
            }
        }
        texto.append("\nTotal: L. ").append(String.format(Locale.US, "%.2f", pedido.obtenerTotal()));
        return texto.toString();
    }

    private void elegirEstado(int id) {
        EstiloFlowControl.dialogo(this)
            .setTitle(R.string.opcion_cambiar_estado)
            .setItems(R.array.estados_pedido, (dialogo, posicion) -> {
                String estado = getResources().getStringArray(R.array.estados_pedido)[posicion];
                controladorPedido.cambiarEstado(id, estado, new RespuestaCallback<Void>() {
                    @Override
                    public void onExito(Void resultado) {
                        mostrar("Estado actualizado a " + estado);
                        cargarPedidos();
                    }

                    @Override
                    public void onError(String mensaje) {
                        mostrar(mensaje);
                    }
                });
            })
            .setNegativeButton(R.string.btn_cancelar, null)
            .show();
    }

    private void confirmarEliminar(int id) {
        EstiloFlowControl.dialogo(this, true)
            .setTitle(R.string.titulo_eliminar_pedido)
            .setMessage(R.string.mensaje_eliminar_pedido)
            .setPositiveButton(R.string.btn_eliminar, (dialogo, which) ->
                controladorPedido.eliminar(id, new RespuestaCallback<Void>() {
                    @Override
                    public void onExito(Void resultado) {
                        mostrar("Pedido eliminado");
                        cargarPedidos();
                    }

                    @Override
                    public void onError(String mensaje) {
                        mostrar(mensaje);
                    }
                }))
            .setNegativeButton(R.string.btn_cancelar, null)
            .show();
    }

    private void mostrar(String mensaje) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
    }
}
