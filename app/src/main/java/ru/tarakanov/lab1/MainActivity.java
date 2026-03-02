package ru.tarakanov.lab1;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final String STATE_CITY_POS = "STATE_CITY_POS";
    private static final String STATE_PERIOD_POS = "STATE_PERIOD_POS";
    private static final String STATE_SITE_ID = "STATE_SITE_ID";
    private static final String STATE_START_Y = "STATE_START_Y";
    private static final String STATE_START_M = "STATE_START_M";
    private static final String STATE_START_D = "STATE_START_D";
    private static final String STATE_LAST_LINK = "STATE_LAST_LINK";

    private Spinner spCity;
    private Spinner spPeriod;
    private TextView tvStartDate;
    private RadioGroup rgSite;
    private TextView tvLink;

    private int startYear;
    private int startMonth;
    private int startDay;

    private final String[] cities = new String[] {
            "Москва",
            "Санкт-Петербург",
            "Новосибирск",
            "Екатеринбург",
            "Казань",
            "Нижний Новгород",
            "Челябинск",
            "Самара",
            "Омск",
            "Ростов-на-Дону",
            "Уфа",
            "Красноярск",
            "Пермь",
            "Воронеж",
            "Волгоград"
    };

    private final String[] periods = new String[] { "День", "Неделя", "Месяц" };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        spCity = findViewById(R.id.spCity);
        spPeriod = findViewById(R.id.spPeriod);
        tvStartDate = findViewById(R.id.tvStartDate);
        rgSite = findViewById(R.id.rgSite);
        tvLink = findViewById(R.id.tvLink);

        Button btnPickDate = findViewById(R.id.btnPickDate);
        Button btnOpen = findViewById(R.id.btnOpen);

        ArrayAdapter<String> cityAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                cities
        );
        cityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCity.setAdapter(cityAdapter);

        ArrayAdapter<String> periodAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                periods
        );
        periodAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spPeriod.setAdapter(periodAdapter);

        Calendar c = Calendar.getInstance();
        startYear = c.get(Calendar.YEAR);
        startMonth = c.get(Calendar.MONTH);
        startDay = c.get(Calendar.DAY_OF_MONTH);

        if (savedInstanceState != null) {
            spCity.setSelection(savedInstanceState.getInt(STATE_CITY_POS, 0));
            spPeriod.setSelection(savedInstanceState.getInt(STATE_PERIOD_POS, 0));

            int siteId = savedInstanceState.getInt(STATE_SITE_ID, R.id.rbYandex);
            RadioButton rb = findViewById(siteId);
            if (rb != null) rb.setChecked(true);

            startYear = savedInstanceState.getInt(STATE_START_Y, startYear);
            startMonth = savedInstanceState.getInt(STATE_START_M, startMonth);
            startDay = savedInstanceState.getInt(STATE_START_D, startDay);

            tvLink.setText(savedInstanceState.getString(STATE_LAST_LINK, getString(R.string.link_preview)));
        }

        updateStartDateLabel();

        btnPickDate.setOnClickListener(v -> showDatePicker());

        btnOpen.setOnClickListener(v -> {
            String city = (String) spCity.getSelectedItem();
            int periodPos = spPeriod.getSelectedItemPosition();
            int siteId = rgSite.getCheckedRadioButtonId();

            String url = buildUrl(city, periodPos, siteId, startYear, startMonth, startDay);
            tvLink.setText(url);

            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.addCategory(Intent.CATEGORY_BROWSABLE);

            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivity(intent);
            } else {
                Toast.makeText(this, R.string.toast_no_browser, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putInt(STATE_CITY_POS, spCity.getSelectedItemPosition());
        outState.putInt(STATE_PERIOD_POS, spPeriod.getSelectedItemPosition());
        outState.putInt(STATE_SITE_ID, rgSite.getCheckedRadioButtonId());
        outState.putInt(STATE_START_Y, startYear);
        outState.putInt(STATE_START_M, startMonth);
        outState.putInt(STATE_START_D, startDay);
        outState.putString(STATE_LAST_LINK, tvLink.getText().toString());
        super.onSaveInstanceState(outState);
    }

    private void showDatePicker() {
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (DatePicker view, int year, int month, int dayOfMonth) -> {
                    startYear = year;
                    startMonth = month;
                    startDay = dayOfMonth;
                    updateStartDateLabel();
                },
                startYear,
                startMonth,
                startDay
        );
        dialog.show();
    }

    private void updateStartDateLabel() {
        String date = String.format(Locale.US, "%04d-%02d-%02d", startYear, startMonth + 1, startDay);
        tvStartDate.setText(getString(R.string.start_date) + ": " + date);
    }

    private String buildUrl(String city, int periodPos, int siteId, int y, int m0, int d) {
        String safeCity = Uri.encode(city);
        String startDate = String.format(Locale.US, "%04d-%02d-%02d", y, m0 + 1, d);

        String period;
        switch (periodPos) {
            case 1: period = "week"; break;
            case 2: period = "month"; break;
            default: period = "day"; break;
        }

        if (siteId == R.id.rbGismeteo) {
            return "https://www.gismeteo.ru/search/?query=" + safeCity
                    + "&period=" + Uri.encode(period)
                    + "&start=" + Uri.encode(startDate);
        } else {
            return "https://yandex.ru/pogoda/?city=" + safeCity
                    + "&period=" + Uri.encode(period)
                    + "&start=" + Uri.encode(startDate);
        }
    }
}