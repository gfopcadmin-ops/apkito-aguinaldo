package com.apkito.aguinaldo;

import android.app.Activity;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.apkito.uikit.Ui;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Aguinaldo y Finiquito (México) — aguinaldo proporcional (LFT art. 87: 15 días),
 * vacaciones y prima vacacional (LFT art. 76 y 80) y estimación de finiquito por renuncia.
 */
public class MainActivity extends Activity {
    private static final int C1 = 0xFF5B4BE8, C2 = 0xFF9F8CF7;
    private static final int DARK = 0xFF1B1648, LIME = 0xFFC7F464, SOFT = 0xFFC9C5F5;
    private static final long DAY = 86400000L;

    private Ui ui;
    private EditText salario, ingreso, corte;
    private final TextView[] modeChips = new TextView[2];
    private int mode = 0; // 0 aguinaldo, 1 finiquito
    private LinearLayout out;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        ui = new Ui(this);
        ui.statusBar(C1);
        LinearLayout root = ui.col();
        root.addView(ui.hero("APKito · Nómina de México", "Aguinaldo y Finiquito",
                "Calcula tu aguinaldo proporcional, las vacaciones y prima vacacional, y estima tu finiquito por renuncia según la LFT.", C1, C2));
        LinearLayout body = ui.body();
        root.addView(body);

