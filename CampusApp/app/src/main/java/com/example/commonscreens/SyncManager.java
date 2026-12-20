package com.example.commonscreens;

import android.content.Context;
import android.widget.Toast;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

// Offline-first sync: courses saved offline are pushed to the cloud (web service) when online
public class SyncManager {

    public static void run(Context ctx, DbHelper db, Runnable after) {
        List<Course> pending = db.getUnsynced();

        if (pending.isEmpty()) {
            Toast.makeText(ctx, R.string.sync_nothing, Toast.LENGTH_SHORT).show();
            if (after != null) after.run();
            return;
        }
        if (!NetUtils.isOnline(ctx)) {
            Toast.makeText(ctx, R.string.sync_offline, Toast.LENGTH_LONG).show();
            return;
        }

        AtomicInteger ok = new AtomicInteger();
        AtomicInteger left = new AtomicInteger(pending.size());

        for (Course c : pending) {
            Post body = new Post(1, 0, c.title,
                    "Course synced from Campus App (teacher: " + c.teacher + ")");
            ApiClient.get().createPost(body).enqueue(new Callback<Post>() {
                @Override
                public void onResponse(Call<Post> call, Response<Post> response) {
                    if (response.isSuccessful()) {
                        db.markSynced(c.id);
                        ok.incrementAndGet();
                    }
                    finishOne();
                }

                @Override
                public void onFailure(Call<Post> call, Throwable t) {
                    finishOne();
                }

                private void finishOne() {
                    if (left.decrementAndGet() > 0) return;   // wait for the others

                    int done = ok.get();
                    if (done > 0) {
                        AppPrefs.setLastSync(ctx, System.currentTimeMillis());
                        String msg = ctx.getString(R.string.sync_done, done);
                        Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show();
                        NotificationHelper.show(ctx, ctx.getString(R.string.sync_notif_title), msg);
                    }
                    if (done < pending.size()) {
                        Toast.makeText(ctx, R.string.sync_failed, Toast.LENGTH_SHORT).show();
                    }
                    if (after != null) after.run();
                }
            });
        }
    }
}
