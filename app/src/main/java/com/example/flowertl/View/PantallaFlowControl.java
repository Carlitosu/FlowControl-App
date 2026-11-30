package com.example.flowertl.View;

import android.view.View;
import android.view.ViewGroup;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

abstract class PantallaFlowControl extends AppCompatActivity {
    @Override
    protected void onCreate(android.os.Bundle estado) {
        super.onCreate(estado);
        androidx.core.view.WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
    }

    @Override
    public void onContentChanged() {
        super.onContentChanged();
        ViewGroup contenido = findViewById(android.R.id.content);
        if (contenido == null || contenido.getChildCount() == 0) return;
        View pantalla = contenido.getChildAt(0);
        int izquierda = pantalla.getPaddingLeft();
        int arriba = pantalla.getPaddingTop();
        int derecha = pantalla.getPaddingRight();
        int abajo = pantalla.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(pantalla, (vista, insets) -> {
            Insets borde = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                | WindowInsetsCompat.Type.displayCutout() | WindowInsetsCompat.Type.ime());
            vista.setPadding(izquierda + borde.left, arriba + borde.top,
                derecha + borde.right, abajo + borde.bottom);
            return insets;
        });
        ViewCompat.requestApplyInsets(pantalla);
    }
}