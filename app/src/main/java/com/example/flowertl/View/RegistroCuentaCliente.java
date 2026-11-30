package com.example.flowertl.View;

import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import com.example.flowertl.Config.IdRegistro;
import com.example.flowertl.Config.RespuestaCallback;
import com.example.flowertl.Model.ModeloUsuario;
import com.example.flowertl.R;

final class RegistroCuentaCliente {
    private final ActividadLogin actividad;

    RegistroCuentaCliente(ActividadLogin actividad) {
        this.actividad = actividad;
    }

    void abrir() {
        ScrollView scroll = new ScrollView(actividad);
        LinearLayout campos = new LinearLayout(actividad);
        campos.setOrientation(LinearLayout.VERTICAL);
        int margen = Math.round(24 * actividad.getResources().getDisplayMetrics().density);
        campos.setPadding(margen, margen / 2, margen, margen / 2);
        scroll.addView(campos);
        int texto = InputType.TYPE_CLASS_TEXT;
        EditText nombre = agregar(campos, "Nombre completo", texto | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        EditText identidad = agregar(campos, "Identidad", texto);
        EditText telefono = agregar(campos, "Teléfono (opcional)", InputType.TYPE_CLASS_PHONE);
        EditText correo = agregar(campos, "Correo", texto | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        EditText usuario = agregar(campos, "Nombre de usuario", texto);
        EditText clave = agregar(campos, "Contraseña (mínimo 8 caracteres)", texto | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        AlertDialog dialogo = EstiloFlowControl.dialogo(actividad)
            .setTitle(R.string.crear_cuenta_cliente)
            .setView(scroll)
            .setNegativeButton(R.string.btn_cancelar, null)
            .setPositiveButton("Crear cuenta", null)
            .show();
        Button guardar = dialogo.getButton(AlertDialog.BUTTON_POSITIVE);
        Button cancelar = dialogo.getButton(AlertDialog.BUTTON_NEGATIVE);
        guardar.setOnClickListener(v -> {
            guardar.setEnabled(false);
            cancelar.setEnabled(false);
            dialogo.setCancelable(false);
            new ModeloUsuario().registrarCliente(valor(usuario), valor(clave), valor(nombre), valor(correo),
                valor(identidad), valor(telefono), new RespuestaCallback<IdRegistro>() {
                    public void onExito(IdRegistro resultado) {
                        if (actividad.isFinishing() || actividad.isDestroyed()) return;
                        actividad.txtNombreUsuario.setText(valor(usuario));
                        actividad.txtContrasena.setText("");
                        dialogo.dismiss();
                        mostrar("Cuenta creada. Ya puedes iniciar sesión");
                    }

                    public void onError(String mensaje) {
                        if (actividad.isFinishing() || actividad.isDestroyed()) return;
                        guardar.setEnabled(true);
                        cancelar.setEnabled(true);
                        dialogo.setCancelable(true);
                        mostrar(mensaje);
                    }
                });
        });
    }

    private EditText agregar(LinearLayout campos, String etiqueta, int tipo) {
        EditText campo = EstiloFlowControl.campo(actividad);
        android.widget.TextView rotulo = new android.widget.TextView(actividad);
        rotulo.setText(etiqueta);
        campo.setId(android.view.View.generateViewId());
        rotulo.setLabelFor(campo.getId());
        campos.addView(rotulo);
        campo.setInputType(tipo);
        campo.setSingleLine(true);
        campos.addView(campo);
        return campo;
    }

    private String valor(EditText campo) {
        return campo.getText().toString().trim();
    }

    private void mostrar(String mensaje) {
        Toast.makeText(actividad, mensaje, Toast.LENGTH_LONG).show();
    }
}
