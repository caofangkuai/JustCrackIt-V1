package com.cfks.fuckzyb.justcrackit;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.DecimalFormat;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okio.Buffer;
import okio.BufferedSource;
import okio.ForwardingSource;
import okio.Okio;
import okio.Source;

public class FileDownloader {
    private static final String TAG = "FileDownloader";
    private static final int TIME_OUT = 30; // 超时时间(秒)
    private static final int BUFFER_SIZE = 1024 * 32; // 缓冲区大小(32KB)
    private static final int MAX_RETRIES = 3; // 最大重试次数
    private static final String CHANNEL_ID = "download_channel";
    private static final String CHANNEL_NAME = "Download Service";
    private static final String CHANNEL_DESC = "Shows download progress";
    private static final int NOTIFICATION_ID_BASE = 1000;

    // 下载任务缓存
    private static final Map<String, DownloadTask> taskCache = new ConcurrentHashMap<>();
    private static int notificationIdCounter = 0;

    private Context context;
    private OkHttpClient client;
    private Handler handler = new Handler(Looper.getMainLooper());

    public FileDownloader(Context context) {
        this.context = context;
        this.client = new OkHttpClient.Builder()
                .connectTimeout(TIME_OUT, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(TIME_OUT, java.util.concurrent.TimeUnit.SECONDS)
                .writeTimeout(TIME_OUT, java.util.concurrent.TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build();
        createNotificationChannel();
    }

    public void download(String url, String savePath, boolean showProgress) {
        download(url, savePath, showProgress, null);
    }

    public void download(String url, String savePath, boolean showProgress, DownloadCallback callback) {
        if (taskCache.containsKey(url)) {
            return;
        }

        DownloadTask task = new DownloadTask(url, savePath, showProgress, callback);
        taskCache.put(url, task);
        task.start();
    }

    public void cancel(String url) {
        DownloadTask task = taskCache.remove(url);
        if (task != null) {
            task.cancel();
        }
    }

    public void cancelAll() {
        for (String url : taskCache.keySet()) {
            cancel(url);
        }
    }

    public boolean isDownloading(String url) {
        return taskCache.containsKey(url);
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_LOW);
            channel.setDescription(CHANNEL_DESC);
            channel.setShowBadge(false);
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    public interface DownloadCallback {
        void onStart();
        void onProgress(long currentSize, long totalSize, long speed, int percent, long remainingTime);
        void onFinish(File file);
        void onError(Exception e);
    }

    private class DownloadTask {
        private String urlStr;
        private String savePath;
        private boolean showProgress;
        private DownloadCallback callback;

        private volatile boolean cancelled = false;
        private int retryCount = 0;
        private Call currentCall;
        private int notificationId;

        public DownloadTask(String urlStr, String savePath, boolean showProgress, DownloadCallback callback) {
            this.urlStr = urlStr;
            this.savePath = savePath;
            this.showProgress = showProgress;
            this.callback = callback;
            this.notificationId = NOTIFICATION_ID_BASE + notificationIdCounter++;
        }

        public void start() {
            if (callback != null) {
                handler.post(callback::onStart);
            }
            downloadWithRetry();
        }

        private void downloadWithRetry() {
            if (cancelled || retryCount > MAX_RETRIES) {
                if (callback != null && retryCount > MAX_RETRIES) {
                    handler.post(() -> callback.onError(new RuntimeException("下载失败，已重试" + MAX_RETRIES + "次")));
                }
                taskCache.remove(urlStr);
                return;
            }

            final long existingSize = new File(savePath).exists() ? new File(savePath).length() : 0;

            Request.Builder requestBuilder = new Request.Builder().url(urlStr);
            if (existingSize > 0) {
                requestBuilder.addHeader("Range", "bytes=" + existingSize + "-");
            }

            Request request = requestBuilder.build();
            currentCall = client.newCall(request);

            currentCall.enqueue(new Callback() {
                @Override
                public void onFailure(@NonNull Call call, @NonNull IOException e) {
                    if (!cancelled) {
                        retryCount++;
                        handler.postDelayed(() -> downloadWithRetry(), 1000 * retryCount);
                    }
                }

                @Override
                public void onResponse(@NonNull Call call, @NonNull Response response) {
                    if (cancelled) {
                        taskCache.remove(urlStr);
                        return;
                    }

                    if (!response.isSuccessful()) {
                        if (response.code() == 416) { // Range Not Satisfiable - file already complete
                            File file = new File(savePath);
                            handler.post(() -> {
                                taskCache.remove(urlStr);
                                if (callback != null) callback.onFinish(file);
                            });
                            return;
                        }
                        onFailure(call, new IOException("HTTP " + response.code()));
                        return;
                    }

                    try {
                        File file = new File(savePath);
                        File parentDir = file.getParentFile();
                        if (parentDir != null && !parentDir.exists()) {
                            parentDir.mkdirs();
                        }

                        long totalSize;
                        if (existingSize == 0) {
                            totalSize = response.body().contentLength();
                            if (totalSize <= 0) {
                                throw new RuntimeException("无法获取文件大小");
                            }
                        } else {
                            totalSize = response.body().contentLength() + existingSize;
                            if (response.code() == 206) { // Partial Content
                                // Content-Range: bytes 100-200/300
                                String contentRange = response.header("Content-Range");
                                if (contentRange != null) {
                                    String[] parts = contentRange.split("/");
                                    if (parts.length == 2) {
                                        totalSize = Long.parseLong(parts[1]);
                                    }
                                }
                            }
                        }

                        final long finalTotalSize = totalSize;

                        InputStream input;
                        if (existingSize > 0 && response.code() == 206) {
                            input = new CountingInputStream(response.body().byteStream(), existingSize, finalTotalSize);
                        } else {
                            if (existingSize > 0) {
                                file.delete();
                            }
                            input = new CountingInputStream(response.body().byteStream(), 0, finalTotalSize);
                        }

                        OutputStream output = new FileOutputStream(file, existingSize > 0 && response.code() == 206);
                        byte[] buffer = new byte[BUFFER_SIZE];
                        int bytesRead;

                        while ((bytesRead = input.read(buffer)) != -1) {
                            if (cancelled) {
                                output.close();
                                input.close();
                                taskCache.remove(urlStr);
                                return;
                            }
                            output.write(buffer, 0, bytesRead);
                        }

                        output.close();
                        input.close();

                        final File finalFile = file;
                        handler.post(() -> {
                            taskCache.remove(urlStr);
                            if (callback != null) callback.onFinish(finalFile);
                        });

                    } catch (Exception e) {
                        if (!cancelled) {
                            retryCount++;
                            handler.postDelayed(() -> downloadWithRetry(), 1000 * retryCount);
                        }
                    }
                }
            });
        }

        public void cancel() {
            cancelled = true;
            if (currentCall != null) {
                currentCall.cancel();
            }
        }

        private class CountingInputStream extends InputStream {
            private InputStream delegate;
            private long totalSize;
            private long downloadedSize;
            private long lastUpdateSize;
            private long lastUpdateTime;
            private long speed;

            public CountingInputStream(InputStream delegate, long existingSize, long totalSize) {
                this.delegate = delegate;
                this.totalSize = totalSize;
                this.downloadedSize = existingSize;
                this.lastUpdateSize = existingSize;
                this.lastUpdateTime = System.currentTimeMillis();
            }

            @Override
            public int read() throws IOException {
                int b = delegate.read();
                if (b != -1) {
                    downloadedSize++;
                    maybeUpdateProgress();
                }
                return b;
            }

            @Override
            public int read(byte[] buffer) throws IOException {
                int bytesRead = delegate.read(buffer);
                if (bytesRead > 0) {
                    downloadedSize += bytesRead;
                    maybeUpdateProgress();
                }
                return bytesRead;
            }

            @Override
            public int read(byte[] buffer, int offset, int length) throws IOException {
                int bytesRead = delegate.read(buffer, offset, length);
                if (bytesRead > 0) {
                    downloadedSize += bytesRead;
                    maybeUpdateProgress();
                }
                return bytesRead;
            }

            private void maybeUpdateProgress() {
                long now = System.currentTimeMillis();
                if (now - lastUpdateTime > 200) {
                    long elapsed = now - lastUpdateTime;
                    long bytesDownloaded = downloadedSize - lastUpdateSize;
                    speed = (long) (bytesDownloaded * 1000.0 / elapsed);
                    lastUpdateSize = downloadedSize;
                    lastUpdateTime = now;

                    int percent = (int) (downloadedSize * 100 / totalSize);
                    long remainingTime = speed > 0 ? (totalSize - downloadedSize) / speed : 0;

                    if (showProgress) {
                        updateNotification(percent, speed, remainingTime);
                    }

                    if (callback != null) {
                        final int fPercent = percent;
                        final long fSpeed = speed;
                        final long fRemaining = remainingTime;
                        final long fDownloaded = downloadedSize;
                        final long fTotal = totalSize;
                        handler.post(() -> callback.onProgress(fDownloaded, fTotal, fSpeed, fPercent, fRemaining));
                    }
                }
            }

            @Override
            public void close() throws IOException {
                delegate.close();
            }
        }

        private void updateNotification(int percent, long speed, long remainingTime) {
            String currentSizeStr = formatFileSize(getCurrentDownloadedSize());
            String totalSizeStr = formatFileSize(totalSize);
            String speedStr = formatFileSize(speed) + "/s";
            String timeStr = formatTime(remainingTime);

            String message = String.format("%s/%s %s %d%% 剩余 %s",
                    currentSizeStr, totalSizeStr, speedStr, percent, timeStr);

            NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                    .setContentTitle("正在下载")
                    .setContentText(message)
                    .setSmallIcon(android.R.drawable.stat_sys_download)
                    .setProgress(100, percent, false)
                    .setOngoing(true)
                    .setOnlyAlertOnce(true);

            try {
                NotificationManagerCompat.from(context).notify(notificationId, builder.build());
            } catch (Exception e) {
                // Ignore notification errors
            }
        }

        private long getCurrentDownloadedSize() {
            File file = new File(savePath);
            return file.exists() ? file.length() : 0;
        }
    }

    private String formatFileSize(long size) {
        if (size < 1024) {
            return size + "B";
        } else if (size < 1024 * 1024) {
            return new DecimalFormat("#.##").format(size / 1024.0) + "KB";
        } else if (size < 1024 * 1024 * 1024) {
            return new DecimalFormat("#.##").format(size / (1024.0 * 1024)) + "MB";
        } else {
            return new DecimalFormat("#.##").format(size / (1024.0 * 1024 * 1024)) + "GB";
        }
    }

    private String formatTime(long seconds) {
        if (seconds < 60) {
            return seconds + "秒";
        } else if (seconds < 3600) {
            return (seconds / 60) + "分" + (seconds % 60) + "秒";
        } else {
            return (seconds / 3600) + "时" + ((seconds % 3600) / 60) + "分" + (seconds % 60) + "秒";
        }
    }
}
