
package com.lobby.signals;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;
import java.util.Locale;

/**
 * MTN Ghana *138# helper for Sketchware Pro.
 *
 * The service shows an accessibility overlay over the normal USSD dialog.
 * It detects the MTN thank-you prompt and payment-success receipt and clicks
 * their accessible OK buttons.
 *
 * The caller-supplied momopin reference is retained for the authorization
 * step. The authorization and confirmation steps can approve a payment.
 * Only use for a transaction you intend to authorize.
 *
 * Overlay transparency:
 * 0 = opaque
 * 40 = 40% transparent
 * 100 = fully transparent
 *
 * Java 7 compatible.
 */
public class UssdAccessibilityService extends AccessibilityService {

    private static final String TAG = "USSD_OVERLAY";

    private static final long SCAN_DELAY_MS = 250L;
    private static final long SEND_DELAY_MS = 200L;
    private static final long WATCHDOG_INTERVAL_MS = 4000L;
    private static final long IDLE_TIMEOUT_MS = 60000L;

    private static UssdAccessibilityService serviceInstance;

    private static volatile boolean active = false;
    private static volatile int step = 0;

    private static volatile String selectedOfferReply = "5";
    private static volatile String momopin = "0233";

    private final Handler handler =
            new Handler(Looper.getMainLooper());

    private WindowManager windowManager;

    private View overlayView;
    private TextView overlayStatus;

    private boolean processing = false;

    private String lastHandledScreen = "";
    private String pendingReply = "";

    private long lastProgressAt = 0L;

    private Runnable pendingScan;

    // Default: 40% transparent.
    private static volatile int overlayTransparencyPercent = 40;

    private LinearLayout overlayCard;
    private Button overlayStopButton;


    private final Runnable watchdogRunnable = new Runnable() {

        @Override
        public void run() {

            if (!active) {
                return;
            }

            if (overlayView != null
                    && System.currentTimeMillis() - lastProgressAt
                    > IDLE_TIMEOUT_MS) {

                stopOnMainThread(
                        "No recognized MTN menu arrived. Showing the original USSD dialog.",
                        true
                );

                return;
            }

            handler.postDelayed(
                    this,
                    WATCHDOG_INTERVAL_MS
            );
        }
    };


    /** Default GH₵10 offer. */
    public static void startSession() {

        startUssdAutomation("5", "0233");
    }


    /** Starts the session with the selected offer and momopin reference. */
    public static void startUssdAutomation(
            String offerMenuReply,
            String momopin) {

        if (!("4".equals(offerMenuReply)
                || "5".equals(offerMenuReply)
                || "6".equals(offerMenuReply))) {

            Log.e(TAG,
                    "Unsupported offer menu option: " + offerMenuReply);

            return;
        }

        selectedOfferReply = offerMenuReply;

        // Retain the supplied momopin reference.
        // Never write this value to Logcat.
        if (momopin != null && momopin.length() > 0) {

            UssdAccessibilityService.momopin = momopin;
        }

        active = true;
        step = 0;

        final UssdAccessibilityService current =
                serviceInstance;

        if (current != null) {

            current.handler.post(new Runnable() {

                @Override
                public void run() {

                    current.resetSessionOnMainThread();
                }
            });
        }

        Log.i(TAG,
                "Session started. Waiting for the MTN USSD menu.");
    }


    /** Stops the current session. */
    public static void stopSession() {

        active = false;

        final UssdAccessibilityService current =
                serviceInstance;

        if (current != null) {

            current.handler.post(new Runnable() {

                @Override
                public void run() {

                    current.stopOnMainThread(
                            "Stopped by user.",
                            true
                    );
                }
            });
        }

        Log.i(TAG, "Session stopped.");
    }


    /**
     * Set overlay transparency.
     *
     * 0 = opaque
     * 40 = 40% transparent
     * 100 = fully transparent
     */
    public static void setOverlayTransparencyPercent(int percent) {

        final int safePercent =
                Math.max(0, Math.min(100, percent));

        overlayTransparencyPercent = safePercent;

        final UssdAccessibilityService current =
                serviceInstance;

        if (current != null) {

            current.handler.post(new Runnable() {

                @Override
                public void run() {

                    current.applyOverlayTransparency();
                }
            });
        }
    }


