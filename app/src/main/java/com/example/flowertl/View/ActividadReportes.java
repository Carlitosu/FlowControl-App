package com.example.flowertl.View;

import android.app.DatePickerDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.example.flowertl.Config.ClienteApi;
import com.example.flowertl.Config.RespuestaCallback;
import com.example.flowertl.Empty.ReporteVentas;
import com.example.flowertl.R;
import com.google.android.material.button.MaterialButton;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

public class ActividadReportes extends AppCompatActivity {
    private static final String[] PERIODOS = {"dia", "semana", "mes"};
    private final Calendar fecha = Calendar.getInstance(TimeZone.getTimeZone("America/Tegucigalpa"));
    private Spinner periodo;
    private LinearLayout resultados;
    private int consulta;

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(getColor(R.color.gris_fondo));
        LinearLayout pantalla = new LinearLayout(this);
        pantalla.setOrientation(LinearLayout.VERTICAL);
        int margen = Math.round(16 * getResources().getDisplayMetrics().density);
        pantalla.setPadding(margen, margen, margen, margen);
        ViewCompat.setOnApplyWindowInsetsListener(scroll, (vista, insets) -> {
            androidx.core.graphics.Insets barras = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            vista.setPadding(barras.left, barras.top, barras.right, barras.bottom);
            return insets;
        });
        scroll.addView(pantalla);
        TextView titulo = texto("Reportes de ventas", 22);
        titulo.setTextColor(Color.WHITE);
        titulo.setBackgroundColor(getColor(R.color.rosa_primario));
        titulo.setPadding(margen, margen, margen, margen);
        pantalla.addView(titulo);

        periodo = new Spinner(this);
        ArrayAdapter<String> periodos = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item,
            new String[]{"Diario", "Semanal", "Mensual"});
        periodos.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        periodo.setAdapter(periodos);
        pantalla.addView(periodo);
        MaterialButton elegirFecha = new MaterialButton(this);
        elegirFecha.setText(fechaSeleccionada());
        elegirFecha.setOnClickListener(v -> new DatePickerDialog(this, (vista, anio, mes, dia) -> {
            fecha.set(anio, mes, dia);
            elegirFecha.setText(fechaSeleccionada());
            cargar();
        }, fecha.get(Calendar.YEAR), fecha.get(Calendar.MONTH), fecha.get(Calendar.DAY_OF_MONTH)).show());
        pantalla.addView(elegirFecha);
        resultados = new LinearLayout(this);
        resultados.setOrientation(LinearLayout.VERTICAL);
        pantalla.addView(resultados);
        MaterialButton regresar = new MaterialButton(this);
        regresar.setText("Volver a pedidos");
        regresar.setOnClickListener(v -> finish());
        pantalla.addView(regresar);
        setContentView(scroll);
        periodo.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> padre, View vista, int posicion, long id) {
                cargar();
            }

            public void onNothingSelected(AdapterView<?> padre) { }
        });
    }

    private String fechaSeleccionada() {
        SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        formato.setTimeZone(fecha.getTimeZone());
        return formato.format(fecha.getTime());
    }

    private void cargar() {
        int solicitud = ++consulta;
        resultados.removeAllViews();
        resultados.addView(texto("Consultando ventas…", 17));
        ClienteApi.ejecutar(ClienteApi.obtenerServicio().obtenerVentas(ClienteApi.parametros(
            "periodo", PERIODOS[periodo.getSelectedItemPosition()], "fecha", fechaSeleccionada())),
            new RespuestaCallback<ReporteVentas>() {
                public void onExito(ReporteVentas reporte) {
                    if (!vigente(solicitud)) return;
                    resultados.removeAllViews();
                    resultados.addView(texto(reporte.desde + " al " + reporte.hasta, 16));
                    resultados.addView(texto(String.format(Locale.US, "Total vendido: L. %.2f", reporte.total), 21));
                    resultados.addView(texto("Pedidos entregados: " + reporte.pedidos, 17));
                    if (reporte.productos.isEmpty()) {
                        resultados.addView(texto("No hay ventas en este período", 16));
                        return;
                    }
                    resultados.addView(texto("Arreglos más vendidos", 19));
                    for (ReporteVentas.ProductoVendido producto : reporte.productos) {
                        resultados.addView(texto(String.format(Locale.US, "%s · %d unidades · L. %.2f",
                            producto.nombre, producto.unidades, producto.monto), 16));
                    }
                }

                public void onError(String mensaje) {
                    if (!vigente(solicitud)) return;
                    resultados.removeAllViews();
                    resultados.addView(texto(mensaje, 16));
                    MaterialButton reintentar = new MaterialButton(ActividadReportes.this);
                    reintentar.setText("Reintentar");
                    reintentar.setOnClickListener(v -> cargar());
                    resultados.addView(reintentar);
                }
            });
    }

    private boolean vigente(int solicitud) {
        return solicitud == consulta && !isFinishing() && !isDestroyed();
    }

    private TextView texto(String contenido, int tamano) {
        TextView vista = new TextView(this);
        vista.setText(contenido);
        vista.setTextSize(tamano);
        return vista;
    }
}
