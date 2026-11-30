package com.example.flowertl.View;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.example.flowertl.Config.ClienteApi;
import com.example.flowertl.Controller.ControladorLogin;
import com.example.flowertl.R;

public class ActividadMenu extends PantallaFlowControl {
    private LinearLayout opciones;

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        ControladorLogin sesion = new ControladorLogin(this);
        if (!ClienteApi.tieneSesion()) {
            volverAlLogin();
            return;
        }
        setContentView(R.layout.activity_menu);
        opciones = findViewById(R.id.opcionesMenu);
        TextView titulo = findViewById(R.id.tituloMenu);
        titulo.setText(sesion.esCliente() ? "Mi cuenta" : "Menú principal");

        seccion(sesion.esCliente() ? "Compras" : "Operación");
        opcion(R.id.btnRegProducto, R.drawable.ic_ui_catalogo, "Catálogo de productos", ActividadCatalogo.class);
        opcion(R.id.btnCarrito, R.drawable.ic_ui_pedidos,
            sesion.esCliente() ? "Mi historial de pedidos" : "Gestión de pedidos", ActividadPedidos.class);

        if (!sesion.esCliente()) {
            opcion(R.id.btnRegCliente, R.drawable.ic_ui_cliente, "Registrar cliente", ActividadRegistrarCliente.class);
            if ("Administrador".equals(sesion.obtenerRolUsuarioLogueado())) {
                opcion(R.id.btnRegUsuario, R.drawable.ic_ui_usuarios, "Registrar usuario", ActividadRegistrarUsuario.class);
            }
        }

        seccion("Cuenta");
        opcion(R.id.btnPerfil, R.drawable.ic_ui_perfil, "Perfil", ActividadPerfilUsuario.class);
        opcion(R.id.btnAcercaDe, R.drawable.ic_ui_acerca, getString(R.string.titulo_acerca_de), ActividadAcercaDe.class);

        findViewById(R.id.btnCerrarSesion).setOnClickListener(v -> {
            sesion.cerrarSesion();
            volverAlLogin();
        });
    }

    private void seccion(String nombre) {
        TextView titulo = new TextView(this);
        titulo.setText(nombre);
        titulo.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_LabelLarge);
        titulo.setTextColor(getColor(R.color.rosa_oscuro));
        titulo.setAccessibilityHeading(true);
        int espacio = Math.round(12 * getResources().getDisplayMetrics().density);
        titulo.setPadding(0, espacio, 0, espacio / 2);
        opciones.addView(titulo);
    }

    private void opcion(int id, int icono, String nombre, Class<? extends Activity> destino) {
        View fila = getLayoutInflater().inflate(R.layout.item_menu, opciones, false);
        fila.setId(id);
        ImageView imagen = fila.findViewById(R.id.iconoOpcion);
        imagen.setImageResource(icono);
        TextView texto = fila.findViewById(R.id.textoOpcion);
        texto.setText(nombre);
        fila.setOnClickListener(v -> startActivity(new Intent(this, destino)));
        opciones.addView(fila);
    }

    private void volverAlLogin() {
        Intent intent = new Intent(this, ActividadLogin.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}