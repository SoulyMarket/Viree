/*
 * Projet       : RideCrew
 * Fichier      : RideMapView.java
 * Description  : Vue personnalisee de carte : routes (7dp), point de l'utilisateur, coequipiers avec etiquette, epingle.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.ridecrew.app.R;

import java.util.ArrayList;
import java.util.List;

/**
 * Carte stylisee dessinee en code (fond #10090B, routes de 7dp). Les coordonnees sont normalisees entre 0 et 1.
 * Dans cette premiere etape elle affiche des donnees fictives ; une vraie carte (osmdroid) la remplacera plus tard.
 */
public class RideMapView extends View {

    /** Une route : suite de points (x, y) normalises. */
    public static class Route {
        public final float[] xy;
        public final boolean primary;

        public Route(float[] xy, boolean primary) {
            this.xy = xy;
            this.primary = primary;
        }
    }

    /** Un motard affiche sur la carte. */
    public static class Rider {
        public final String label;
        public float x;
        public float y;
        public final boolean self;

        public Rider(String label, float x, float y, boolean self) {
            this.label = label;
            this.x = x;
            this.y = y;
            this.self = self;
        }
    }

    public interface OnMapTapListener {
        void onTap(float normX, float normY);
    }

    private final Paint bgPaint = new Paint();
    private final Paint roadPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint routePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotFill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint selfRing = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final float density;

    private final List<Route> routes = new ArrayList<>();
    private final List<Rider> riders = new ArrayList<>();
    private float pinX = -1f;
    private float pinY = -1f;
    private OnMapTapListener tapListener;

    public RideMapView(Context context) {
        this(context, null);
    }

