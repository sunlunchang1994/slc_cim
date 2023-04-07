package android.app;

import android.content.Context;

/**
 * @author slc
 * @date 2022/03/30 下午 4:28
 */
public class Notification {
    public static class Builder {
        public Builder(Context context, String channelId) {
        }

        public Builder(Context context) {
        }

        public Builder setContentTitle(String title) {
            return this;
        }

        public Builder setAutoCancel(boolean autoCancel) {
            return this;
        }

        public Builder setOngoing(boolean ongoing) {
            return this;
        }

        public Builder setSmallIcon(int icon) {
            return this;
        }

        public Builder setWhen(long when) {
            return this;
        }

        public Builder setContentIntent(PendingIntent pendingIntent) {
            return this;
        }

        public Builder setContentText(String text) {
            return this;
        }


        public Notification build() {
            return new Notification();
        }
    }
}
