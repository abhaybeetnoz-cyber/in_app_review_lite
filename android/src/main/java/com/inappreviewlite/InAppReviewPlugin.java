package com.inappreviewlite;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.gms.tasks.Task;
import com.google.android.play.core.review.ReviewInfo;
import com.google.android.play.core.review.ReviewManager;
import com.google.android.play.core.review.ReviewManagerFactory;

import io.flutter.embedding.engine.plugins.FlutterPlugin;
import io.flutter.embedding.engine.plugins.activity.ActivityAware;
import io.flutter.embedding.engine.plugins.activity.ActivityPluginBinding;
import io.flutter.plugin.common.MethodCall;
import io.flutter.plugin.common.MethodChannel;
import io.flutter.plugin.common.MethodChannel.MethodCallHandler;
import io.flutter.plugin.common.MethodChannel.Result;

/**
 * Android side of in_app_review_lite, written in Java so the plugin does not
 * apply the Kotlin Gradle Plugin (KGP).
 */
public class InAppReviewPlugin implements FlutterPlugin, MethodCallHandler, ActivityAware {
    private static final String TAG = "InAppReviewLite";
    // Channel name is defined by in_app_review_platform_interface.
    private static final String CHANNEL = "dev.britannio.in_app_review";

    private MethodChannel channel;
    @Nullable private Context context;
    @Nullable private Activity activity;

    @Override
    public void onAttachedToEngine(@NonNull FlutterPluginBinding binding) {
        channel = new MethodChannel(binding.getBinaryMessenger(), CHANNEL);
        channel.setMethodCallHandler(this);
        context = binding.getApplicationContext();
    }

    @Override
    public void onDetachedFromEngine(@NonNull FlutterPluginBinding binding) {
        channel.setMethodCallHandler(null);
        channel = null;
        context = null;
    }

    @Override
    public void onAttachedToActivity(@NonNull ActivityPluginBinding binding) {
        activity = binding.getActivity();
    }

    @Override
    public void onDetachedFromActivityForConfigChanges() {
        activity = null;
    }

    @Override
    public void onReattachedToActivityForConfigChanges(@NonNull ActivityPluginBinding binding) {
        activity = binding.getActivity();
    }

    @Override
    public void onDetachedFromActivity() {
        activity = null;
    }

    @Override
    public void onMethodCall(@NonNull MethodCall call, @NonNull Result result) {
        switch (call.method) {
            case "isAvailable":
                isAvailable(result);
                break;
            case "requestReview":
                requestReview(result);
                break;
            case "openStoreListing":
                openStoreListing(result);
                break;
            default:
                result.notImplemented();
        }
    }

    private void isAvailable(@NonNull final Result result) {
        if (context == null || activity == null) {
            result.success(false);
            return;
        }
        try {
            ReviewManager manager = ReviewManagerFactory.create(context);
            manager.requestReviewFlow().addOnCompleteListener(
                    (Task<ReviewInfo> task) -> result.success(task.isSuccessful()));
        } catch (Exception e) {
            Log.e(TAG, "isAvailable: error", e);
            result.success(false);
        }
    }

    private void requestReview(@NonNull final Result result) {
        if (missingContextOrActivity(result)) return;
        try {
            final ReviewManager manager = ReviewManagerFactory.create(context);
            manager.requestReviewFlow().addOnCompleteListener((Task<ReviewInfo> task) -> {
                if (missingContextOrActivity(result)) return;
                if (task.isSuccessful()) {
                    manager.launchReviewFlow(activity, task.getResult())
                            // The API does not say whether the dialog was shown or a review left.
                            .addOnCompleteListener(flow -> result.success(null));
                } else {
                    Log.w(TAG, "requestReview: review flow request failed", task.getException());
                    result.error("error", "In-App Review API unavailable", null);
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "requestReview: error", e);
            result.error("error", "An error occurred during the request review flow", null);
        }
    }

    private void openStoreListing(@NonNull Result result) {
        if (missingContextOrActivity(result)) return;
        try {
            String packageName = context.getPackageName();
            Intent intent = new Intent(Intent.ACTION_VIEW)
                    .setData(Uri.parse("https://play.google.com/store/apps/details?id=" + packageName));
            activity.startActivity(intent);
            result.success(null);
        } catch (Exception e) {
            Log.e(TAG, "openStoreListing: error", e);
            result.error("error", "An error occurred while opening the play store", null);
        }
    }

    private boolean missingContextOrActivity(@NonNull Result result) {
        if (context == null) {
            result.error("error", "Android context not available", null);
            return true;
        }
        if (activity == null) {
            result.error("error", "Android activity not available", null);
            return true;
        }
        return false;
    }
}