        LinearLayout form = ui.card();
        form.addView(ui.tv("¿Qué quieres calcular?", 13, ui.muted, false));
        LinearLayout mr = ui.row();
        String[] ms = {"Aguinaldo", "Finiquito (renuncia)"};
        for (int i = 0; i < 2; i++) {
            final int idx = i;
            TextView c = ui.chip(ms[i], i == 0, C1);
            c.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { mode = idx; paint(); } });
            modeChips[i] = c;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = ui.dp(8); lp.topMargin = ui.dp(8);
            mr.addView(c, lp);
        }
        form.addView(mr);

        form.addView(ui.tv("Salario mensual bruto (MXN)", 13, ui.muted, false), ui.match(14));
        salario = (EditText) ui.input("Ej.: 18.000", false);
        form.addView(salario, ui.match(6));

        LinearLayout row = ui.row();
        LinearLayout c1 = ui.col(), c2 = ui.col();
        c1.addView(ui.tv("Fecha de ingreso", 13, ui.muted, false));
        ingreso = (EditText) ui.input("dd/mm/aaaa", false);
        c1.addView(ingreso, ui.match(6));
        c2.addView(ui.tv("Fecha de corte", 13, ui.muted, false));
        corte = (EditText) ui.input("dd/mm/aaaa", false);
        Calendar now = Calendar.getInstance();
        corte.setText(String.format(Locale.US, "%02d/%02d/%04d", now.get(Calendar.DAY_OF_MONTH), now.get(Calendar.MONTH) + 1, now.get(Calendar.YEAR)));
        c2.addView(corte, ui.match(6));
        LinearLayout.LayoutParams l1 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        l1.rightMargin = ui.dp(10);
        row.addView(c1, l1);
        row.addView(c2, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        form.addView(row, ui.match(6));
        body.addView(form);

        TextView calc = ui.button("Calcular", C1, C2);
        calc.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { calc(); } });
        body.addView(calc);

        out = ui.col();
        body.addView(out);

        LinearLayout rules = ui.card();
        rules.addView(ui.tv("Cómo se calcula (Ley Federal del Trabajo)", 16, ui.ink, true));
        rules.addView(ui.kv("Aguinaldo mínimo", "15 días de salario por año", ui.ink, true));
        rules.addView(ui.kv("Salario diario", "salario mensual ÷ 30", ui.ink, false));
        rules.addView(ui.kv("Vacaciones (art. 76)", "12 días el 1.er año; +2 cada año hasta el 5.º; después +2 cada 5 años", ui.ink, false));
        rules.addView(ui.kv("Prima vacacional (art. 80)", "25 % del salario de los días de vacaciones", ui.ink, false));
        rules.addView(ui.tv("El aguinaldo se paga antes del 20 de diciembre. Si trabajaste menos de un año, se paga la parte proporcional por días laborados en el año calendario. El finiquito por renuncia voluntaria incluye salario devengado, aguinaldo proporcional, vacaciones no disfrutadas y prima vacacional; no incluye indemnización ni prima de antigüedad (esta última puede aplicar en algunos casos). Es una estimación: pueden existir ajustes por topes, prestaciones superiores a la ley o normativa local.", 12.5f, ui.muted, false), ui.match(10));
        body.addView(rules);

        TextView foot = ui.tv("Hecho por APKito · estimación educativa, no sustituye una liquidación oficial.", 12, ui.muted, false);
        foot.setPadding(0, ui.dp(14), 0, 0);
        body.addView(foot);

        setContentView(ui.scroll(root));
        paint();
    }

    private void paint() {
        for (int i = 0; i < 2; i++) {
            boolean on = i == mode;
            modeChips[i].setTextColor(on ? 0xFFFFFFFF : ui.ink);
            modeChips[i].setBackground(on ? ui.rd(C1, 20) : ui.rdStroke(ui.card, 20, ui.line, 1.2f));
            modeChips[i].setTypeface(on ? Ui.heavy() : Typeface.DEFAULT);
        }
    }

    private void kv(LinearLayout box, String k, String v, int col, boolean bold) {
        LinearLayout r = ui.row();
        r.setPadding(0, ui.dp(6), 0, ui.dp(6));
        r.addView(ui.tv(k, 13.5f, SOFT, false), ui.weight(1f));
        TextView c = ui.tv(v, 14.5f, col, bold);
        c.setGravity(Gravity.END);
        r.addView(c);
        box.addView(r);
    }

    private static Calendar parseDate(String s) {
        try {
            SimpleDateFormat f = new SimpleDateFormat("dd/MM/yyyy", Locale.US);
            f.setLenient(false);
            f.setTimeZone(TimeZone.getTimeZone("UTC"));
            Calendar c = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            c.setTime(f.parse(s.trim()));
            return c;
        } catch (Exception e) {
            return null;
        }
    }

    /** Días de vacaciones de la tabla del art. 76 LFT según años cumplidos de servicio. */
    private static int vac(int anios) {
        if (anios <= 0) return 12;
        int[] t = {12, 14, 16, 18, 20, 22, 22, 22, 22, 22, 24, 24, 24, 24, 24, 26, 26, 26, 26, 26, 28, 28, 28, 28, 28, 30, 30, 30, 30, 30};
        return anios <= 30 ? t[anios - 1] : 32;
    }

    private static boolean before(Calendar a, Calendar b) {
        return a.getTimeInMillis() < b.getTimeInMillis();
    }

    private void calc() {
        out.removeAllViews();
        double sueldo = Ui.parse(salario.getText().toString());
        if (!(sueldo > 0) || sueldo > 1e9) { ui.toast("Introduce un salario mensual válido (ej.: 18.000)"); return; }
        Calendar ing = parseDate(ingreso.getText().toString());
        Calendar cor = parseDate(corte.getText().toString());
        if (ing == null) { ui.toast("Fecha de ingreso inválida: usa dd/mm/aaaa"); return; }
        if (cor == null) { ui.toast("Fecha de corte inválida: usa dd/mm/aaaa"); return; }
        if (before(cor, ing)) { ui.toast("La fecha de corte debe ser posterior al ingreso"); return; }

        long ingMs = ing.getTimeInMillis(), corMs = cor.getTimeInMillis();
        double sd = sueldo / 30.0;

        // Años cumplidos y último aniversario
        int anios = 0;
        Calendar aniv = (Calendar) ing.clone();
        for (int i = 0; i < 80; i++) {
            Calendar n = (Calendar) aniv.clone();
            n.add(Calendar.YEAR, 1);
            if (n.getTimeInMillis() <= corMs) { anios++; aniv = n; } else break;
        }
        long anivMs = aniv.getTimeInMillis();
        long diasAnioServ = (corMs - anivMs) / DAY + 1;
        double frac = Math.min(1.0, diasAnioServ / 365.0);
        int vacBase = vac(anios);
        double vacDias = vacBase * frac;

        // Aguinaldo proporcional: días laborados dentro del año calendario del corte
        int y = cor.get(Calendar.YEAR);
        Calendar ene1 = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        ene1.clear();
        ene1.set(y, Calendar.JANUARY, 1);
        long start = Math.max(ingMs, ene1.getTimeInMillis());
        long diasAguinaldo = Math.max(0, (corMs - start) / DAY + 1);
        double aguinaldo = sd * 15.0 * diasAguinaldo / 365.0;
        double aguinaldoCompleto = sd * 15.0;

        double vacPago = sd * vacDias;
        double prima = vacPago * 0.25;

        if (mode == 0) {
            LinearLayout panel = ui.panel(DARK, 26, 18);
            panel.setLayoutParams(ui.match(16));
            panel.addView(ui.tv("AGUINALDO PROPORCIONAL (antes de impuestos)", 11.5f, SOFT, true));
            panel.addView(ui.tv(Ui.brl(aguinaldo), 36, LIME, true), ui.match(2));
            panel.addView(ui.divider());
            kv(panel, "Salario diario (mensual ÷ 30)", Ui.brl(sd), 0xFFFFFFFF, false);
            kv(panel, "Días trabajados en " + y, String.valueOf(diasAguinaldo), 0xFFFFFFFF, false);
            kv(panel, "Antigüedad", anios + (anios == 1 ? " año" : " años"), 0xFFFFFFFF, false);
            kv(panel, "Aguinaldo anual completo (15 días)", Ui.brl(aguinaldoCompleto), 0xFFFFFFFF, false);
            panel.addView(ui.tv("Se calcula como: salario diario × 15 × días laborados en el año ÷ 365. El patrón lo paga antes del 20 de diciembre.", 12, SOFT, false), ui.match(10));
            out.addView(panel);

            LinearLayout vc = ui.card();
            vc.addView(ui.tv("Además, te corresponderían de vacaciones", 15.5f, ui.ink, true));
            vc.addView(ui.kv("Días de vacaciones proporcionales", Ui.num(vacDias, 1) + " días", ui.ink, true));
            vc.addView(ui.kv("Pago de vacaciones", Ui.brl(vacPago), ui.ink, true));
            vc.addView(ui.kv("Prima vacacional (25 %)", Ui.brl(prima), ui.ink, true));
            vc.addView(ui.tv("Días de vacaciones que corresponden por año según tu antigüedad: " + vacBase + ". Si no has tomado vacaciones, te las deben pagar al terminar la relación laboral.", 12, ui.muted, false), ui.match(8));
            out.addView(vc);
        } else {
            double diasMes = cor.get(Calendar.DAY_OF_MONTH);
            double salarioDevengado = sd * diasMes;
            double total = salarioDevengado + aguinaldo + vacPago + prima;
            LinearLayout panel = ui.panel(DARK, 26, 18);
            panel.setLayoutParams(ui.match(16));
            panel.addView(ui.tv("FINIQUITO ESTIMADO (antes de impuestos)", 11.5f, SOFT, true));
            panel.addView(ui.tv(Ui.brl(total), 34, LIME, true), ui.match(2));
            panel.addView(ui.divider());
            kv(panel, "Salario devengado (" + (int) diasMes + " días del mes)", Ui.brl(salarioDevengado), 0xFFFFFFFF, false);
            kv(panel, "Aguinaldo proporcional (" + diasAguinaldo + " días)", Ui.brl(aguinaldo), 0xFFFFFFFF, false);
            kv(panel, "Vacaciones proporcionales (" + Ui.num(vacDias, 1) + " días)", Ui.brl(vacPago), 0xFFFFFFFF, false);
            kv(panel, "Prima vacacional (25 %)", Ui.brl(prima), 0xFFFFFFFF, false);
            kv(panel, "Total estimado", Ui.brl(total), LIME, true);
            panel.addView(ui.tv("Renuncia voluntaria: incluye salario, aguinaldo, vacaciones y prima vacacional. No incluye indemnización constitucional.", 12, SOFT, false), ui.match(10));
            out.addView(panel);

            LinearLayout vc = ui.card();
            vc.addView(ui.tv("Detalle de tu antigüedad", 15.5f, ui.ink, true));
            vc.addView(ui.kv("Antigüedad al corte", anios + (anios == 1 ? " año" : " años") + " y " + diasAnioServ + " días", ui.ink, true));
            vc.addView(ui.kv("Salario diario", Ui.brl(sd), ui.ink, true));
            vc.addView(ui.kv("Días de vacaciones por año", String.valueOf(vacBase), ui.ink, true));
            out.addView(vc);
        }
        out.requestFocus();
    }
}