    public RideMapView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        density = getResources().getDisplayMetrics().density;
        bgPaint.setColor(ContextCompat.getColor(context, R.color.map_bg));
        roadPaint.setColor(ContextCompat.getColor(context, R.color.border_card));
        roadPaint.setStyle(Paint.Style.STROKE);
        roadPaint.setStrokeWidth(3f * density);
        roadPaint.setStrokeCap(Paint.Cap.ROUND);
        routePaint.setStyle(Paint.Style.STROKE);
        routePaint.setStrokeWidth(getResources().getDimension(R.dimen.route_width));
        routePaint.setStrokeCap(Paint.Cap.ROUND);
        routePaint.setStrokeJoin(Paint.Join.ROUND);
        dotFill.setColor(ContextCompat.getColor(context, R.color.border_input));
        dotStroke.setColor(ContextCompat.getColor(context, R.color.text_primary));
        dotStroke.setStyle(Paint.Style.STROKE);
        dotStroke.setStrokeWidth(2f * density);
        selfRing.setColor(ContextCompat.getColor(context, R.color.primary));
        selfRing.setStyle(Paint.Style.STROKE);
        selfRing.setStrokeWidth(6f * density);
        pinPaint.setColor(ContextCompat.getColor(context, R.color.accent));
        textPaint.setColor(ContextCompat.getColor(context, R.color.text_primary));
        textPaint.setTextSize(13f * getResources().getDisplayMetrics().scaledDensity);
        Typeface inter = ResourcesCompat.getFont(context, R.font.inter_semibold);
        if (inter != null) textPaint.setTypeface(inter);
        setContentDescription(context.getString(R.string.map_description));
    }

    public void setRoutes(List<Route> value) {
        routes.clear();
        if (value != null) routes.addAll(value);
        invalidate();
    }

    public void setRiders(List<Rider> value) {
        riders.clear();
        if (value != null) riders.addAll(value);
        invalidate();
    }

    public void setPin(float x, float y) {
        pinX = x;
        pinY = y;
        invalidate();
    }

    public void setOnMapTapListener(OnMapTapListener l) {
        tapListener = l;
    }

    /** Place le point "Moi" sur la route principale, a la fraction donnee (0 = depart, 1 = arrivee). */
    public void setSelfProgress(float fraction) {
        Route main = primaryRoute();
        if (main == null) return;
        float[] p = pointAt(main.xy, fraction);
        for (Rider r : riders) {
            if (r.self) {
                r.x = p[0];
                r.y = p[1];
            }
        }
        invalidate();
    }

    @Nullable
    private Route primaryRoute() {
        for (Route r : routes) if (r.primary) return r;
        return routes.isEmpty() ? null : routes.get(0);
    }

    /** Point situe a la fraction f de la longueur totale de la polyligne. */
    public static float[] pointAt(float[] xy, float f) {
        int n = xy.length / 2;
        if (n == 0) return new float[]{0.5f, 0.5f};
        if (n == 1) return new float[]{xy[0], xy[1]};
        float total = 0f;
        for (int i = 1; i < n; i++) total += dist(xy, i - 1, i);
        float target = Math.max(0f, Math.min(1f, f)) * total;
        float acc = 0f;
        for (int i = 1; i < n; i++) {
            float seg = dist(xy, i - 1, i);
            if (acc + seg >= target && seg > 0f) {
                float t = (target - acc) / seg;
                return new float[]{xy[(i - 1) * 2] + t * (xy[i * 2] - xy[(i - 1) * 2]),
                        xy[(i - 1) * 2 + 1] + t * (xy[i * 2 + 1] - xy[(i - 1) * 2 + 1])};
            }
            acc += seg;
        }
        return new float[]{xy[(n - 1) * 2], xy[(n - 1) * 2 + 1]};
    }

    private static float dist(float[] xy, int a, int b) {
        float dx = xy[b * 2] - xy[a * 2];
        float dy = xy[b * 2 + 1] - xy[a * 2 + 1];
        return (float) Math.sqrt(dx * dx + dy * dy);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth();
        float h = getHeight();
        canvas.drawRect(0, 0, w, h, bgPaint);

        // Reseau routier decoratif, comme sur la maquette.
        drawRoad(canvas, w, h, -0.03f, 0.2f, 0.4f, 0.3f, 0.65f, 0.16f, 1.03f, 0.23f);
        drawRoad(canvas, w, h, 0.1f, 1.02f, 0.23f, 0.68f, 0.05f, 0.45f);
        drawRoad(canvas, w, h, 1.03f, 0.68f, 0.7f, 0.6f, 0.59f, 0.34f, 0.65f, 0.16f);
        drawRoad(canvas, w, h, 0.23f, 0.68f, 0.7f, 0.6f);

        // Routes : les alternatives en gris, la principale en #963849.
        for (Route r : routes) if (!r.primary) drawRoute(canvas, r, w, h);
        for (Route r : routes) if (r.primary) drawRoute(canvas, r, w, h);

        if (pinX >= 0f) {
            float px = pinX * w;
            float py = pinY * h;
            canvas.drawCircle(px, py, 10f * density, pinPaint);
            canvas.drawCircle(px, py, 4f * density, bgPaint);
        }

        // Motards : d'abord les autres, puis l'utilisateur au-dessus.
        for (Rider r : riders) if (!r.self) drawRider(canvas, r, w, h);
        for (Rider r : riders) if (r.self) drawRider(canvas, r, w, h);
    }

    private void drawRoad(Canvas canvas, float w, float h, float... pts) {
        path.reset();
        for (int i = 0; i < pts.length / 2; i++) {
            float x = pts[i * 2] * w;
            float y = pts[i * 2 + 1] * h;
            if (i == 0) path.moveTo(x, y); else path.lineTo(x, y);
        }
        canvas.drawPath(path, roadPaint);
    }

    private void drawRoute(Canvas canvas, Route r, float w, float h) {
        path.reset();
        int n = r.xy.length / 2;
        for (int i = 0; i < n; i++) {
            float x = r.xy[i * 2] * w;
            float y = r.xy[i * 2 + 1] * h;
            if (i == 0) path.moveTo(x, y); else path.lineTo(x, y);
        }
        routePaint.setColor(ContextCompat.getColor(getContext(), r.primary ? R.color.route_line : R.color.route_alt));
        canvas.drawPath(path, routePaint);
    }

    private void drawRider(Canvas canvas, Rider r, float w, float h) {
        float cx = r.x * w;
        float cy = r.y * h;
        if (r.self) {
            // Point blanc entoure d'un anneau bordeaux.
            canvas.drawCircle(cx, cy, 8f * density, whiteFill());
            canvas.drawCircle(cx, cy, 11f * density, selfRing);
        } else {
            canvas.drawCircle(cx, cy, 13f * density, dotFill);
            canvas.drawCircle(cx, cy, 13f * density, dotStroke);
        }
        canvas.drawText(r.label, cx + 18f * density, cy + 5f * density, textPaint);
    }

    private Paint whiteFillPaint;

    private Paint whiteFill() {
        if (whiteFillPaint == null) {
            whiteFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            whiteFillPaint.setColor(ContextCompat.getColor(getContext(), R.color.text_primary));
        }
        return whiteFillPaint;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (tapListener != null && event.getAction() == MotionEvent.ACTION_UP && getWidth() > 0 && getHeight() > 0) {
            tapListener.onTap(event.getX() / getWidth(), event.getY() / getHeight());
            performClick();
            return true;
        }
        return tapListener != null || super.onTouchEvent(event);
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }
}