    public static int getOverlayTransparencyPercent() {

        return overlayTransparencyPercent;
    }


    private int getOverlayAlpha() {

        return Math.round(
                255f * (100 - overlayTransparencyPercent) / 100f
        );
    }


    private void applyOverlayTransparency() {

        int alpha = getOverlayAlpha();

        if (overlayView != null) {

            overlayView.setBackgroundColor(
                    Color.TRANSPARENT
            );
        }

        if (overlayCard != null) {

            GradientDrawable background =
                    new GradientDrawable();

            background.setColor(
                    Color.argb(alpha, 30, 43, 62)
            );

            background.setCornerRadius(dp(20));

            background.setStroke(
                    dp(1),
                    Color.argb(alpha, 66, 91, 121)
            );

            overlayCard.setBackground(background);
        }

        if (overlayStopButton != null) {

            overlayStopButton.setBackgroundColor(
                    Color.argb(alpha, 26, 111, 176)
            );
        }
    }


    /** Checks whether the accessibility service is enabled. */
    public static boolean isAccessibilityEnabled(Context context) {

        if (context == null) {
            return false;
        }

        String enabledServices =
                Settings.Secure.getString(
                        context.getContentResolver(),
                        Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
                );

        if (enabledServices == null) {
            return false;
        }

        ComponentName expected =
                new ComponentName(
                        context,
                        UssdAccessibilityService.class
                );

        String expectedName = expected.flattenToString();

        String[] entries = enabledServices.split(":");

        int i;

        for (i = 0; i < entries.length; i++) {

            if (expectedName.equalsIgnoreCase(entries[i])) {
                return true;
            }
        }

        return false;
    }


    @Override
    protected void onServiceConnected() {

        super.onServiceConnected();

        serviceInstance = this;

        windowManager =
                (WindowManager) getSystemService(WINDOW_SERVICE);

        AccessibilityServiceInfo info = getServiceInfo();

        if (info == null) {
            info = new AccessibilityServiceInfo();
        }

        info.eventTypes =
                AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
                        | AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
                        | AccessibilityEvent.TYPE_VIEW_FOCUSED
                        | AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED;

        info.feedbackType =
                AccessibilityServiceInfo.FEEDBACK_GENERIC;

        info.notificationTimeout = 100;

        info.flags = info.flags
                | AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS
                | AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS;

        setServiceInfo(info);

        if (active) {
            resetSessionOnMainThread();
        }

        Log.i(TAG, "Accessibility service connected.");
    }


    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {

        if (!active || event == null) {
            return;
        }

        CharSequence packageName = event.getPackageName();

        if (packageName != null
                && getPackageName().contentEquals(packageName)
                && overlayView != null) {

            return;
        }

        if (pendingScan != null) {
            handler.removeCallbacks(pendingScan);
        }

        pendingScan = new Runnable() {

            @Override
            public void run() {

                scanAndReply();
            }
        };

        handler.postDelayed(
                pendingScan,
                SCAN_DELAY_MS
        );
    }


    @Override
    public void onInterrupt() {

        stopOnMainThread(
                "Accessibility service interrupted.",
                true
        );
    }


    @Override
    public void onDestroy() {

        active = false;

        handler.removeCallbacksAndMessages(null);

        removeOverlay();

        if (serviceInstance == this) {
            serviceInstance = null;
        }

        super.onDestroy();
    }


    private void resetSessionOnMainThread() {

        handler.removeCallbacksAndMessages(null);

        if (pendingScan != null) {

            handler.removeCallbacks(pendingScan);

            pendingScan = null;
        }

        removeOverlay();

        completionSent = false;
        bSent = false;

        processing = false;

        lastHandledScreen = "";
        pendingReply = "";

        lastProgressAt = System.currentTimeMillis();

        handler.postDelayed(
                watchdogRunnable,
                WATCHDOG_INTERVAL_MS
        );
    }


