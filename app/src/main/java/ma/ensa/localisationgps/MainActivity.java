package ma.ensa.localisationgps;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.BatteryManager;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private static final int PERMISSION_CODE = 777;
    private static final long UPDATE_INTERVAL = 30000;
    private static final float UPDATE_DISTANCE = 100;

    // UI
    private TextView tvLat, tvLon, tvAccuracy, tvAlt, tvCount, tvLastSend, tvBattery, tvLastUpdate, tvDeviceId;
    private Chip chipStatus;
    private MaterialButton btnSend, btnMap;

    // Services
    private LocationManager locationManager;
    private String deviceId;
    private Location currentLocation;
    private int sendCount = 0;
    private String lastSendTime = "---";

    private final String SERVER_URL = "http://192.168.240.66/localisation/createPosition.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // S'assurer que le contenu respecte les zones système (status bar visible)
        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);

        setContentView(R.layout.activity_main);

        initViews();
        initServices();
        checkPermissions();
        updateBatteryStatus();
    }

    private void initViews() {
        tvLat = findViewById(R.id.tvLat);
        tvLon = findViewById(R.id.tvLon);
        tvAccuracy = findViewById(R.id.tvAccuracy);
        tvAlt = findViewById(R.id.tvAlt);
        tvCount = findViewById(R.id.tvCount);
        tvLastSend = findViewById(R.id.tvLastSend);
        tvBattery = findViewById(R.id.tvBattery);
        tvLastUpdate = findViewById(R.id.tvLastUpdate);
        tvDeviceId = findViewById(R.id.tvDeviceId);
        chipStatus = findViewById(R.id.chipStatus);
        btnSend = findViewById(R.id.btnSendData);
        btnMap = findViewById(R.id.btnViewMap);

        btnSend.setOnClickListener(v -> sendLocationManually());
        btnMap.setOnClickListener(v -> startActivity(new Intent(this, MapsActivity.class)));

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
        }
    }

    private void initServices() {
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        deviceId = fetchUniqueDeviceId();
        tvDeviceId.setText(deviceId);
    }

    private void checkPermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    PERMISSION_CODE);
        } else {
            startLocationTracking();
        }
    }

    private void startLocationTracking() {
        if (locationManager == null) return;

        if (!locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            showGpsDialog();
            updateGpsStatus(false);
            return;
        }

        updateGpsStatus(true);
        try {
            locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    UPDATE_INTERVAL,
                    UPDATE_DISTANCE,
                    locationListener
            );
        } catch (SecurityException e) {
            updateGpsStatus(false);
        }
    }

    private final LocationListener locationListener = new LocationListener() {
        @Override
        public void onLocationChanged(@NonNull Location location) {
            currentLocation = location;
            updateDisplay(location);
            sendToServer(location);
        }

        @Override
        public void onProviderDisabled(@NonNull String provider) {
            if (provider.equals(LocationManager.GPS_PROVIDER)) {
                updateGpsStatus(false);
                showGpsDialog();
            }
        }

        @Override
        public void onProviderEnabled(@NonNull String provider) {
            if (provider.equals(LocationManager.GPS_PROVIDER)) {
                updateGpsStatus(true);
            }
        }

        @Override
        public void onStatusChanged(String provider, int status, Bundle extras) {}
    };

    private void updateDisplay(Location location) {
        tvLat.setText(String.format(Locale.FRANCE, "%.6f", location.getLatitude()));
        tvLon.setText(String.format(Locale.FRANCE, "%.6f", location.getLongitude()));
        tvAccuracy.setText(String.format(Locale.FRANCE, "± %.1f m", location.getAccuracy()));
        tvAlt.setText(String.format(Locale.FRANCE, "%.1f m", location.getAltitude()));

        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss", Locale.FRANCE);
        tvLastUpdate.setText("Mis à jour : " + sdf.format(new Date()));
    }

    private void sendToServer(Location location) {
        StringRequest request = new StringRequest(
                Request.Method.POST,
                SERVER_URL,
                response -> {
                    sendCount++;
                    lastSendTime = new SimpleDateFormat("HH:mm", Locale.FRANCE).format(new Date());
                    tvCount.setText(String.valueOf(sendCount));
                    tvLastSend.setText(lastSendTime);
                    Toast.makeText(this, "✓ Envoyé", Toast.LENGTH_SHORT).show();
                },
                error -> Toast.makeText(this, "✗ Erreur serveur", Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.FRANCE);
                Map<String, String> params = new HashMap<>();
                params.put("latitude", String.valueOf(location.getLatitude()));
                params.put("longitude", String.valueOf(location.getLongitude()));
                params.put("date", sdf.format(new Date()));
                params.put("imei", deviceId);
                return params;
            }
        };

        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private void sendLocationManually() {
        if (currentLocation != null) {
            sendToServer(currentLocation);
        } else {
            Toast.makeText(this, "GPS en cours...", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateGpsStatus(boolean isActive) {
        if (isActive) {
            chipStatus.setText("GPS ACTIF");
            chipStatus.setChipBackgroundColorResource(android.R.color.holo_green_dark);
        } else {
            chipStatus.setText("GPS OFF");
            chipStatus.setChipBackgroundColorResource(R.color.colorError);
        }
    }

    private void updateBatteryStatus() {
        BatteryManager bm = (BatteryManager) getSystemService(BATTERY_SERVICE);
        if (bm != null) {
            int battery = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
            tvBattery.setText(battery + "%");
        }
    }

    private void showGpsDialog() {
        new AlertDialog.Builder(this)
                .setTitle("GPS désactivé")
                .setMessage("Activez le GPS pour le suivi")
                .setPositiveButton("Paramètres", (d, w) ->
                        startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)))
                .setNegativeButton("Annuler", null)
                .show();
    }

    private String fetchUniqueDeviceId() {
        String id = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
        return id != null ? id.substring(0, Math.min(id.length(), 12)) : "UNKNOWN";
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.toolbar_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_refresh) {
            updateBatteryStatus();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) 
                == PackageManager.PERMISSION_GRANTED) {
            startLocationTracking();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (locationManager != null) {
            locationManager.removeUpdates(locationListener);
        }
    }

    @Override
    public void onRequestPermissionsResult(int code, @NonNull String[] permissions, @NonNull int[] results) {
        super.onRequestPermissionsResult(code, permissions, results);
        if (code == PERMISSION_CODE && results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) {
            startLocationTracking();
        }
    }
}
