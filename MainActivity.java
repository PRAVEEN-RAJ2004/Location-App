package com.example.locationapp;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;

    private FusedLocationProviderClient fusedLocationClient;
    private TextView tvStatus, tvLatitude, tvLongitude, tvAddress, tvCity,
            tvState, tvCountry, tvZipCode, tvAccuracy;
    private Button btnFetchLocation, btnShare;
    private ProgressBar progressBar;

    private double currentLat = 0, currentLng = 0;
    private String currentAddress = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        initViews();

        btnFetchLocation.setOnClickListener(v -> checkPermissionAndFetch());
        btnShare.setOnClickListener(v -> shareLocation());
    }

    private void initViews() {
        tvStatus      = findViewById(R.id.tvStatus);
        tvLatitude    = findViewById(R.id.tvLatitude);
        tvLongitude   = findViewById(R.id.tvLongitude);
        tvAddress     = findViewById(R.id.tvAddress);
        tvCity        = findViewById(R.id.tvCity);
        tvState       = findViewById(R.id.tvState);
        tvCountry     = findViewById(R.id.tvCountry);
        tvZipCode     = findViewById(R.id.tvZipCode);
        tvAccuracy    = findViewById(R.id.tvAccuracy);
        btnFetchLocation = findViewById(R.id.btnFetchLocation);
        btnShare      = findViewById(R.id.btnShare);
        progressBar   = findViewById(R.id.progressBar);
    }

    private void checkPermissionAndFetch() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            fetchLocation();
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
        }
    }

    private void fetchLocation() {
        setLoading(true);
        tvStatus.setText("Fetching location…");

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) return;

        CancellationTokenSource cts = new CancellationTokenSource();
        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.getToken())
                .addOnSuccessListener(this, location -> {
                    setLoading(false);
                    if (location != null) {
                        displayLocation(location);
                    } else {
                        tvStatus.setText("Could not get location. Enable GPS and try again.");
                    }
                })
                .addOnFailureListener(this, e -> {
                    setLoading(false);
                    tvStatus.setText("Error: " + e.getMessage());
                });
    }

    private void displayLocation(Location location) {
        currentLat = location.getLatitude();
        currentLng = location.getLongitude();

        tvLatitude.setText(String.format(Locale.US, "Latitude:   %.6f°", currentLat));
        tvLongitude.setText(String.format(Locale.US, "Longitude: %.6f°", currentLng));
        tvAccuracy.setText(String.format(Locale.US, "Accuracy:  ±%.1f m", location.getAccuracy()));

        tvStatus.setText("Location fetched ✓");
        btnShare.setEnabled(true);

        // Reverse geocode on background thread
        new Thread(() -> {
            try {
                Geocoder geocoder = new Geocoder(this, Locale.getDefault());
                List<Address> addresses = geocoder.getFromLocation(currentLat, currentLng, 1);
                if (addresses != null && !addresses.isEmpty()) {
                    Address addr = addresses.get(0);
                    currentAddress = addr.getAddressLine(0) != null ? addr.getAddressLine(0) : "";
                    String city    = addr.getLocality()            != null ? addr.getLocality()            : "—";
                    String state   = addr.getAdminArea()           != null ? addr.getAdminArea()           : "—";
                    String country = addr.getCountryName()         != null ? addr.getCountryName()         : "—";
                    String zip     = addr.getPostalCode()          != null ? addr.getPostalCode()          : "—";

                    runOnUiThread(() -> {
                        tvAddress.setText("Address:  " + currentAddress);
                        tvCity.setText("City:        " + city);
                        tvState.setText("State:      " + state);
                        tvCountry.setText("Country: " + country);
                        tvZipCode.setText("ZIP Code: " + zip);
                    });
                }
            } catch (IOException e) {
                runOnUiThread(() -> tvAddress.setText("Address lookup failed."));
            }
        }).start();
    }

    private void shareLocation() {
        String message = "📍 My Current Location\n\n"
                + "Coordinates: " + currentLat + ", " + currentLng + "\n"
                + "Address: " + currentAddress + "\n\n"
                + "Google Maps: https://maps.google.com/?q=" + currentLat + "," + currentLng;

        android.content.Intent shareIntent = new android.content.Intent(android.content.Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(android.content.Intent.EXTRA_TEXT, message);
        startActivity(android.content.Intent.createChooser(shareIntent, "Share Location via"));
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnFetchLocation.setEnabled(!loading);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                fetchLocation();
            } else {
                Toast.makeText(this, "Location permission denied.", Toast.LENGTH_SHORT).show();
                tvStatus.setText("Permission denied. Please allow location access.");
            }
        }
    }
}
