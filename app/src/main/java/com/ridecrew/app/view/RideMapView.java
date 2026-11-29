/*
 * Projet       : Viree
 * Fichier      : RideMapView.java
 * Description  : Vue personnalisee de carte : routes qui se tracent, motards qui glissent, point de l'utilisateur pulsant, epingle.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.view;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.ridecrew.app.R;
import com.ridecrew.app.util.Motion;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Carte stylisee dessinee en code (fond #10090B, routes de 7dp). Les coordonnees sont normalisees entre 0 et 1.
 * Mouvement : la route principale se trace progressivement quand elle change, les motards glissent d'une position a
 * l'autre au lieu de sauter, et un anneau pulse autour du point de l'utilisateur.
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

    private static final long MOVE_MS = 950;

    private final Paint bgPaint = new Paint();
    private final Paint roadPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint routePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotFill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint selfRing = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint selfFill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pulsePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelChipPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final android.graphics.RectF labelChip = new android.graphics.RectF();
    private final List<android.graphics.RectF> placedLabels = new ArrayList<>();
    private final Paint pinPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final Path segment = new Path();
    private final float density;

    private final List<Route> routes = new ArrayList<>();
    private final List<Rider> riders = new ArrayList<>();
    private float[] dispX = new float[0];
    private float[] dispY = new float[0];
    private float[] fromX = new float[0];
    private float[] fromY = new float[0];
    private float[] toX = new float[0];
    private float[] toY = new float[0];
    private float pinX = -1f;
    private float pinY = -1f;
    private OnMapTapListener tapListener;

    private float reveal = 1f;
    private int routeSignature;
    private ValueAnimator revealAnim;
    private ValueAnimator moveAnim;
    private ValueAnimator pulseAnim;
    private float pulse;

    public RideMapView(Context context) {
        this(context, null);
    }

    public RideMapView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        density = getResources().getDisplayMetrics().density;
        float radius = 0f;
        if (attrs != null) {
            android.content.res.TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.RideMapView);
            radius = a.getDimension(R.styleable.RideMapView_cornerRadius, 0f);
            a.recycle();
        }
        if (radius > 0f) {
            // Coins arrondis propres a la vue (valable des Android 5) : la carte est rognee selon son contour.
            final float r = radius;
            setOutlineProvider(new android.view.ViewOutlineProvider() {
                @Override
                public void getOutline(View view, android.graphics.Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), r);
                }
            });
            setClipToOutline(true);
        }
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
        selfFill.setColor(ContextCompat.getColor(context, R.color.text_primary));
        pulsePaint.setColor(ContextCompat.getColor(context, R.color.accent));
        pulsePaint.setStyle(Paint.Style.STROKE);
        pulsePaint.setStrokeWidth(2f * density);
        pinPaint.setColor(ContextCompat.getColor(context, R.color.accent));
        textPaint.setColor(ContextCompat.getColor(context, R.color.text_primary));
        labelChipPaint.setColor(ContextCompat.getColor(context, R.color.map_bg));
        labelChipPaint.setAlpha(210);
        textPaint.setTextSize(13f * getResources().getDisplayMetrics().scaledDensity);
        Typeface inter = ResourcesCompat.getFont(context, R.font.arimo_bold);
        if (inter != null) textPaint.setTypeface(inter);
        setContentDescription(context.getString(R.string.map_description));
    }

    // ------------------------------------------------------------------ donnees
    /** Definit les routes. Si la route principale change, elle se retrace de zero a un. */
    public void setRoutes(List<Route> value) {
        routes.clear();
        if (value != null) routes.addAll(value);
        Route main = primaryRoute();
        int signature = main == null ? 0 : Arrays.hashCode(main.xy);
        if (signature != routeSignature) {
            routeSignature = signature;
            startReveal();
        }
        invalidate();
    }

    /** Definit les motards. Ceux deja presents glissent depuis leur position affichee jusqu'a la nouvelle. */
    public void setRiders(List<Rider> value) {
        Map<String, float[]> previous = currentPositions();
        riders.clear();
        if (value != null) riders.addAll(value);
        applyTargets(previous);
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
        Map<String, float[]> previous = currentPositions();
        for (Rider r : riders) {
            if (r.self) {
                r.x = p[0];
                r.y = p[1];
            }
        }
        applyTargets(previous);
    }

    @Nullable
    private Route primaryRoute() {
        for (Route r : routes) if (r.primary) return r;
        return routes.isEmpty() ? null : routes.get(0);
    }

    private Map<String, float[]> currentPositions() {
        Map<String, float[]> map = new HashMap<>();
        for (int i = 0; i < riders.size() && i < dispX.length; i++) {
            map.put(riders.get(i).label, new float[]{dispX[i], dispY[i]});
        }
        return map;
    }

    private void applyTargets(Map<String, float[]> previous) {
        int n = riders.size();
        dispX = new float[n];
        dispY = new float[n];
        fromX = new float[n];
        fromY = new float[n];
        toX = new float[n];
        toY = new float[n];
        boolean animate = Motion.enabled();
        for (int i = 0; i < n; i++) {
            Rider r = riders.get(i);
            float[] p = animate ? previous.get(r.label) : null;
            fromX[i] = p != null ? p[0] : r.x;
            fromY[i] = p != null ? p[1] : r.y;
            toX[i] = r.x;
            toY[i] = r.y;
            dispX[i] = fromX[i];
            dispY[i] = fromY[i];
        }
        if (moveAnim != null) moveAnim.cancel();
        if (animate && n > 0) {
            moveAnim = ValueAnimator.ofFloat(0f, 1f);
            moveAnim.setDuration(MOVE_MS);
            moveAnim.setInterpolator(new LinearInterpolator());   // continu : le pas suivant arrive juste apres
            moveAnim.addUpdateListener(a -> {
                float t = (float) a.getAnimatedValue();
                for (int i = 0; i < dispX.length; i++) {
                    dispX[i] = fromX[i] + (toX[i] - fromX[i]) * t;
                    dispY[i] = fromY[i] + (toY[i] - fromY[i]) * t;
                }
                invalidate();
            });
            moveAnim.start();
        } else {
            for (int i = 0; i < n; i++) {
                dispX[i] = toX[i];
                dispY[i] = toY[i];
            }
        }
        updatePulse();
        invalidate();
    }

    private void startReveal() {
        if (revealAnim != null) revealAnim.cancel();
        if (!Motion.enabled()) {
            reveal = 1f;
            return;
        }
        reveal = 0f;
        revealAnim = ValueAnimator.ofFloat(0f, 1f);
        revealAnim.setDuration(900);
        revealAnim.setInterpolator(new DecelerateInterpolator(1.4f));
        revealAnim.addUpdateListener(a -> {
            reveal = (float) a.getAnimatedValue();
            invalidate();
        });
        revealAnim.start();
    }

    /** L'anneau pulsant n'existe que s'il y a un point "Moi" a l'ecran. */
    private void updatePulse() {
        boolean hasSelf = false;
        for (Rider r : riders) hasSelf |= r.self;
        if (hasSelf && Motion.enabled() && isAttachedToWindow()) {
            if (pulseAnim == null) {
                pulseAnim = ValueAnimator.ofFloat(0f, 1f);
                pulseAnim.setDuration(1800);
                pulseAnim.setRepeatCount(ValueAnimator.INFINITE);
                pulseAnim.setInterpolator(new LinearInterpolator());
                pulseAnim.addUpdateListener(a -> {
                    pulse = (float) a.getAnimatedValue();
                    invalidate();
                });
                pulseAnim.start();
            }
        } else if (pulseAnim != null) {
            pulseAnim.cancel();
            pulseAnim = null;
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        updatePulse();
    }

    @Override
    protected void onDetachedFromWindow() {
        if (pulseAnim != null) {
            pulseAnim.cancel();
            pulseAnim = null;
        }
        if (moveAnim != null) moveAnim.cancel();
        if (revealAnim != null) revealAnim.cancel();
        super.onDetachedFromWindow();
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

    // ------------------------------------------------------------------ dessin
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

        // Routes : les alternatives en gris (elles apparaissent en fondu), la principale en #963849 (elle se trace).
        for (Route r : routes) if (!r.primary) drawRoute(canvas, r, w, h);
        for (Route r : routes) if (r.primary) drawRoute(canvas, r, w, h);

        if (pinX >= 0f) {
            float px = pinX * w;
            float py = pinY * h;
            canvas.drawCircle(px, py, 10f * density, pinPaint);
            canvas.drawCircle(px, py, 4f * density, bgPaint);
        }

        // Motards : d'abord les autres, puis l'utilisateur au-dessus.
        for (int i = 0; i < riders.size() && i < dispX.length; i++) if (!riders.get(i).self) drawRider(canvas, i, w, h);
        for (int i = 0; i < riders.size() && i < dispX.length; i++) if (riders.get(i).self) drawRider(canvas, i, w, h);

        // Etiquettes en dernier (au-dessus de tous les points) : l utilisateur d abord, les autres evitent les etiquettes deja posees.
        placedLabels.clear();
        for (int i = 0; i < riders.size() && i < dispX.length; i++) if (riders.get(i).self) drawLabel(canvas, i, w, h);
        for (int i = 0; i < riders.size() && i < dispX.length; i++) if (!riders.get(i).self) drawLabel(canvas, i, w, h);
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
        if (r.primary && reveal < 1f) {
            PathMeasure measure = new PathMeasure(path, false);
            segment.reset();
            measure.getSegment(0f, measure.getLength() * reveal, segment, true);
            canvas.drawPath(segment, routePaint);
        } else {
            if (!r.primary) routePaint.setAlpha((int) (255 * reveal));
            canvas.drawPath(path, routePaint);
        }
    }

    private void drawRider(Canvas canvas, int i, float w, float h) {
        Rider r = riders.get(i);
        float edge = 16f * density;   // un point ne sort jamais de la carte (Depart et Arrivee etaient rognes)
        float cx = Math.max(edge, Math.min(w - edge, dispX[i] * w));
        float cy = Math.max(edge, Math.min(h - edge, dispY[i] * h));
        if (r.self) {
            // Anneau qui s'elargit et s'efface, puis point blanc entoure d'un anneau bordeaux.
            if (pulseAnim != null) {
                pulsePaint.setAlpha((int) (140 * (1f - pulse)));
                canvas.drawCircle(cx, cy, (13f + 16f * pulse) * density, pulsePaint);
            }
            canvas.drawCircle(cx, cy, 8f * density, selfFill);
            canvas.drawCircle(cx, cy, 11f * density, selfRing);
        } else {
            canvas.drawCircle(cx, cy, 13f * density, dotFill);
            canvas.drawCircle(cx, cy, 13f * density, dotStroke);
        }
    }

    /** Etiquette d un motard : posee a droite du point (a gauche pres du bord), sur une pastille sombre, et remontee tant qu elle toucherait une etiquette deja posee. */
    private void drawLabel(Canvas canvas, int i, float w, float h) {
        Rider r = riders.get(i);
        float edge = 16f * density;
        float cx = Math.max(edge, Math.min(w - edge, dispX[i] * w));
        float cy = Math.max(edge, Math.min(h - edge, dispY[i] * h));
        float textWidth = textPaint.measureText(r.label);
        boolean flip = cx + 18f * density + textWidth > w - 8f * density;
        float tx = flip ? cx - 18f * density - textWidth : cx + 18f * density;
        float ty = Math.min(h - 8f * density, cy + 5f * density);
        float pad = 6f * density;
        float step = 20f * density;
        labelChip.set(tx - pad, ty - 14f * density, tx + textWidth + pad, ty + 5f * density);
        boolean moved = true;
        for (int guard = 0; moved && guard < 8; guard++) {
            moved = false;
            for (android.graphics.RectF other : placedLabels) {
                if (android.graphics.RectF.intersects(labelChip, other)) {
                    labelChip.offset(0f, -step);
                    ty -= step;
                    moved = true;
                    break;
                }
            }
        }
        placedLabels.add(new android.graphics.RectF(labelChip));
        canvas.drawRoundRect(labelChip, 10f * density, 10f * density, labelChipPaint);
        canvas.drawText(r.label, tx, ty, textPaint);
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
