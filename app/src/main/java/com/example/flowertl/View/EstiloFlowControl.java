package com.example.flowertl.View;

import android.content.Context;
import android.content.res.ColorStateList;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import com.example.flowertl.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.shape.MaterialShapeDrawable;
import com.google.android.material.shape.ShapeAppearanceModel;

final class EstiloFlowControl {
    private EstiloFlowControl() { }

    static int dp(Context contexto, int valor) {
        return Math.round(valor * contexto.getResources().getDisplayMetrics().density);
    }

    static MaterialButton boton(Context contexto, String texto, int apariencia) {
        MaterialButton boton = new MaterialButton(contexto);
        boton.setGravity(android.view.Gravity.CENTER);
        boton.setMinWidth(0);
        boton.setInsetTop(0);
        boton.setInsetBottom(0);
        boton.setPadding(dp(contexto, 12), dp(contexto, 8), dp(contexto, 12), dp(contexto, 8));
        boton.setCornerRadius(dp(contexto, 14));
        boton.setMinHeight(dp(contexto, 48));
        boton.setAllCaps(false);
        boolean principal = apariencia == R.style.Widget_FlowControl_Button_Primary;
        boolean peligro = apariencia == R.style.Widget_FlowControl_Button_Danger;
        boton.setBackgroundTintList(principal ? contexto.getColorStateList(R.color.boton_primario)
            : ColorStateList.valueOf(contexto.getColor(peligro ? R.color.rojo_claro : R.color.white)));
        boton.setTextColor(contexto.getColor(principal ? R.color.white
            : peligro ? R.color.rojo_error : R.color.texto_principal));
        boton.setStrokeWidth(principal ? 0 : dp(contexto, 1));
        boton.setStrokeColor(ColorStateList.valueOf(contexto.getColor(peligro ? R.color.rojo_error : R.color.borde_campo)));
        boton.setText(texto);
        return boton;
    }

    static EditText campo(Context contexto) {
        EditText campo = new EditText(contexto);
        campo.setBackgroundResource(R.drawable.fondo_campo);
        campo.setBackgroundTintList(null);
        campo.setMinHeight(dp(contexto, 50));
        campo.setPadding(dp(contexto, 14), dp(contexto, 12), dp(contexto, 14), dp(contexto, 12));
        LinearLayout.LayoutParams margen = new LinearLayout.LayoutParams(-1, -2);
        margen.topMargin = dp(contexto, 4);
        margen.bottomMargin = dp(contexto, 10);
        campo.setLayoutParams(margen);
        return campo;
    }

    static Spinner selector(Context contexto) {
        Spinner selector = new Spinner(contexto, Spinner.MODE_DROPDOWN);
        selector.setPopupBackgroundResource(android.R.color.white);
        selector.setMinimumHeight(dp(contexto, 48));
        return selector;
    }

    static void agregarSelector(LinearLayout contenedor, Spinner selector) {
        Context contexto = contenedor.getContext();
        LinearLayout caja = new LinearLayout(contexto);
        caja.setBackgroundResource(R.drawable.fondo_campo);
        caja.setAddStatesFromChildren(true);
        caja.setPadding(dp(contexto, 10), 0, dp(contexto, 6), 0);
        LinearLayout.LayoutParams espacio = new LinearLayout.LayoutParams(-1, -2);
        espacio.topMargin = dp(contexto, 4);
        espacio.bottomMargin = dp(contexto, 10);
        contenedor.addView(caja, espacio);
        caja.addView(selector, new LinearLayout.LayoutParams(-1, -2));
    }

    static TextView titulo(Context contexto, String texto) {
        TextView titulo = new TextView(contexto);
        titulo.setText(texto);
        titulo.setTextAppearance(R.style.Widget_FlowControl_Pantalla_Titulo);
        titulo.setAccessibilityHeading(true);
        titulo.setPadding(0, dp(contexto, 8), 0, dp(contexto, 14));
        return titulo;
    }

    static MaterialAlertDialogBuilder dialogo(Context contexto) {
        return dialogo(contexto, false);
    }

    static MaterialAlertDialogBuilder dialogo(Context contexto, boolean peligro) {
        MaterialShapeDrawable fondo = new MaterialShapeDrawable(ShapeAppearanceModel.builder()
            .setAllCornerSizes(dp(contexto, 22)).build());
        fondo.setFillColor(ColorStateList.valueOf(contexto.getColor(R.color.white)));
        return new MaterialAlertDialogBuilder(contexto) {
            @Override
            public AlertDialog create() {
                AlertDialog dialogo = super.create();
                dialogo.setOnShowListener(v -> {
                    pintarBoton(dialogo.getButton(AlertDialog.BUTTON_POSITIVE),
                        peligro ? R.color.rojo_error : R.color.rosa_oscuro);
                    pintarBoton(dialogo.getButton(AlertDialog.BUTTON_NEGATIVE), R.color.texto_secundario);
                    pintarBoton(dialogo.getButton(AlertDialog.BUTTON_NEUTRAL), R.color.texto_secundario);
                });
                return dialogo;
            }
        }.setBackground(fondo);
    }

    private static void pintarBoton(Button boton, int color) {
        if (boton == null) return;
        boton.setAllCaps(false);
        boton.setTextColor(boton.getContext().getColor(color));
    }
}