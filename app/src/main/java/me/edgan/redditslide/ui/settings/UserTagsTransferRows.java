package me.edgan.redditslide.ui.settings;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.AsyncTask;
import android.provider.DocumentsContract;
import android.util.Log;
import android.view.View;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.snackbar.Snackbar;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import me.edgan.redditslide.R;
import me.edgan.redditslide.SubmissionCache;
import me.edgan.redditslide.util.DialogUtil;
import me.edgan.redditslide.util.LayoutUtils;
import me.edgan.redditslide.util.StorageUtil;
import me.edgan.redditslide.util.UserTagsTransfer;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * The "Export user tags" and "Import user tags" rows on the backup screen; the file is described
 * in {@link UserTagsTransfer}. Each product flavor has its own SettingsBackup, so the rows'
 * behavior lives here once.
 */
@NullMarked
public final class UserTagsTransferRows {

    private static final String TAG = "UserTagsTransferRows";

    private static final String JSON_MIME_TYPE = "application/json";

    private final AppCompatActivity activity;
    private final View anchor;
    private final ActivityResultLauncher<Intent> exportLauncher;
    private final ActivityResultLauncher<Intent> importLauncher;

    /**
     * Wires up both rows. Call it from onCreate: result launchers have to be registered before the
     * activity starts, and registering them on every create is what hands a picker result to an
     * activity that was rebuilt while the picker was up.
     */
    public static void bind(AppCompatActivity activity, View exportRow, View importRow) {
        new UserTagsTransferRows(activity, exportRow, importRow);
    }

    private UserTagsTransferRows(AppCompatActivity activity, View exportRow, View importRow) {
        this.activity = activity;
        this.anchor = importRow;
        exportLauncher =
                activity.registerForActivityResult(
                        new ActivityResultContracts.StartActivityForResult(), this::onExportPicked);
        importLauncher =
                activity.registerForActivityResult(
                        new ActivityResultContracts.StartActivityForResult(), this::onImportPicked);
        exportRow.setOnClickListener(v -> startExport());
        importRow.setOnClickListener(v -> startImport());
    }

    private void startExport() {
        if (UserTagsTransfer.collect().isEmpty()) {
            showSnackbar(activity.getString(R.string.user_tags_export_none));
            return;
        }
        final String timeStamp =
                new SimpleDateFormat("-yyyy-MM-dd-HH-mm-ss", Locale.US).format(new Date());
        final Intent intent =
                new Intent(Intent.ACTION_CREATE_DOCUMENT)
                        .addCategory(Intent.CATEGORY_OPENABLE)
                        .setType(JSON_MIME_TYPE)
                        .putExtra(Intent.EXTRA_TITLE, "Slide-user-tags" + timeStamp + ".json");
        addInitialUri(intent);
        launch(exportLauncher, intent);
    }

    private void startImport() {
        final Intent intent =
                new Intent(Intent.ACTION_OPEN_DOCUMENT)
                        .addCategory(Intent.CATEGORY_OPENABLE)
                        // Not the JSON type: plenty of providers hand a .json file over as
                        // application/octet-stream, and filtering on it hides the file.
                        .setType("*/*");
        addInitialUri(intent);
        launch(importLauncher, intent);
    }

    private void addInitialUri(Intent intent) {
        final Uri treeUri = StorageUtil.getStorageUri(activity);
        if (treeUri != null) {
            intent.putExtra(DocumentsContract.EXTRA_INITIAL_URI, treeUri);
        }
    }

    private void launch(ActivityResultLauncher<Intent> launcher, Intent intent) {
        try {
            launcher.launch(intent);
        } catch (ActivityNotFoundException e) {
            Log.w(TAG, "No document picker to handle " + intent.getAction(), e);
            showSnackbar(activity.getString(R.string.err_general));
        }
    }

    private static @Nullable Uri pickedUri(ActivityResult result) {
        final Intent data = result.getData();
        return result.getResultCode() == Activity.RESULT_OK && data != null ? data.getData() : null;
    }

    private void onExportPicked(ActivityResult result) {
        final Uri uri = pickedUri(result);
        if (uri != null) {
            export(uri);
        }
    }

    private void onImportPicked(ActivityResult result) {
        final Uri uri = pickedUri(result);
        if (uri != null) {
            read(uri);
        }
    }

    private void export(Uri uri) {
        // Off the main thread: the document can belong to a cloud provider.
        AsyncTask.THREAD_POOL_EXECUTOR.execute(
                () -> {
                    int exported = -1;
                    // "wt", not the default "w": a picker that lets an existing file be chosen
                    // would otherwise leave the tail of a longer old export behind, and the file
                    // would no longer be valid JSON.
                    try (OutputStream out =
                            activity.getContentResolver().openOutputStream(uri, "wt")) {
                        if (out != null) {
                            final Map<String, UserTagsTransfer.Entry> users =
                                    UserTagsTransfer.collect();
                            out.write(
                                    UserTagsTransfer.toJson(users)
                                            .getBytes(StandardCharsets.UTF_8));
                            exported = users.size();
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Could not write the user tags export", e);
                    }
                    final int count = exported;
                    activity.runOnUiThread(
                            () ->
                                    showSnackbar(
                                            count < 0
                                                    ? activity.getString(
                                                            R.string.user_tags_export_failed)
                                                    : activity.getResources()
                                                            .getQuantityString(
                                                                    R.plurals.user_tags_exported,
                                                                    count,
                                                                    count)));
                });
    }

    private void read(Uri uri) {
        AsyncTask.THREAD_POOL_EXECUTOR.execute(
                () -> {
                    Map<String, UserTagsTransfer.Entry> users = null;
                    try (InputStream in = activity.getContentResolver().openInputStream(uri)) {
                        if (in != null) {
                            users = UserTagsTransfer.fromJson(UserTagsTransfer.read(in));
                        }
                    } catch (Exception e) {
                        Log.w(TAG, "Could not read a user tags export", e);
                    }
                    final Map<String, UserTagsTransfer.Entry> parsed = users;
                    activity.runOnUiThread(
                            () -> {
                                if (parsed == null) {
                                    showSnackbar(
                                            activity.getString(R.string.user_tags_import_invalid));
                                } else {
                                    confirmImport(parsed);
                                }
                            });
                });
    }

    /** Nothing is stored until the user has seen how many users the file will change. */
    private void confirmImport(Map<String, UserTagsTransfer.Entry> users) {
        if (activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        final int count = users.size();
        DialogUtil.showWithCardBackground(
                new AlertDialog.Builder(activity)
                        .setTitle(R.string.user_tags_import_title)
                        .setMessage(
                                activity.getResources()
                                        .getQuantityString(
                                                R.plurals.user_tags_import_confirm, count, count))
                        .setPositiveButton(
                                R.string.user_tags_import_btn,
                                (dialog, which) -> {
                                    UserTagsTransfer.apply(users);
                                    // Post info lines carry the author's tag; drop the cached ones
                                    // so feeds show the imported tags rather than the old ones.
                                    SubmissionCache.evictAll();
                                    showSnackbar(
                                            activity.getResources()
                                                    .getQuantityString(
                                                            R.plurals.user_tags_imported,
                                                            count,
                                                            count));
                                })
                        .setNegativeButton(R.string.btn_cancel, null));
    }

    private void showSnackbar(String text) {
        if (activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        LayoutUtils.showSnackbar(Snackbar.make(anchor, text, Snackbar.LENGTH_LONG));
    }
}