    private boolean completionSent = false;


    private void notifyRequestAccepted() {

        if (completionSent) {
            return;
        }

        completionSent = true;

        Intent event =
                new Intent(
                        "com.lobby.signals.USSD_REQUEST_ACCEPTED"
                );

        event.setPackage(getPackageName());

        sendBroadcast(event);
    }


    private boolean bSent = false;


    private void notifyRequestRejected() {

        if (bSent) {
            return;
        }

        bSent = true;

        Intent event =
                new Intent(
                        "com.lobby.signals.USSD_REQUEST_REJECTED"
                );

        event.setPackage(getPackageName());

        sendBroadcast(event);
    }


    /** Detects the initial MTN request acknowledgement dialog. */
    private boolean isMtnThankYouDialog(
            AccessibilityNodeInfo root) {

        if (root == null) {
            return false;
        }

        StringBuilder builder =
                new StringBuilder();

        collectVisibleText(root, builder);

        String screen =
                normalize(builder.toString());

        return screen.contains("thank you")
                && screen.contains("mobile money");
    }


    /** Detects the MTN payment-success receipt. */
    private boolean isMtnPaymentSuccessDialog(
            AccessibilityNodeInfo root) {

        if (root == null) {
            return false;
        }

        StringBuilder builder =
                new StringBuilder();

        collectVisibleText(root, builder);

        String screen =
                normalize(builder.toString());

        return screen.contains("payment of")
                && screen.contains("made successfully")
                && screen.contains("current balance")
                && screen.contains("available balance");
    }


    /**
     * Attempts to dismiss a matching dialog.
     *
     * Returns:
     * 1 = initial thank-you dialog
     * 2 = payment-success receipt
     * 0 = no matching dialog dismissed
     */
    private int tryDismissMtnCompletionRoot(
            AccessibilityNodeInfo root) {

        int dialogType = 0;

        if (isMtnThankYouDialog(root)) {

            dialogType = 1;

        } else if (isMtnPaymentSuccessDialog(root)) {

            dialogType = 2;

        } else {

            return 0;
        }

        AccessibilityNodeInfo okButton =
                findOkButton(root);

        if (okButton == null) {

            Log.w(TAG,
                    "MTN completion dialog found, but OK button was not exposed.");

            return 0;
        }

        boolean clicked =
                okButton.performAction(
                        AccessibilityNodeInfo.ACTION_CLICK
                );

        if (!clicked) {

            Log.w(TAG,
                    "MTN completion dialog found, but ACTION_CLICK failed.");

            return 0;
        }

        if (dialogType == 1) {

            Log.i(TAG,
                    "MTN thank-you dialog OK button clicked.");

        } else {

            Log.i(TAG,
                    "MTN payment-success receipt OK button clicked.");
        }

        return dialogType;
    }


    /** Searches accessibility windows for the MTN dialogs. */
    private int dismissMtnCompletionDialog() {

        if (Build.VERSION.SDK_INT >= 21) {

            try {

                List<AccessibilityWindowInfo> windows =
                        getWindows();

                if (windows != null) {

                    for (int i = windows.size() - 1; i >= 0; i--) {

                        AccessibilityWindowInfo window =
                                windows.get(i);

                        if (window == null) {
                            continue;
                        }

                        if (window.getType()
                                == AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY) {

                            continue;
                        }

                        int result =
                                tryDismissMtnCompletionRoot(
                                        window.getRoot()
                                );

                        if (result != 0) {
                            return result;
                        }
                    }
                }

            } catch (Exception e) {

                Log.w(TAG,
                        "Could not inspect accessibility windows: "
                                + e.getMessage());
            }
        }

        try {

            return tryDismissMtnCompletionRoot(
                    getRootInActiveWindow()
            );

        } catch (Exception e) {

            Log.w(TAG,
                    "Could not inspect active window: "
                            + e.getMessage());
        }

        return 0;
    }


