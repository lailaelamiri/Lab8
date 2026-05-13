package com.test.myapplication;

import android.animation.ObjectAnimator;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.AccelerateInterpolator;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TextView    whisperScroll;
    private ProgressBar silkRibbon;
    private ImageView   tapestryFrame;
    private Handler     mainHandler;

    private static final String[] TOASTS = {
            "The UI thread is alive — free as morning light.",
            "Still here, still breathing.",
            "Main thread unblocked. All is well."
    };
    private int toastIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        whisperScroll  = findViewById(R.id.whisperScroll);
        silkRibbon     = findViewById(R.id.silkRibbon);
        tapestryFrame  = findViewById(R.id.tapestryFrame);

        Button btnThread = findViewById(R.id.btnSummonThread);
        Button btnAsync  = findViewById(R.id.btnForgeAsync);
        Button btnToast  = findViewById(R.id.btnBreathCheck);

        // Handler wired to the UI thread
        mainHandler = new Handler(Looper.getMainLooper());

        // Instant — proves the main thread is never blocked
        btnToast.setOnClickListener(v -> {
            String msg = TOASTS[toastIndex % TOASTS.length];
            toastIndex++;
            Toast.makeText(getApplicationContext(), msg, Toast.LENGTH_SHORT).show();
        });

        btnThread.setOnClickListener(v -> fetchImageWithThread());
        btnAsync.setOnClickListener(v  -> new HeavyCalcTask().execute());
    }

    // ─────────────────────────────────────────────────────────────────
    //  PART 1 — THREAD
    //  A background thread fetches the image without touching the UI.
    //  Handler.post() brings the result back to the main thread safely.
    // ─────────────────────────────────────────────────────────────────
    private void fetchImageWithThread() {
        silkRibbon.setProgress(0);
        setStatus("A background thread stirs — fetching the image quietly...");

        new Thread(() -> {

            // Simulate network delay on the worker thread
            sleep(1300);

            // Decode image (safe on a background thread)
            Bitmap bmp = BitmapFactory.decodeResource(
                    getResources(), R.mipmap.ic_launcher);

            // Post back to the UI thread — only here can we touch views
            mainHandler.post(() -> {
                tapestryFrame.setImageBitmap(bmp);

                // Gentle float-up animation
                ObjectAnimator up = ObjectAnimator.ofFloat(tapestryFrame, "translationY", 0f, -50f);
                up.setDuration(500);
                up.setInterpolator(new AccelerateInterpolator());
                up.start();

                mainHandler.postDelayed(() -> {
                    ObjectAnimator down = ObjectAnimator.ofFloat(tapestryFrame, "translationY", -50f, 0f);
                    down.setDuration(350);
                    down.start();
                }, 550);

                silkRibbon.setProgress(100);
                setStatus("Image arrived. The thread rested its work on the main canvas.");

                mainHandler.postDelayed(() -> {
                    silkRibbon.setProgress(0);
                    setStatus("Quiet again. Awaiting your next move.");
                }, 2800);
            });

        }).start();
    }

    // ─────────────────────────────────────────────────────────────────
    //  PART 2 — ASYNCTASK
    //  onPreExecute / doInBackground / onProgressUpdate / onPostExecute
    //  all have clearly defined thread contexts.
    // ─────────────────────────────────────────────────────────────────
    private class HeavyCalcTask extends AsyncTask<Void, Integer, Long> {

        // UI thread — runs before background work
        @Override
        protected void onPreExecute() {
            silkRibbon.setProgress(0);
            setStatus("AsyncTask opens its ledger — calculating, step by step...");
        }

        // Worker thread — never touch views here
        @Override
        protected Long doInBackground(Void... voids) {
            long result = 0;
            for (int step = 1; step <= 100; step++) {
                for (int k = 0; k < 200_000; k++) {
                    result += (step * k) % 7;
                }
                publishProgress(step); // triggers onProgressUpdate on UI thread
            }
            return result;
        }

        // UI thread — called each time publishProgress() fires
        @Override
        protected void onProgressUpdate(Integer... values) {
            int step = values[0];
            silkRibbon.setProgress(step);
            if (step % 10 == 0) {
                setStatus("Progress: " + step + " of 100 steps complete.");
            }
        }

        // UI thread — called with the value returned by doInBackground
        @Override
        protected void onPostExecute(Long result) {
            silkRibbon.setProgress(0);
            setStatus("Done. The ledger closes: result is "
                    + String.format("%,d", result) + ".");
        }
    }

    // ─────────────────────────────────────────────────────────────────
    //  Helpers
    // ─────────────────────────────────────────────────────────────────
    private void setStatus(String text) {
        whisperScroll.setText(text);
    }

    private void sleep(long ms) {
        try { Thread.sleep(ms); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}