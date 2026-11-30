package com.example.flowertl.View;

import android.view.View;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import com.example.flowertl.Config.ClienteApi;
import com.example.flowertl.Config.RespuestaCallback;
import com.example.flowertl.Empty.ReporteVentas;
import com.example.flowertl.R;
import com.google.android.material.button.MaterialButton;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

public class ActividadReportes extends PantallaFlowControl {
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
        scroll.addView(pantalla);
        TextView titulo = EstiloFlowControl.titulo(this, "Reportes de ventas");
        pantalla.addView(titulo);

        periodo = EstiloFlowControl.selector(this);
        ArrayAdapter<String> periodos = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item,
            new String[]{"Diario", "Semanal", "Mensual"});
        periodos.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        periodo.setAdapter(periodos);
        EstiloFlowControl.agregarSelector(pantalla, periodo);
        MaterialButton elegirFecha = EstiloFlowControl.boton(this, "", R.style.Widget_FlowControl_Button_Secondary);
        elegirFecha.setText(fechaSeleccionada());
        elegirFecha.setOnClickListener(v -> new DatePickerDialog(this, (vista, anio, mes, dia) -> {
            fecha.set(anio, mes, dia);
            elegirFecha.setText(fechaSeleccionada());
            cargar();
        }, fecha.get(Calendar.YEAR), fecha.get(Calendar.MONTH), fecha.get(Calendar.DAY_OF_MONTH)).show());
        pantalla.addView(elegirFecha);
        resultados = new LinearLayout(this);
        resultados.setOrientation(LinearLayout.VERTICAL);
        com.google.android.material.card.MaterialCardView tarjeta = new com.google.android.material.card.MaterialCardView(this);
        resultados.setPadding(margen, margen, margen, margen);
        LinearLayout.LayoutParams espacio = new LinearLayout.LayoutParams(-1, -2);
        espacio.topMargin = margen;
        espacio.bottomMargin = margen;
        pantalla.addView(tarjeta, espacio);
        tarjeta.addView(resultados);
        MaterialButton regresar = EstiloFlowControl.boton(this, "Volver a pedidos", R.style.Widget_FlowControl_Button_Secondary);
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
                    TextView total = EstiloFlowControl.titulo(ActividadReportes.this,
                        String.format(Locale.US, "Total vendido: L. %.2f", reporte.total));
                    resultados.addView(total);
                    resultados.addView(texto("Pedidos entregados: " + reporte.pedidos, 17));
                    if (reporte.productos.isEmpty()) {
                        resultados.addView(texto("No hay ventas en este período", 16));
                        return;
                    }
                    resultados.addView(EstiloFlowControl.titulo(ActividadReportes.this, "Arreglos más vendidos"));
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