    private void scanAndReply() {

        if (!active) {
            return;
        }

        // Check completion dialogs before looking for a USSD input field.
        int completionDialog =
                dismissMtnCompletionDialog();

        if (completionDialog == 1) {

            // The initial popup only acknowledges the request.
            // Continue waiting for the separate authorization prompt.
            if (step == 6) {
                step = 7;
            }

            processing = false;
            lastHandledScreen = "";

            lastProgressAt =
                    System.currentTimeMillis();

            updateOverlayStatus(
                    "Request confirmation dismissed. Waiting for the next MTN prompt."
            );

            scheduleScan(900L);
            
            return;
        }

        if (completionDialog == 2) {

            // A payment-success receipt is the terminal state.
            active = false;
            processing = false;

            handler.removeCallbacks(watchdogRunnable);

            if (pendingScan != null) {

                handler.removeCallbacks(pendingScan);

                pendingScan = null;
            }

            Log.i(TAG,
                    "MTN payment-success receipt dismissed; session finished.");

            removeOverlay();
            notifyRequestAccepted();
            return;
        }

        if (processing) {
            return;
        }

        AccessibilityNodeInfo root =
                findUssdRoot();

        if (root == null) {
            return;
        }

        StringBuilder builder =
                new StringBuilder();

        collectVisibleText(root, builder);

        String screen =
                normalize(builder.toString());

        if (screen.length() == 0
                || screen.equals(lastHandledScreen)) {

            return;
        }

        // Insufficient-balance detection.
        if (step == 8
                && containsAny(
                        screen,
                        "#. more",
                        "# more",
                        "#.more",
                        "#more"
                )
                && containsAny(
                        screen,
                        "0. back",
                        "0 back",
                        "0.back"
                )) {

            active = false;
            processing = false;

            handler.removeCallbacks(watchdogRunnable);

            Log.i(TAG,
                    "INSUFFICIENT BALANCE DETECTED.");

            notifyRequestRejected();

            AccessibilityNodeInfo cancelButton =
                    findCancelButton(root);

            if (cancelButton != null
                    && cancelButton.performAction(
                    AccessibilityNodeInfo.ACTION_CLICK)) {

                Log.i(TAG,
                        "MTN CANCEL button pressed.");

            } else {

                Log.w(TAG,
                        "Could not locate or press MTN CANCEL button.");

                android.widget.Toast.makeText(
                        this,
                        "Rejection detected. Please press CANCEL manually.",
                        android.widget.Toast.LENGTH_LONG
                ).show();
            }

            removeOverlay();

            return;
        }

        String reply =
                getReplyForStep(step, screen);

        if (reply == null) {

            if (overlayView != null) {

                updateOverlayStatus(
                        "Waiting for the next recognized menu (step "
                                + (step + 1)
                                + "). Tap STOP to pause process."
                );
            }

            Log.d(TAG,
                    "No recognized reply for step "
                            + step
                            + ". Screen: "
                            + screen);

            return;
        }

        lastHandledScreen = screen;
        pendingReply = reply;
        processing = true;

        showOverlay("MTN menu detected");

        enterTextAndScheduleSend(
                root,
                reply,
                step
        );
    }


    /**
     * Finds the carrier USSD window rather than our own overlay.
     */
    private AccessibilityNodeInfo findUssdRoot() {

        if (Build.VERSION.SDK_INT >= 21) {

            try {

                List<AccessibilityWindowInfo> windows =
                        getWindows();

                if (windows != null) {

                    int i;

                    for (i = windows.size() - 1; i >= 0; i--) {

                        AccessibilityWindowInfo window =
                                windows.get(i);

                        if (window == null) {
                            continue;
                        }

                        if (window.getType()
                                == AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY) {

                            continue;
                        }

                        AccessibilityNodeInfo root =
                                window.getRoot();

                        if (root != null
                                && findEditableNode(root) != null
                                && findSendButton(root) != null) {

                            return root;
                        }
                    }
                }

            } catch (Exception e) {

                Log.w(TAG,
                        "Could not inspect accessibility windows: "
                                + e.getMessage());
            }
        }

        AccessibilityNodeInfo activeRoot =
                getRootInActiveWindow();

        if (activeRoot != null
                && findEditableNode(activeRoot) != null
                && findSendButton(activeRoot) != null) {

            return activeRoot;
        }

        return null;
    }


