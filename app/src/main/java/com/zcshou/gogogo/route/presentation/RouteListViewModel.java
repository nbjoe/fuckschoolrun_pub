package com.acooldog.toolbox.route.presentation;

import android.app.Application;
import android.database.Cursor;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.provider.OpenableColumns;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.acooldog.toolbox.R;
import com.acooldog.toolbox.route.domain.model.RouteDefinition;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public final class RouteListViewModel extends AndroidViewModel {
    private final MutableLiveData<List<RouteDefinition>> routes;
    private final RouteModule routeModule;

    public RouteListViewModel(@NonNull Application application) {
        super(application);
        routes = new MutableLiveData<>(new ArrayList<>());
        routeModule = RouteModule.from(application);
    }

    public LiveData<List<RouteDefinition>> getRoutes() {
        return routes;
    }

    public void refresh() throws IOException {
        routes.setValue(routeModule.getRoutesUseCase().execute());
    }

    public void deleteRoute(RouteDefinition routeDefinition) throws IOException {
        routeModule.deleteRouteUseCase().execute(routeDefinition.getId());
        refresh();
    }

    public void exportRoute(RouteDefinition route, Uri destination) {
        Application app = getApplication();
        new Thread(() -> {
            try (OutputStream stream = app.getContentResolver().openOutputStream(destination, "wt")) {
                if (stream == null) {
                    throw new IOException("Cannot open destination");
                }
                Files.copy(route.getFile().toPath(), stream);
            } catch (IOException | RuntimeException error) {
                notifyExportResult(app, R.string.local_export_failed);
                return;
            }
            notifyExportResult(app, R.string.local_export_done);
        }, "route-export").start();
    }

    private static void notifyExportResult(Application app, int message) {
        new Handler(Looper.getMainLooper()).post(() -> Toast.makeText(app, message, Toast.LENGTH_SHORT).show());
    }

    public RouteDefinition importRoute(Uri uri) throws IOException {
        String fileName = null;
        try (Cursor cursor = getApplication().getContentResolver().query(uri,
                new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst() && cursor.getColumnCount() > 0) {
                fileName = cursor.getString(0);
            }
        } catch (RuntimeException ignored) {
            // Some document providers allow reading without exposing metadata.
        }
        try (InputStream inputStream = getApplication().getContentResolver().openInputStream(uri)) {
            if (inputStream == null) {
                throw new IOException("Unable to open route file");
            }
            RouteDefinition routeDefinition = routeModule.importRouteUseCase().execute(fileName, inputStream);
            refresh();
            return routeDefinition;
        }
    }
}
