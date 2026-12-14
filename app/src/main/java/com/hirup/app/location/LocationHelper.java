package com.hirup.app.location;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.CurrentLocationRequest;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class LocationHelper {

    public interface LocationCallback {
        void onLocationResolved(@NonNull String name, @NonNull String subtitle, double lat, double lon);
        void onLocationError(@NonNull String message);
    }

    private final Context appContext;
    private final FusedLocationProviderClient fusedClient;
    private final ExecutorService geocoderExecutor = Executors.newSingleThreadExecutor();
    private final OkHttpClient httpClient = new OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build();

    public LocationHelper(@NonNull Context context) {
        this.appContext = context.getApplicationContext();
        this.fusedClient = LocationServices.getFusedLocationProviderClient(this.appContext);
    }

    public boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(appContext, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(appContext, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    public boolean isLocationServiceEnabled() {
        LocationManager lm = (LocationManager) appContext.getSystemService(Context.LOCATION_SERVICE);
        if (lm == null) return false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            return lm.isLocationEnabled();
        }
        return lm.isProviderEnabled(LocationManager.GPS_PROVIDER)
                || lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
    }

    @SuppressLint("MissingPermission")
    public void fetchCurrentLocation(@NonNull LocationCallback callback) {
        if (!hasLocationPermission()) {
            callback.onLocationError("Lokasi harus diizinkan agar Hirup dapat membaca kualitas udara di sekitarmu.");
            return;
        }
        if (!isLocationServiceEnabled()) {
            callback.onLocationError("Lokasi (GPS) harus hidup. Aktifkan GPS perangkat lalu coba lagi.");
            return;
        }

        CancellationTokenSource cts = new CancellationTokenSource();
        CurrentLocationRequest request = new CurrentLocationRequest.Builder()
                .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
                .setMaxUpdateAgeMillis(0)
                .build();
        fusedClient.getCurrentLocation(request, cts.getToken())
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        resolveNameAndDeliver(location, callback);
                    } else {
                        fusedClient.getLastLocation()
                                .addOnSuccessListener(lastLoc -> {
                                    if (lastLoc != null) {
                                        resolveNameAndDeliver(lastLoc, callback);
                                    } else {
                                        callback.onLocationError("Lokasi (GPS) harus hidup dan aktif agar koordinat dapat ditemukan.");
                                    }
                                })
                                .addOnFailureListener(e ->
                                        callback.onLocationError("Gagal mengambil lokasi GPS. Pastikan lokasi hidup."));
                    }
                })
                .addOnFailureListener(e -> callback.onLocationError("Gagal mengakses layanan lokasi. Pastikan GPS hidup."));
    }

    private void resolveNameAndDeliver(@NonNull Location location, @NonNull LocationCallback callback) {
        double lat = location.getLatitude();
        double lon = location.getLongitude();
        geocoderExecutor.execute(() -> {
            String name = "Lokasi GPS";
            String subtitle = "Lokasi GPS saat ini";
            try {
                if (Geocoder.isPresent()) {
                    Geocoder geocoder = new Geocoder(appContext, new Locale("id", "ID"));
                    @SuppressWarnings("deprecation")
                    List<Address> addresses = geocoder.getFromLocation(lat, lon, 1);
                    if (addresses != null && !addresses.isEmpty()) {
                        Address addr = addresses.get(0);
                        String subLocality = addr.getSubLocality();
                        String locality = addr.getLocality();
                        String subAdmin = addr.getSubAdminArea();
                        String admin = addr.getAdminArea();

                        if (subLocality != null && !subLocality.isEmpty()) {
                            name = subLocality;
                        } else if (locality != null && !locality.isEmpty()) {
                            name = locality;
                        } else if (subAdmin != null && !subAdmin.isEmpty()) {
                            name = subAdmin;
                        } else if (admin != null && !admin.isEmpty()) {
                            name = admin;
                        }
                        if (admin != null && !admin.isEmpty() && !admin.equalsIgnoreCase(name)) {
                            subtitle = "Lokasi GPS · " + admin;
                        }
                    }
                }
            } catch (IOException e) {
                Log.w("HirupLocation", "Android Geocoder failed: " + e.getMessage());
            }

            if ("Lokasi GPS".equals(name)) {
                String[] fallback = reverseGeocodeFallback(lat, lon);
                if (fallback != null) {
                    name = fallback[0];
                    subtitle = fallback[1];
                }
            }
            callback.onLocationResolved(name, subtitle, lat, lon);
        });
    }

    private String[] reverseGeocodeFallback(double lat, double lon) {
        String url = String.format(
                Locale.US,
                "https://api.bigdatacloud.net/data/reverse-geocode-client?latitude=%.6f&longitude=%.6f&localityLanguage=id",
                lat,
                lon
        );
        Request request = new Request.Builder().url(url).build();
        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) return null;
            JSONObject json = new JSONObject(response.body().string());
            String locality = json.optString("locality", "").trim();
            String city = json.optString("city", "").trim();
            String adminCity = "";
            String subDistrict = "";

            JSONObject localityInfo = json.optJSONObject("localityInfo");
            if (localityInfo != null) {
                JSONArray adminList = localityInfo.optJSONArray("administrative");
                if (adminList != null) {
                    for (int i = 0; i < adminList.length(); i++) {
                        JSONObject item = adminList.optJSONObject(i);
                        if (item == null) continue;
                        int level = item.optInt("adminLevel", -1);
                        String itemName = item.optString("name", "").trim();
                        if (itemName.isEmpty()) continue;
                        if (level == 7) {
                            subDistrict = itemName;
                        } else if (level == 5) {
                            adminCity = itemName;
                        }
                    }
                }
            }

            String resolvedName = !subDistrict.isEmpty() ? subDistrict
                    : !locality.isEmpty() ? locality
                    : !adminCity.isEmpty() ? adminCity
                    : !city.isEmpty() ? city
                    : "";
            if (resolvedName.isEmpty()) return null;

            String area = !adminCity.isEmpty() && !adminCity.equalsIgnoreCase(resolvedName)
                    ? adminCity
                    : (!city.isEmpty() && !city.equalsIgnoreCase(resolvedName) ? city : "");
            String resolvedSubtitle = area.isEmpty()
                    ? "Lokasi GPS saat ini"
                    : "Lokasi GPS · " + area;
            return new String[]{resolvedName, resolvedSubtitle};
        } catch (Exception e) {
            Log.w("HirupLocation", "Fallback reverse geocode failed: " + e.getMessage());
            return null;
        }
    }
}