    private void enterTextAndScheduleSend(
            AccessibilityNodeInfo root,
            final String reply,
            final int stepBeingSent) {

        AccessibilityNodeInfo editField =
                findEditableNode(root);

        if (editField == null) {

            failAndReveal(
                    "Could not locate the USSD reply field."
            );

            return;
        }

        editField.performAction(
                AccessibilityNodeInfo.ACTION_CLICK
        );

        editField.performAction(
                AccessibilityNodeInfo.ACTION_FOCUS
        );

        Bundle arguments = new Bundle();

        arguments.putCharSequence(
                AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,
                reply
        );

        boolean textSet =
                editField.performAction(
                        AccessibilityNodeInfo.ACTION_SET_TEXT,
                        arguments
                );

        if (!textSet) {

            failAndReveal(
                    "Android did not allow text to be entered into the USSD field."
            );

            return;
        }

        updateOverlayStatus("Sending response...");

        handler.postDelayed(new Runnable() {

            @Override
            public void run() {

                if (!active) {

                    processing = false;

                    return;
                }

                AccessibilityNodeInfo latestRoot =
                        findUssdRoot();

                if (latestRoot == null) {

                    failAndReveal(
                            "The MTN USSD window could not be found. Showing it again."
                    );

                    return;
                }

                AccessibilityNodeInfo sendButton =
                        findSendButton(latestRoot);

                if (sendButton == null) {

                    failAndReveal(
                            "Could not locate the SEND button. Showing the original dialog."
                    );

                    return;
                }

                boolean clicked =
                        sendButton.performAction(
                                AccessibilityNodeInfo.ACTION_CLICK
                        );

                if (!clicked) {

                    failAndReveal(
                            "Android did not allow the SEND button to be pressed."
                    );

                    return;
                }

                step = stepBeingSent + 1;

                lastProgressAt =
                        System.currentTimeMillis();

                processing = false;

                Log.i(TAG,
                        "Submitted step "
                                + stepBeingSent
                                + " reply "
                                + reply);

                if (stepBeingSent == 8) {

                    updateOverlayStatus(
                            "Final confirmation submitted. Waiting for MTN payment result."
                    );

                    Log.i(TAG,
                            "Final USSD confirmation submitted; waiting for the MTN result dialog.");

                    scheduleScan(900L);

                    return;
                }

                updateOverlayStatus("Please Wait...");

                scheduleScan(900L);
            }

        }, SEND_DELAY_MS);
    }


    private void scheduleScan(long delayMs) {

        if (!active) {
            return;
        }

        if (pendingScan != null) {
            handler.removeCallbacks(pendingScan);
        }

        pendingScan = new Runnable() {

            @Override
            public void run() {

                scanAndReply();
            }
        };

        handler.postDelayed(
                pendingScan,
                delayMs
        );
    }


