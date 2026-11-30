package com.example.flowertl.View;

import android.view.View;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import com.bumptech.glide.Glide;
import com.example.flowertl.R;
import com.example.flowertl.Config.ClienteApi;
import com.example.flowertl.Config.ApiConfig;
import com.example.flowertl.Config.RespuestaCallback;
import com.example.flowertl.Controller.ControladorLogin;
import com.example.flowertl.Empty.eProducto;
import com.example.flowertl.Empty.EntradaInventario;
import com.example.flowertl.Model.ModeloProducto;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.TreeSet;

public class ActividadCatalogo extends PantallaFlowControl {
    private final List<eProducto> productos = new ArrayList<>();
    private final List<String> categorias = new ArrayList<>();
    private Spinner filtro;
    private CheckBox soloReposicion;
    private LinearLayout tarjetas;
    private TextView estado;
    private ControladorLogin sesion;
    private boolean cargando;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sesion = new ControladorLogin(this);
        LinearLayout pantalla = columna(16);
        pantalla.setBackgroundColor(getColor(R.color.gris_fondo));
        TextView titulo = EstiloFlowControl.titulo(this, "Catálogo de productos");
        pantalla.addView(titulo);
        pantalla.addView(texto("Categoría", 16));
        filtro = EstiloFlowControl.selector(this);
        EstiloFlowControl.agregarSelector(pantalla, filtro);
        if (!sesion.esCliente()) {
            soloReposicion = new CheckBox(this);
            soloReposicion.setText("Solo productos por reponer");
            soloReposicion.setOnCheckedChangeListener((vista, activo) -> mostrarProductos());
            pantalla.addView(soloReposicion);
        }
        filtro.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> padre, View vista, int posicion, long id) {
                mostrarProductos();
            }
            public void onNothingSelected(AdapterView<?> padre) { }
        });

        estado = texto("", 16);
        pantalla.addView(estado);
        ScrollView scroll = new ScrollView(this);
        tarjetas = columna(4);
        scroll.addView(tarjetas);
        pantalla.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        if (!sesion.esCliente()) {
            pantalla.addView(boton("Registrar producto", R.style.Widget_FlowControl_Button_Primary, () ->
                startActivity(new Intent(this, ActividadRegistrarProducto.class))));
        }
        pantalla.addView(boton("Volver al menú", R.style.Widget_FlowControl_Button_Secondary, this::finish));
        setContentView(pantalla);
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargar();
    }

    private void cargar() {
        if (cargando) return;
        cargando = true;
        tarjetas.removeAllViews();
        estado.setText("Cargando productos…");
        estado.setVisibility(View.VISIBLE);
        estado.setOnClickListener(null);
        new ModeloProducto().obtenerTodos(new RespuestaCallback<List<eProducto>>() {
            public void onExito(List<eProducto> datos) {
                if (isFinishing() || isDestroyed()) return;
                cargando = false;
                productos.clear();
                if (datos != null) productos.addAll(datos);
                Object seleccion = filtro.getSelectedItem();
                TreeSet<String> opciones = new TreeSet<>();
                for (eProducto producto : productos) {
                    String categoria = producto.obtenerCategoria();
                    if (categoria != null && !categoria.isEmpty()) opciones.add(categoria);
                }
                categorias.clear();
                categorias.add("Todas las categorías");
                categorias.addAll(opciones);
                ArrayAdapter<String> adapter = new ArrayAdapter<>(ActividadCatalogo.this,
                    android.R.layout.simple_spinner_item, categorias);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                filtro.setAdapter(adapter);
                filtro.setSelection(Math.max(0, categorias.indexOf(seleccion)));
                mostrarProductos();
            }

            public void onError(String mensaje) {
                if (isFinishing() || isDestroyed()) return;
                cargando = false;
                estado.setText(mensaje + "\nToca para reintentar");
                estado.setOnClickListener(v -> cargar());
            }
        });
    }

    private void mostrarProductos() {
        if (cargando) return;
        tarjetas.removeAllViews();
        int opcion = filtro.getSelectedItemPosition();
        for (eProducto producto : productos) {
            if (opcion > 0 && !categorias.get(opcion).equals(producto.obtenerCategoria())) continue;
            if (soloReposicion != null && soloReposicion.isChecked() && !producto.necesitaReposicion()) continue;
            MaterialCardView tarjeta = new MaterialCardView(this);
            tarjeta.setRadius(dp(18));
            LinearLayout.LayoutParams espacio = new LinearLayout.LayoutParams(-1, -2);
            espacio.bottomMargin = dp(12);
            tarjetas.addView(tarjeta, espacio);

            LinearLayout contenido = columna(12);
            tarjeta.addView(contenido);
            ImageView foto = new ImageView(this);
            foto.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            foto.setBackgroundResource(R.drawable.fondo_icono);
            foto.setContentDescription("Foto de " + producto.obtenerNombre());
            contenido.addView(foto, new LinearLayout.LayoutParams(-1, dp(156)));
            String url = producto.obtenerFotoUrl();
            Glide.with(this).load(urlFoto(url))
                .centerCrop().fallback(R.drawable.ic_ui_flor).placeholder(R.drawable.ic_ui_flor)
                .error(R.drawable.ic_ui_flor).into(foto);
            TextView nombre = EstiloFlowControl.titulo(this, producto.obtenerNombre());
            nombre.setTextSize(20);
            contenido.addView(nombre);
            if (producto.obtenerCategoria() != null) contenido.addView(texto(producto.obtenerCategoria(), 15));
            TextView precio = texto(String.format(Locale.US, "L. %.2f", producto.obtenerPrecio()), 21);
            precio.setTextColor(getColor(R.color.rosa_oscuro));
            precio.setTypeface(null, android.graphics.Typeface.BOLD);
            contenido.addView(precio);
            contenido.addView(texto(String.format(Locale.US, "%d en stock", producto.obtenerExistencias()), 15));
            if (!sesion.esCliente()) {
                String minimo = "Stock mínimo: " + producto.obtenerStockMinimo();
                TextView alerta = texto(producto.necesitaReposicion() ? "Por reponer · " + minimo : minimo, 15);
                if (producto.necesitaReposicion()) alerta.setTextColor(getColor(R.color.rosa_oscuro));
                contenido.addView(alerta);
            }
            String descripcion = producto.obtenerDescripcion();
            if (descripcion != null && !descripcion.isEmpty()) contenido.addView(texto(descripcion, 15));
            if (!sesion.esCliente()) {
                if ("Administrador".equals(sesion.obtenerRolUsuarioLogueado())) {
                    contenido.addView(boton("Registrar entrada", R.style.Widget_FlowControl_Button_Primary,
                        () -> registrarEntrada(producto)));
                }
                contenido.addView(boton("Ver entradas", R.style.Widget_FlowControl_Button_Secondary,
                    () -> verEntradas(producto)));
                if ("Administrador".equals(sesion.obtenerRolUsuarioLogueado())) {
                    contenido.addView(boton("Editar", R.style.Widget_FlowControl_Button_Secondary,
                        () -> gestionar(producto, false)));
                    contenido.addView(boton("Desactivar", R.style.Widget_FlowControl_Button_Danger,
                        () -> gestionar(producto, true)));
                }
            }
        }
        boolean vacio = tarjetas.getChildCount() == 0;
        estado.setText("No hay productos en esta categoría");
        estado.setVisibility(vacio ? View.VISIBLE : View.GONE);
    }

    private String urlFoto(String referencia) {
        if (referencia == null) return null;
        if (referencia.matches("media/catalogo/[a-z0-9-]+[.]png")) {
            return ApiConfig.URL_BASE + referencia;
        }
        return "https".equalsIgnoreCase(Uri.parse(referencia).getScheme()) ? referencia : null;
    }

    private void gestionar(eProducto producto, boolean desactivar) {
        LinearLayout campos = columna(20);
        if (desactivar) campos.addView(texto("Desactivar " + producto.obtenerNombre() + " del catálogo", 16));
        EditText nombre = desactivar ? null : campo(campos, "Nombre", producto.obtenerNombre(), InputType.TYPE_CLASS_TEXT);
        EditText categoria = desactivar ? null : campo(campos, "Categoría", producto.obtenerCategoria(), InputType.TYPE_CLASS_TEXT);
        EditText precio = desactivar ? null : campo(campos, "Precio", String.valueOf(producto.obtenerPrecio()),
            InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        EditText stock = desactivar ? null : campo(campos, "Existencias", String.valueOf(producto.obtenerExistencias()), InputType.TYPE_CLASS_NUMBER);
        EditText minimo = desactivar ? null : campo(campos, "Stock mínimo",
            String.valueOf(producto.obtenerStockMinimo()), InputType.TYPE_CLASS_NUMBER);
        EditText descripcion = desactivar ? null : campo(campos, "Descripción", producto.obtenerDescripcion(), InputType.TYPE_CLASS_TEXT);
        EditText foto = desactivar ? null : campo(campos, "Foto (URL HTTPS o imagen del catálogo)", producto.obtenerFotoUrl(),
            InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        EditText clave = campo(campos, "Contraseña de administrador", "",
            InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(campos);
        AlertDialog dialogo = EstiloFlowControl.dialogo(this, desactivar)
            .setTitle(desactivar ? "Desactivar producto" : "Editar producto")
            .setView(scroll)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton(desactivar ? "Desactivar" : "Guardar", null)
            .show();
        Button enviar = dialogo.getButton(AlertDialog.BUTTON_POSITIVE);
        enviar.setOnClickListener(v -> {
            if (valor(clave).isEmpty()) {
                clave.setError("Ingresa tu contraseña");
                return;
            }
            String id = String.valueOf(producto.obtenerId());
            String usuario = sesion.obtenerNombreUsuarioLogueado();
            String contrasena = valor(clave);
            enviar.setEnabled(false);
            RespuestaCallback<Void> respuesta = new RespuestaCallback<Void>() {
                public void onExito(Void datos) {
                    if (isFinishing() || isDestroyed()) return;
                    dialogo.dismiss();
                    cargar();
                }
                public void onError(String mensaje) {
                    if (isFinishing() || isDestroyed()) return;
                    enviar.setEnabled(true);
                    Toast.makeText(ActividadCatalogo.this, mensaje, Toast.LENGTH_LONG).show();
                }
            };
            if (desactivar) {
                ClienteApi.ejecutar(ClienteApi.obtenerServicio().desactivarProducto(ClienteApi.parametros(
                    "id", id, "adminUsuario", usuario, "adminClave", contrasena)), respuesta);
            } else {
                ClienteApi.ejecutar(ClienteApi.obtenerServicio().actualizarProducto(ClienteApi.parametros(
                    "id", id, "adminUsuario", usuario, "adminClave", contrasena,
                    "nombre", valor(nombre), "categoria", valor(categoria), "precio", valor(precio),
                    "existencias", valor(stock), "stockMinimo", valor(minimo),
                    "descripcion", valor(descripcion), "fotoUrl", valor(foto))), respuesta);
            }
        });
    }

    private void registrarEntrada(eProducto producto) {
        LinearLayout campos = columna(20);
        EditText cantidad = campo(campos, "Cantidad", "", InputType.TYPE_CLASS_NUMBER);
        EditText motivo = campo(campos, "Motivo", "", InputType.TYPE_CLASS_TEXT);
        EditText clave = campo(campos, "Contraseña de administrador", "",
            InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        AlertDialog dialogo = EstiloFlowControl.dialogo(this)
            .setTitle("Entrada de " + producto.obtenerNombre())
            .setView(campos)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Registrar", null)
            .show();
        Button guardar = dialogo.getButton(AlertDialog.BUTTON_POSITIVE);
        guardar.setOnClickListener(v -> {
            guardar.setEnabled(false);
            dialogo.setCancelable(false);
            dialogo.getButton(AlertDialog.BUTTON_NEGATIVE).setEnabled(false);
            ClienteApi.ejecutar(ClienteApi.obtenerServicio().registrarEntrada(ClienteApi.parametros(
                "id", String.valueOf(producto.obtenerId()), "cantidad", valor(cantidad),
                "motivo", valor(motivo), "adminUsuario", sesion.obtenerNombreUsuarioLogueado(),
                "adminClave", valor(clave))), new RespuestaCallback<Void>() {
                    public void onExito(Void datos) {
                        if (isFinishing() || isDestroyed()) return;
                        dialogo.dismiss();
                        Toast.makeText(ActividadCatalogo.this, "Entrada registrada", Toast.LENGTH_SHORT).show();
                        cargar();
                    }

                    public void onError(String mensaje) {
                        if (isFinishing() || isDestroyed()) return;
                        guardar.setEnabled(true);
                        dialogo.setCancelable(true);
                        dialogo.getButton(AlertDialog.BUTTON_NEGATIVE).setEnabled(true);
                        Toast.makeText(ActividadCatalogo.this, mensaje, Toast.LENGTH_LONG).show();
                    }
                });
        });
    }

    private void verEntradas(eProducto producto) {
        ClienteApi.ejecutar(ClienteApi.obtenerServicio().obtenerEntradas(ClienteApi.parametros(
            "id", String.valueOf(producto.obtenerId()))), new RespuestaCallback<List<EntradaInventario>>() {
                public void onExito(List<EntradaInventario> entradas) {
                    if (isFinishing() || isDestroyed()) return;
                    StringBuilder historial = new StringBuilder();
                    for (EntradaInventario entrada : entradas) {
                        historial.append(entrada.obtenerFecha()).append(" · +")
                            .append(entrada.obtenerCantidad()).append(" unidades")
                            .append("\n").append(entrada.obtenerMotivo()).append("\n\n");
                    }
                    EstiloFlowControl.dialogo(ActividadCatalogo.this)
                        .setTitle("Entradas de " + producto.obtenerNombre())
                        .setMessage(historial.length() == 0 ? "Todavía no hay entradas registradas" : historial.toString().trim())
                        .setPositiveButton("Cerrar", null)
                        .show();
                }

                public void onError(String mensaje) {
                    if (!isFinishing() && !isDestroyed()) {
                        Toast.makeText(ActividadCatalogo.this, mensaje, Toast.LENGTH_LONG).show();
                    }
                }
            });
    }

    private String valor(EditText campo) {
        return campo.getText().toString().trim();
    }

    private EditText campo(LinearLayout contenido, String etiqueta, String valor, int tipo) {
        contenido.addView(texto(etiqueta, 15));
        EditText campo = EstiloFlowControl.campo(this);
        campo.setInputType(tipo);
        campo.setText(valor);
        contenido.addView(campo);
        return campo;
    }

    private MaterialButton boton(String etiqueta, int estilo, Runnable accion) {
        MaterialButton boton = EstiloFlowControl.boton(this, etiqueta, estilo);
        boton.setOnClickListener(v -> accion.run());
        return boton;
    }

    private TextView texto(String etiqueta, int tamano) {
        TextView texto = new TextView(this);
        texto.setText(etiqueta);
        texto.setTextSize(tamano);
        return texto;
    }

    private LinearLayout columna(int margen) {
        LinearLayout columna = new LinearLayout(this);
        columna.setOrientation(LinearLayout.VERTICAL);
        int espacio = dp(margen);
        columna.setPadding(espacio, espacio, espacio, espacio);
        return columna;
    }

    private int dp(int valor) {
        return Math.round(valor * getResources().getDisplayMetrics().density);
    }
}
