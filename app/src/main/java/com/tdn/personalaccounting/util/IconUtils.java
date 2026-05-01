package com.tdn.personalaccounting.util;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.PathParser;

import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.repository.entity.Ledger;

public class IconUtils {

    public static void setProfileIcon(ImageView imageView, String iconPath) {
        if (imageView == null || iconPath == null) return;

        Context context = imageView.getContext();
        
        // Reset tint for custom images
        imageView.setImageTintList(null);

        if (iconPath.startsWith("content://") || iconPath.startsWith("file://")) {
            try {
                android.net.Uri uri = android.net.Uri.parse(iconPath);
                // Try to take persistable URI permission if it's a content URI
                try {
                    context.getContentResolver().takePersistableUriPermission(uri, 
                            android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);
                } catch (Exception ignored) {}
                
                imageView.setImageURI(uri);
                return;
            } catch (Exception e) {
                Log.e("IconUtils", "Error loading profile image URI: " + iconPath, e);
            }
        }

        // Fallback to drawable resource
        int resId = context.getResources().getIdentifier(iconPath, "drawable", context.getPackageName());
        imageView.setImageResource(resId != 0 ? resId : R.drawable.ic_account_circle);
        
        TypedValue typedValue = new TypedValue();
        int color;
        if (context.getTheme().resolveAttribute(androidx.appcompat.R.attr.colorPrimary, typedValue, true)) {
            color = typedValue.data;
        } else {
            color = ContextCompat.getColor(context, R.color.primary);
        }
        imageView.setImageTintList(ColorStateList.valueOf(color));
    }

    public static Drawable getLedgerIcon(Context context, String svgPathData, int iconResId, Ledger.LedgerType type) {
        int colorRes;
        switch (type) {
            case CURRENT_ASSET:
            case FIX_ASSET:
                colorRes = R.color.color_assets;
                break;
            case CURRENT_LIABILITY:
            case LONG_TERM_LIABILITY:
                colorRes = R.color.color_liabilities;
                break;
            case INCOME:
                colorRes = R.color.color_income;
                break;
            case EXPENSE:
                colorRes = R.color.color_expenses;
                break;
            default:
                TypedValue typedValue = new TypedValue();
                if (context.getTheme().resolveAttribute(R.attr.textColor, typedValue, true)) {
                    return getLedgerIcon(context, svgPathData, iconResId, typedValue.data);
                } else {
                    context.getTheme().resolveAttribute(android.R.attr.textColorPrimary, typedValue, true);
                    return getLedgerIcon(context, svgPathData, iconResId, typedValue.data);
                }
        }
        return getLedgerIcon(context, svgPathData, iconResId, ContextCompat.getColor(context, colorRes));
    }

    public static Drawable getLedgerIcon(Context context, String svgPathData, int iconResId) {
        // Try to get 'textColor' custom attribute first, fall back to textColorPrimary
        int color;
        TypedValue typedValue = new TypedValue();
        if (context.getTheme().resolveAttribute(R.attr.textColor, typedValue, true)) {
            color = typedValue.data;
        } else {
            context.getTheme().resolveAttribute(android.R.attr.textColorPrimary, typedValue, true);
            color = typedValue.data;
        }
        return getLedgerIcon(context, svgPathData, iconResId, color);
    }

    public static Drawable getLedgerIcon(Context context, String svgPathData, int iconResId, int color) {
        if (!TextUtils.isEmpty(svgPathData)) {
            try {
                return new PathDrawable(svgPathData, color);
            } catch (Exception ignored) {
            }
        }
        Drawable drawable = ContextCompat.getDrawable(context, iconResId != 0 ? iconResId : R.drawable.ic_account_circle);
        if (drawable != null) {
            drawable = drawable.mutate();
            drawable.setTint(color);
        }
        return drawable;
    }

    public static class PathDrawable extends Drawable {
        private final Path path;
        private final Paint paint;

        public PathDrawable(String pathData, int color) {
            this.path = PathParser.createPathFromPathData(pathData);
            this.paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            this.paint.setColor(color);
            this.paint.setStyle(Paint.Style.FILL);
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            Rect r = getBounds();
            if (path == null || r.isEmpty()) return;

            canvas.save();
            // Standard Material icons use a 24x24 viewport
            float scaleX = r.width() / 24f;
            float scaleY = r.height() / 24f;
            canvas.translate(r.left, r.top);
            canvas.scale(scaleX, scaleY);
            canvas.drawPath(path, paint);
            canvas.restore();
        }

        @Override
        public int getIntrinsicWidth() {
            return 24;
        }

        @Override
        public int getIntrinsicHeight() {
            return 24;
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(@Nullable ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