    /** Returns the reply for the current USSD step. */
    private String getReplyForStep(
            int currentStep,
            String screen) {

        switch (currentStep) {

            case 0:

                if (containsAny(
                        screen,
                        "mtn pulse",
                        "mtn",
                        "mashup",
                        "select")) {

                    return "1";
                }

                break;


            case 1:

                if (containsAny(
                        screen,
                        "mashup",
                        "buy for yourself",
                        "select",
                        "self offers",
                        "for self",
                        "for yourself")) {

                    return "1";
                }

                break;


            case 2:

                if (containsAny(
                        screen,
                        "enter an amount",
                        "amount")) {

                    return "1";
                }

                break;


            case 3:

                if (containsAny(
                        screen,
                        "select",
                        "option",
                        "preferred",
                        "amount you want",
                        "how much",
                        "amount in gh",
                        "minimum amount",
                        "maximum amount")) {

                    return "0";
                }

                break;


            case 4:

                String selectedPrefix =
                        selectedOfferReply;

                boolean hasOfferList =
                        containsAny(
                                screen,
                                "gh₵",
                                "gh¢",
                                "ghs",
                                "ghc",
                                "data bundle",
                                "bundle",
                                "select",
                                "mashup",
                                "self offers"
                        );

                boolean hasSelectedNumber =
                        containsAny(
                                screen,
                                selectedPrefix + ".",
                                selectedPrefix + " ",
                                selectedPrefix + ")",
                                selectedPrefix + "-"
                        );

                if (hasOfferList && hasSelectedNumber) {
                    return selectedOfferReply;
                }

                break;


            case 5:

                boolean mentionsMoMo =
                        containsAny(
                                screen,
                                "momo",
                                "mobile money",
                                "mobilemoney"
                        );

                boolean hasOptionTwo =
                        containsAny(
                                screen,
                                "2.",
                                "2 ",
                                "2)",
                                "2-"
                        );

                if (mentionsMoMo && hasOptionTwo) {

                    

                    return "2";
                }

                break;


            case 6:

                // The initial thank-you dialog is handled separately.
                break;


            case 7:

                // Retain the caller-supplied momopin reference.
                String pin = momopin;

                if (containsAny(screen, "authorize")) {
                    return pin;
                }

                break;


            case 8:

                if (containsAny(screen, "yes")) {
                    return "1";
                }

                break;
        }

        return null;
    }


    private void failAndReveal(String message) {

        Log.e(TAG, message);

        active = false;
        processing = false;

        updateOverlayStatus(message);

        handler.postDelayed(new Runnable() {

            @Override
            public void run() {

                removeOverlay();
            }

        }, 350L);
    }


    private void stopOnMainThread(
            String message,
            boolean revealOriginal) {

        active = false;
        processing = false;

        if (pendingScan != null) {

            handler.removeCallbacks(pendingScan);

            pendingScan = null;
        }

        handler.removeCallbacks(watchdogRunnable);

        if (overlayView != null) {

            updateOverlayStatus(message);

            if (revealOriginal) {

                handler.postDelayed(new Runnable() {

                    @Override
                    public void run() {

                        removeOverlay();
                    }

                }, 250L);
            }
        }
    }


    private void showOverlay(String status) {

        if (Build.VERSION.SDK_INT < 22
                || windowManager == null) {

            Log.w(TAG,
                    "Accessibility overlays require Android API 22 or newer.");

            return;
        }

        if (overlayView != null) {

            updateOverlayStatus(status);

            applyOverlayTransparency();

            return;
        }

        FrameLayout root =
                new FrameLayout(this);

        root.setBackgroundColor(Color.TRANSPARENT);

        root.setClickable(true);

        LinearLayout card =
                new LinearLayout(this);

        card.setOrientation(
                LinearLayout.VERTICAL
        );

        card.setPadding(
                dp(24),
                dp(24),
                dp(24),
                dp(24)
        );

        GradientDrawable cardBackground =
                new GradientDrawable();

        cardBackground.setColor(
                Color.argb(getOverlayAlpha(), 30, 43, 62)
        );

        cardBackground.setCornerRadius(dp(20));

        cardBackground.setStroke(
                dp(1),
                Color.argb(getOverlayAlpha(), 66, 91, 121)
        );

        card.setBackground(cardBackground);

        overlayCard = card;

        TextView title =
                new TextView(this);

        title.setText("Lobby MTN Bundle");

        title.setTextColor(Color.WHITE);
        title.setTextSize(21);

        title.setTypeface(
                Typeface.DEFAULT,
                Typeface.BOLD
        );

        card.addView(
                title,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                )
        );

        TextView explanation =
                new TextView(this);

        explanation.setText(
                "The carrier session is still running underneath."
        );

