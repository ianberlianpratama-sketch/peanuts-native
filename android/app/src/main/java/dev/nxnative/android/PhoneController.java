package dev.nxnative.android;

import android.app.Activity;
import android.graphics.Color;
import android.view.View;
import android.widget.FrameLayout;

/**
 * Full-screen virtual controller on the built-in phone display while the game runs on a TV, monitor, or Samsung DeX display.
 * Wraps a remote {@link TouchControls} view over a dark background and yields the game display's own overlay while active.
 */
public final class PhoneController {
    private static TouchControls current;

    private PhoneController() {}

    /** Builds the phone controller view for {@code titleId} with {@code onHome} wired to the virtual Home button. */
    public static View create(Activity activity, String titleId, Runnable onHome) {
        if (current != null) release();
        FrameLayout root = new FrameLayout(activity);
        root.setBackgroundColor(Color.parseColor("#0E1116"));
        TouchControls tc = TouchControls.forPhoneController(activity, titleId);
        tc.onHome = onHome;
        root.addView(tc, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        current = tc;
        return root;
    }

    /** Attaches the current phone controller to the host and refreshes its layout preferences. */
    public static void start() {
        TouchControls tc = current;
        if (tc == null) return;
        TouchControls.attachRemote(tc);
        tc.refreshPrefs();
    }

    /** Detaches the phone controller from the host and restores the game display's own controls. */
    public static void stop() {
        TouchControls tc = current;
        if (tc == null || TouchControls.isRemoteAttached(tc)) TouchControls.attachRemote(null);
    }

    /** Stops and releases the current phone controller view reference. */
    public static void release() {
        stop();
        current = null;
    }

    /** Returns whether a phone controller is currently attached to the host. */
    public static boolean isActive() {
        return TouchControls.hasActiveRemote();
    }
}
