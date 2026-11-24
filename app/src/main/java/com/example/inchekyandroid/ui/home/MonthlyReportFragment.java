package com.example.inchekyandroid.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.inchekyandroid.R;
import com.example.inchekyandroid.data.repository.ApiRepository;
import com.example.inchekyandroid.databinding.ActivityMonthlyReportBinding;
import com.google.android.material.card.MaterialCardView;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MonthlyReportFragment extends Fragment {
    private ActivityMonthlyReportBinding binding;
    private ResourceViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = ActivityMonthlyReportBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(this).get(ResourceViewModel.class);
        configurePeriod();
        binding.btnReportLoad.setOnClickListener(ignored -> loadReport());
        loadReport();
    }

    private void configurePeriod() {
        List<String> months = new ArrayList<>();
        for (int month = 1; month <= 12; month++) {
            months.add(String.format(Locale.getDefault(), "%02d", month));
        }
        binding.spReportMonth.setAdapter(new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_dropdown_item, months));

        LocalDate today = LocalDate.now();
        List<Integer> years = new ArrayList<>();
        for (int year = today.getYear() - 5; year <= today.getYear() + 1; year++) {
            years.add(year);
        }
        binding.spReportYear.setAdapter(new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_dropdown_item, years));
        binding.spReportMonth.setSelection(today.getMonthValue() - 1);
        binding.spReportYear.setSelection(years.indexOf(today.getYear()));
    }

    private void loadReport() {
        int month = binding.spReportMonth.getSelectedItemPosition() + 1;
        int year = (Integer) binding.spReportYear.getSelectedItem();
        binding.reportLoading.setVisibility(View.VISIBLE);
        binding.reportScroll.setVisibility(View.GONE);
        viewModel.monthlyReport(year, month, new ApiRepository.ResultCallback<JsonElement>() {
            @Override
            public void onSuccess(JsonElement result) {
                if (!isAdded() || binding == null) return;
                binding.reportLoading.setVisibility(View.GONE);
                binding.reportScroll.setVisibility(View.VISIBLE);
                renderReport(result);
            }

            @Override
            public void onError(String message) {
                if (!isAdded() || binding == null) return;
                binding.reportLoading.setVisibility(View.GONE);
                binding.reportScroll.setVisibility(View.VISIBLE);
                binding.reportContent.removeAllViews();
                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
                TextView error = new TextView(requireContext());
                error.setText(message);
                error.setTextColor(requireContext().getColor(R.color.danger));
                binding.reportContent.addView(error);
            }
        });
    }

    private void renderReport(JsonElement element) {
        binding.reportContent.removeAllViews();
        if (element == null || !element.isJsonObject()) {
            addText(getString(R.string.resource_invalid_response), R.color.danger);
            return;
        }
        JsonObject report = element.getAsJsonObject();
        addSection(getString(R.string.monthly_report_title),
                new String[][]{
                        {getString(R.string.monthly_report_subtotal), decimal(report, "subtotalVentas")},
                        {getString(R.string.monthly_report_discounts), decimal(report, "descuentosVentas")},
                        {getString(R.string.monthly_report_income), decimal(report, "ingresosVentas")},
                        {getString(R.string.monthly_report_cost), decimal(report, "costoMercanciaVendida")},
                        {getString(R.string.monthly_report_gross_profit), decimal(report, "utilidadBruta")},
                        {getString(R.string.monthly_report_operating_expenses), decimal(report, "gastosOperativos")},
                        {getString(R.string.monthly_report_net_profit), decimal(report, "utilidadNeta")},
                        {getString(R.string.monthly_report_inventory), decimal(report, "comprasInventario")}
                });
        addCollection(getString(R.string.monthly_report_sales), report.get("ventas"));
        addCollection(getString(R.string.monthly_report_supplies), report.get("abastecimientos"));
        addCollection(getString(R.string.monthly_report_expenses), report.get("gastos"));
    }

    private void addSection(String title, String[][] rows) {
        MaterialCardView card = reportCard();
        LinearLayout content = cardContent();
        addHeading(content, title);
        for (String[] row : rows) {
            addRow(content, row[0], row[1]);
        }
        card.addView(content);
        binding.reportContent.addView(card);
    }

    private void addCollection(String title, JsonElement value) {
        MaterialCardView card = reportCard();
        LinearLayout content = cardContent();
        addHeading(content, title);
        if (value == null || !value.isJsonArray() || value.getAsJsonArray().isEmpty()) {
            addRow(content, getString(R.string.monthly_report_empty), "");
        } else {
            JsonArray items = value.getAsJsonArray();
            for (JsonElement item : items) {
                if (!item.isJsonObject()) continue;
                JsonObject object = item.getAsJsonObject();
                addRow(content, collectionName(object), collectionAmount(object));
            }
        }
        card.addView(content);
        binding.reportContent.addView(card);
    }

    private String collectionName(JsonObject object) {
        for (String key : new String[]{"descripcion", "cliente", "proveedor", "categoria"}) {
            if (object.has(key) && !object.get(key).isJsonNull()) {
                String name = object.get(key).getAsString();
                if (!name.trim().isEmpty()) return name;
            }
        }
        if (object.has("id")) return "#" + object.get("id").getAsString();
        return getString(R.string.resource_detail_record);
    }

    private String collectionAmount(JsonObject object) {
        for (String key : new String[]{"total", "monto", "subtotal", "utilidadBruta"}) {
            if (object.has(key) && !object.get(key).isJsonNull()) {
                return money(object.get(key).getAsBigDecimal());
            }
        }
        return "";
    }

    private String decimal(JsonObject report, String key) {
        JsonElement value = report.get(key);
        if (value == null || value.isJsonNull()) return money(BigDecimal.ZERO);
        return money(value.getAsBigDecimal());
    }

    private String money(BigDecimal value) {
        Locale locale = new Locale.Builder().setLanguage("es").setRegion("MX").build();
        return NumberFormat.getCurrencyInstance(locale).format(value);
    }

    private MaterialCardView reportCard() {
        MaterialCardView card = new MaterialCardView(requireContext());
        card.setCardBackgroundColor(requireContext().getColor(R.color.surface));
        card.setRadius(getResources().getDimension(R.dimen.card_corner_radius));
        card.setCardElevation(getResources().getDimension(R.dimen.card_elevation));
        card.setStrokeWidth(getResources().getDimensionPixelSize(R.dimen.card_stroke_width));
        card.setStrokeColor(requireContext().getColor(R.color.line));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = getResources().getDimensionPixelSize(R.dimen.space_3);
        card.setLayoutParams(params);
        return card;
    }

    private LinearLayout cardContent() {
        LinearLayout content = new LinearLayout(requireContext());
        content.setOrientation(LinearLayout.VERTICAL);
        int padding = getResources().getDimensionPixelSize(R.dimen.space_4);
        content.setPadding(padding, padding, padding, padding);
        return content;
    }

    private void addHeading(LinearLayout parent, String title) {
        TextView heading = new TextView(requireContext());
        heading.setText(title);
        heading.setTextColor(requireContext().getColor(R.color.ink));
        heading.setTextSize(18);
        heading.setTypeface(null, android.graphics.Typeface.BOLD);
        heading.setPadding(0, 0, 0, getResources().getDimensionPixelSize(R.dimen.space_2));
        parent.addView(heading);
    }

    private void addRow(LinearLayout parent, String label, String value) {
        TextView row = new TextView(requireContext());
        row.setText(value.isEmpty() ? label : label + "\n" + value);
        row.setTextColor(requireContext().getColor(R.color.muted_on_soft));
        row.setPadding(0, getResources().getDimensionPixelSize(R.dimen.space_1),
                0, getResources().getDimensionPixelSize(R.dimen.space_1));
        parent.addView(row);
    }

    private void addText(String text, int color) {
        TextView view = new TextView(requireContext());
        view.setText(text);
        view.setTextColor(requireContext().getColor(color));
        binding.reportContent.addView(view);
    }

    @Override
    public void onDestroyView() {
        binding = null;
        super.onDestroyView();
    }
}
