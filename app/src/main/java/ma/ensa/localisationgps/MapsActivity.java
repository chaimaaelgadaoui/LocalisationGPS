package ma.ensa.localisationgps;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class MapsActivity extends FragmentActivity implements OnMapReadyCallback {

    private GoogleMap carte;
    private Map<String, Marker> marqueurs = new HashMap<>();
    private final String URL_DONNEES = "http://192.168.1.45/localisation/showPositions.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps);
        
        SupportMapFragment fragmentCarte = (SupportMapFragment) 
            getSupportFragmentManager().findFragmentById(R.id.map);
        
        if (fragmentCarte != null) {
            fragmentCarte.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        carte = googleMap;
        personnaliserCarte();
        chargerPositions();
    }

    private void personnaliserCarte() {
        carte.getUiSettings().setZoomControlsEnabled(true);
        LatLng positionDefaut = new LatLng(31.7917, -7.0926);
        carte.moveCamera(CameraUpdateFactory.newLatLngZoom(positionDefaut, 6));
    }

    private void chargerPositions() {
        JsonObjectRequest requete = new JsonObjectRequest(
            Request.Method.GET,
            URL_DONNEES,
            null,
            this::traiterReponse,
            erreur -> Toast.makeText(this, "Erreur réseau", Toast.LENGTH_SHORT).show()
        );
        
        VolleySingleton.getInstance(this).addToRequestQueue(requete);
    }

    private void traiterReponse(JSONObject reponse) {
        try {
            JSONArray listePositions = reponse.getJSONArray("positions");
            
            // On déplace le traitement lourd dans un thread séparé pour éviter l'ANR
            new Thread(() -> {
                for (int i = 0; i < listePositions.length(); i++) {
                    try {
                        JSONObject pos = listePositions.getJSONObject(i);
                        double lat = pos.getDouble("latitude");
                        double lon = pos.getDouble("longitude");
                        String imei = pos.getString("imei");
                        String date = pos.getString("date_position");

                        // L'ajout de marqueur doit être fait sur le thread principal
                        new Handler(Looper.getMainLooper()).post(() -> 
                            ajouterMarqueur(lat, lon, imei, date));
                        
                    } catch (JSONException e) { e.printStackTrace(); }
                }
            }).start();
                
        } catch (JSONException e) {
            Toast.makeText(this, "Erreur de données", Toast.LENGTH_SHORT).show();
        }
    }

    private void ajouterMarqueur(double latitude, double longitude, String appareil, String dateHeure) {
        LatLng pos = new LatLng(latitude, longitude);
        String key = appareil + "_" + latitude + "_" + longitude;
        
        if (!marqueurs.containsKey(key)) {
            Marker m = carte.addMarker(new MarkerOptions()
                .position(pos)
                .title(appareil)
                .snippet(dateHeure)
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_ORANGE)));
            marqueurs.put(key, m);
        }
    }
}