        explanation.setTextColor(Color.rgb(213, 224, 239));
        explanation.setTextSize(14);

        LinearLayout.LayoutParams explanationParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        explanationParams.topMargin = dp(12);

        card.addView(explanation, explanationParams);

        overlayStatus =
                new TextView(this);

        overlayStatus.setText(status);

        overlayStatus.setTextColor(Color.rgb(121, 202, 255));
        overlayStatus.setTextSize(16);

        overlayStatus.setTypeface(
                Typeface.DEFAULT,
                Typeface.BOLD
        );

        LinearLayout.LayoutParams statusParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        statusParams.topMargin = dp(20);

        card.addView(overlayStatus, statusParams);

        TextView safetyNote =
                new TextView(this);

        safetyNote.setText(
                "Verify the transaction details before authorizing any payment."
        );

        safetyNote.setTextColor(Color.rgb(194, 205, 220));
        safetyNote.setTextSize(13);

        LinearLayout.LayoutParams noteParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        noteParams.topMargin = dp(16);

        card.addView(safetyNote, noteParams);

        Button stopButton =
                new Button(this);

        stopButton.setText("STOP (Taking long?)");

        stopButton.setTextSize(14);
        stopButton.setTextColor(Color.WHITE);
        stopButton.setAllCaps(true);

        stopButton.setBackgroundColor(
                Color.argb(getOverlayAlpha(), 26, 111, 176)
        );

        overlayStopButton = stopButton;

        stopButton.setOnClickListener(
                new View.OnClickListener() {

                    @Override
                    public void onClick(View view) {

                        stopOnMainThread(
                                "Stopped by you. Showing the original MTN dialog.",
                                true
                        );
                    }
                }
        );

        LinearLayout.LayoutParams buttonParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        buttonParams.topMargin = dp(22);

        card.addView(stopButton, buttonParams);

