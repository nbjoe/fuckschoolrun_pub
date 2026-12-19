package com.acooldog.toolbox;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.SearchView;
import androidx.lifecycle.ViewModelProvider;

import com.acooldog.toolbox.route.domain.model.RouteDefinition;
import com.acooldog.toolbox.route.presentation.LocalRouteActionAdapter;
import com.acooldog.toolbox.route.presentation.RouteListViewModel;
import com.acooldog.toolbox.utils.GoUtils;
import com.acooldog.toolbox.utils.SearchSortUtils;
import com.acooldog.toolbox.utils.ShareUtils;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class RouteActivity extends BaseActivity {
    private RouteListViewModel viewModel;
    private LocalRouteActionAdapter localRouteAdapter;
    private TextView emptyView;
    private ListView routeListView;
    private static final String EXPORT_ID = "export_route_id";
    private String pendingExportId;
    private final ActivityResultLauncher<String> exportLauncher =
            registerForActivityResult(new ActivityResultContracts.CreateDocument("application/json"), this::exportFile);
    private String currentQuery = "";

    private final ActivityResultLauncher<String[]> importLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), this::handleImportedRoute);

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_route);
        if (savedInstanceState != null) {
            pendingExportId = savedInstanceState.getString(EXPORT_ID);
        }

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
        }

        viewModel = new ViewModelProvider(this).get(RouteListViewModel.class);
        localRouteAdapter = new LocalRouteActionAdapter(this, new LocalActions());

        emptyView = findViewById(R.id.route_no_data);
        routeListView = findViewById(R.id.route_list_view);
        routeListView.setAdapter(localRouteAdapter);
        FloatingActionButton importButton = findViewById(R.id.fab_import);
        importButton.setOnClickListener(v -> importLauncher.launch(new String[]{"application/json", "*/*"}));
        SearchView searchView = findViewById(R.id.route_search_view);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                currentQuery = query == null ? "" : query.trim();
                renderRoutes();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                currentQuery = newText == null ? "" : newText.trim();
                renderRoutes();
                return true;
            }
        });

        viewModel.getRoutes().observe(this, routes -> renderRoutes());
        renderRoutes();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshRoutes();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void renderRoutes() {
        List<RouteDefinition> routes = filterLocalRoutes(viewModel.getRoutes().getValue(), currentQuery);
        localRouteAdapter.submit(routes);
        emptyView.setText(R.string.route_empty_local);
        emptyView.setVisibility(routes.isEmpty() ? View.VISIBLE : View.GONE);
        routeListView.setVisibility(routes.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void refreshRoutes() {
        try {
            viewModel.refresh();
        } catch (Exception exception) {
            GoUtils.DisplayToast(this, "读取路线失败");
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle state) {
        super.onSaveInstanceState(state);
        state.putString(EXPORT_ID, pendingExportId);
    }

    private void exportFile(@Nullable Uri destination) {
        String id = pendingExportId;
        pendingExportId = null;
        if (destination == null) {
            return;
        }
        List<RouteDefinition> routes = viewModel.getRoutes().getValue();
        if (routes != null) {
            for (RouteDefinition route : routes) {
                if (route.getId().equals(id)) {
                    viewModel.exportRoute(route, destination);
                    return;
                }
            }
        }
        GoUtils.DisplayToast(this, getString(R.string.local_export_failed));
    }

    private void handleImportedRoute(Uri uri) {
        if (uri == null) {
            return;
        }
        try {
            viewModel.importRoute(uri);
            GoUtils.DisplayToast(this, "路线导入成功");
        } catch (Exception exception) {
            GoUtils.DisplayToast(this, "路线导入失败");
        }
    }

    private void openRouteForSimulation(RouteDefinition routeDefinition) {
        Intent intent = new Intent(this, RouteRunActivity.class);
        intent.putExtra(RouteRunActivity.EXTRA_ROUTE_ID, routeDefinition.getId());
        startActivity(intent);
    }

    private void openRouteForEditing(RouteDefinition routeDefinition) {
        Intent intent = new Intent(this, RouteCreateActivity.class);
        intent.putExtra(RouteCreateActivity.EXTRA_EDIT_ROUTE_ID, routeDefinition.getId());
        startActivity(intent);
    }

    private void confirmDelete(RouteDefinition routeDefinition) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.route_delete_title)
                .setMessage(R.string.route_delete_message)
                .setPositiveButton(R.string.route_item_delete, (dialog, which) -> {
                    try {
                        viewModel.deleteRoute(routeDefinition);
                        GoUtils.DisplayToast(this, getString(R.string.route_delete_success));
                    } catch (Exception exception) {
                        GoUtils.DisplayToast(this, getString(R.string.route_delete_failed));
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private List<RouteDefinition> filterLocalRoutes(@Nullable List<RouteDefinition> routes, @NonNull String query) {
        List<RouteDefinition> filtered = new ArrayList<>();
        if (routes == null) {
            return filtered;
        }
        for (RouteDefinition routeDefinition : routes) {
            if (SearchSortUtils.matches(query, routeDefinition.getName())) {
                filtered.add(routeDefinition);
            }
        }
        return filtered;
    }

    private final class LocalActions implements LocalRouteActionAdapter.Actions {
        @Override
        public void onRun(RouteDefinition routeDefinition) {
            openRouteForSimulation(routeDefinition);
        }

        @Override
        public void onEdit(RouteDefinition routeDefinition) {
            openRouteForEditing(routeDefinition);
        }

        @Override
        public void onShare(RouteDefinition routeDefinition) {
            new AlertDialog.Builder(RouteActivity.this)
                    .setTitle(R.string.local_export_title)
                    .setItems(R.array.local_export_actions, (dialog, which) -> {
                        if (which == 0) {
                            pendingExportId = routeDefinition.getId();
                            try {
                                exportLauncher.launch(routeDefinition.getFile().getName());
                            } catch (ActivityNotFoundException exception) {
                                pendingExportId = null;
                                GoUtils.DisplayToast(RouteActivity.this, getString(R.string.local_export_failed));
                            }
                        } else {
                            ShareUtils.shareFile(RouteActivity.this, routeDefinition.getFile(), routeDefinition.getName());
                        }
                    })
                    .show();
        }

        @Override
        public void onDelete(RouteDefinition routeDefinition) {
            confirmDelete(routeDefinition);
        }
    }
}