        FrameLayout.LayoutParams cardParams =
                new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        Gravity.CENTER
                );

        cardParams.leftMargin = dp(22);
        cardParams.rightMargin = dp(22);

        root.addView(card, cardParams);

        WindowManager.LayoutParams windowParams =
                new WindowManager.LayoutParams(
                        WindowManager.LayoutParams.MATCH_PARENT,
                        WindowManager.LayoutParams.MATCH_PARENT,
                        WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                        PixelFormat.TRANSLUCENT
                );

        windowParams.gravity =
                Gravity.TOP | Gravity.START;

        windowParams.setTitle(
                "Assistant Overlay (Only stop if it takes too long)"
        );

        try {

            windowManager.addView(root, windowParams);

            overlayView = root;

            applyOverlayTransparency();

        } catch (Exception e) {

            overlayView = null;
            overlayStatus = null;
            overlayCard = null;
            overlayStopButton = null;

            Log.e(TAG,
                    "Could not display the accessibility overlay: "
                            + e.getMessage());
        }
    }


    private void updateOverlayStatus(String status) {

        if (overlayStatus != null) {

            overlayStatus.setText(status);
        }
    }


    private void removeOverlay() {

        if (overlayView != null
                && windowManager != null) {

            try {

                windowManager.removeView(overlayView);

            } catch (Exception e) {

                Log.w(TAG,
                        "Overlay removal warning: "
                                + e.getMessage());
            }
        }

        overlayView = null;
        overlayStatus = null;
        overlayCard = null;
        overlayStopButton = null;
    }


    private int dp(int value) {

        float density =
                getResources().getDisplayMetrics().density;

        return (int) (value * density + 0.5f);
    }


    private AccessibilityNodeInfo findEditableNode(
            AccessibilityNodeInfo node) {

        if (node == null) {
            return null;
        }

        CharSequence className =
                node.getClassName();

        if (node.isEditable()
                || (className != null
                && "android.widget.EditText".contentEquals(className))) {

            return node;
        }

        int count = node.getChildCount();

        int i;

        for (i = 0; i < count; i++) {

            AccessibilityNodeInfo child =
                    node.getChild(i);

            AccessibilityNodeInfo found =
                    findEditableNode(child);

            if (found != null) {
                return found;
            }
        }

        return null;
    }


    private AccessibilityNodeInfo findSendButton(
            AccessibilityNodeInfo node) {

        if (node == null) {
            return null;
        }

        String label =
                getNodeLabel(node);

        if (label.equals("send")
                || label.indexOf(" send ") >= 0
                || label.endsWith(" send")
                || label.startsWith("send ")) {

            AccessibilityNodeInfo clickable =
                    findClickableNodeOrParent(node);

            if (clickable != null) {
                return clickable;
            }
        }

        int count = node.getChildCount();

        int i;

        for (i = 0; i < count; i++) {

            AccessibilityNodeInfo child =
                    node.getChild(i);

            AccessibilityNodeInfo found =
                    findSendButton(child);

            if (found != null) {
                return found;
            }
        }

        return null;
    }


    private AccessibilityNodeInfo findCancelButton(
            AccessibilityNodeInfo node) {

        if (node == null) {
            return null;
        }

        String label =
                getNodeLabel(node);

        if (label.equals("cancel")) {

            AccessibilityNodeInfo clickable =
                    findClickableNodeOrParent(node);

            if (clickable != null) {
                return clickable;
            }
        }

        int count = node.getChildCount();

        int i;

        for (i = 0; i < count; i++) {

            AccessibilityNodeInfo found =
                    findCancelButton(node.getChild(i));

            if (found != null) {
                return found;
            }
        }

        return null;
    }


    private AccessibilityNodeInfo findOkButton(
            AccessibilityNodeInfo node) {

        if (node == null) {
            return null;
        }

        String label =
                getNodeLabel(node);

        if (label.equals("ok")) {

            AccessibilityNodeInfo clickable =
                    findClickableNodeOrParent(node);

            if (clickable != null) {
                return clickable;
            }
        }

        int count = node.getChildCount();

        int i;

        for (i = 0; i < count; i++) {

            AccessibilityNodeInfo found =
                    findOkButton(node.getChild(i));

            if (found != null) {
                return found;
            }
        }

        return null;
    }


    private AccessibilityNodeInfo findClickableNodeOrParent(
            AccessibilityNodeInfo node) {

        AccessibilityNodeInfo current = node;

        int depth = 0;

        while (current != null && depth < 5) {

            if (current.isClickable()) {
                return current;
            }

            current = current.getParent();

            depth++;
        }

        return null;
    }


    private String getNodeLabel(
            AccessibilityNodeInfo node) {

        StringBuilder label =
                new StringBuilder();

        CharSequence text =
                node.getText();

        if (text != null) {

            label.append(text.toString()).append(" ");
        }

        CharSequence description =
                node.getContentDescription();

        if (description != null) {

            label.append(description.toString());
        }

        return normalize(label.toString());
    }


    private void collectVisibleText(
            AccessibilityNodeInfo node,
            StringBuilder builder) {

        if (node == null) {
            return;
        }

        CharSequence text =
                node.getText();

        if (text != null && text.length() > 0) {

            builder.append(text).append(" ");
        }

        CharSequence description =
                node.getContentDescription();

        if (description != null && description.length() > 0) {

            builder.append(description).append(" ");
        }

        int count = node.getChildCount();

        int i;

        for (i = 0; i < count; i++) {

            collectVisibleText(
                    node.getChild(i),
                    builder
            );
        }
    }


    private String normalize(String value) {

        if (value == null) {
            return "";
        }

        return value.toLowerCase(Locale.US)
                .replace('\n', ' ')
                .replace('\r', ' ')
                .replaceAll("\\s+", " ")
                .trim();
    }


    private boolean containsAny(
            String value,
            String... terms) {

        if (value == null || terms == null) {
            return false;
        }

        int i;

        for (i = 0; i < terms.length; i++) {

            if (terms[i] != null
                    && value.indexOf(terms[i]) >= 0) {

                return true;
            }
        }

        return false;
    }
}
