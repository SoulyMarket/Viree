/*
 * Projet       : Viree
 * Fichier      : SlideToConfirmView.java
 * Description  : Composant reutilisable "glisser pour confirmer" : piste bordeaux, pouce blanc de 56dp avec anneau de 6dp.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.view;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.AttributeSet;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.animation.DecelerateInterpolator;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.ridecrew.app.R;

/**
 * Piste pleine largeur arrondie (couleur primaire) avec un pouce blanc de 56dp entoure d'un anneau de 6dp
 * (#521019). Glisser le pouce au-dela de 90 % valide ; relacher avant le ramene au debut. Un retour haptique
 * accompagne la validation. Pour TalkBack, une action d'accessibilite "valider" remplace le glissement.
 */
public class SlideToConfirmView extends View {

    /** Ecouteur appele quand le geste est valide. */
    public interface OnConfirmedListener {
        void onConfirmed();
    }

    private static final float CONFIRM_THRESHOLD = 0.9f;

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint chevronPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    private final float thumbRadius;
    private final float ring;
    private final float trackHeight;

    private String text = "";
    private float offset;          // deplacement du pouce en pixels, de 0 a maxTravel()
    private boolean dragging;
    private float downX;
    private float downOffset;
    private float borderWidth;
    private boolean enabledSlide = true;
    private ValueAnimator backAnimator;
    private float thumbScale = 1f;
    private ValueAnimator scaleAnimator;
    private OnConfirmedListener listener;

    public SlideToConfirmView(Context context) {
        this(context, null);
    }

    public SlideToConfirmView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        float density = getResources().getDisplayMetrics().density;
        thumbRadius = getResources().getDimension(R.dimen.slide_thumb) / 2f;
        ring = getResources().getDimension(R.dimen.slide_ring);
        trackHeight = (thumbRadius + ring) * 2f;

        trackPaint.setColor(ContextCompat.getColor(context, R.color.primary));
        borderPaint.setStyle(Paint.Style.STROKE);
        ringPaint.setColor(ContextCompat.getColor(context, R.color.primary_pressed));
        thumbPaint.setColor(ContextCompat.getColor(context, R.color.on_primary));
        textPaint.setColor(ContextCompat.getColor(context, R.color.on_primary));
        textPaint.setTextSize(15f * getResources().getDisplayMetrics().scaledDensity);
        textPaint.setTextAlign(Paint.Align.CENTER);
        Typeface inter = ResourcesCompat.getFont(context, R.font.arimo_bold);
        if (inter != null) textPaint.setTypeface(inter);
        chevronPaint.setColor(ContextCompat.getColor(context, R.color.primary_pressed));
        chevronPaint.setStyle(Paint.Style.STROKE);
        chevronPaint.setStrokeWidth(3f * density);
        chevronPaint.setStrokeCap(Paint.Cap.ROUND);
        chevronPaint.setStrokeJoin(Paint.Join.ROUND);

        if (attrs != null) {
            TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.SlideToConfirmView);
            String t = a.getString(R.styleable.SlideToConfirmView_slideText);
            if (t != null) text = t;
            a.recycle();
        }
        setClickable(true);
        setFocusable(true);
        setContentDescription(text);
    }

    public void setOnConfirmedListener(OnConfirmedListener l) {
        this.listener = l;
    }

    public void setText(CharSequence value) {
        text = value == null ? "" : value.toString();
        setContentDescription(text);
        reset();
    }

    /** Couleur de la piste (par defaut bordeaux primaire). */
    public void setTrackColor(int color) {
        trackPaint.setShader(null);
        trackPaint.setColor(color);
        invalidate();
    }

    /** Bordure optionnelle de la piste (utilisee sur l'ecran de crash). */
    public void setTrackBorder(int color, float widthPx) {
        borderPaint.setColor(color);
        borderWidth = widthPx;
        borderPaint.setStrokeWidth(widthPx);
        invalidate();
    }

    public void setSlideEnabled(boolean value) {
        enabledSlide = value;
        setAlpha(value ? 1f : 0.45f);
    }

    /** Remet le pouce au debut sans validation. */
    public void reset() {
        if (backAnimator != null) backAnimator.cancel();
        offset = 0f;
        invalidate();
    }

    private float maxTravel() {
        return Math.max(1f, getWidth() - trackHeight);
    }

    private float progress() {
        return Math.min(1f, Math.max(0f, offset / maxTravel()));
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        // La piste est un bouton : elle reprend le degrade vertical des boutons principaux.
        trackPaint.setShader(new LinearGradient(0, 0, 0, trackHeight,
                ContextCompat.getColor(getContext(), R.color.btn_top), ContextCompat.getColor(getContext(), R.color.btn_bottom),
                Shader.TileMode.CLAMP));
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int w = MeasureSpec.getSize(widthMeasureSpec);
        setMeasuredDimension(w, (int) Math.ceil(trackHeight));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth();
        float h = trackHeight;
        float r = h / 2f;

        rect.set(0, 0, w, h);
        canvas.drawRoundRect(rect, r, r, trackPaint);
        if (borderWidth > 0f) {
            float inset = borderWidth / 2f;
            rect.set(inset, inset, w - inset, h - inset);
            canvas.drawRoundRect(rect, r - inset, r - inset, borderPaint);
        }

        // Libelle centre dans la place restante, qui s'efface pendant le glissement.
        textPaint.setAlpha((int) (255 * (1f - progress())));
        float textCenter = trackHeight + (w - trackHeight - 20f * getResources().getDisplayMetrics().density) / 2f;
        float baseline = h / 2f - (textPaint.descent() + textPaint.ascent()) / 2f;
        canvas.drawText(text, textCenter, baseline, textPaint);

        // Pouce : anneau de 6dp (#521019) puis disque blanc de 56dp.
        float cx = r + offset;
        float cy = h / 2f;
        canvas.drawCircle(cx, cy, (thumbRadius + ring) * thumbScale, ringPaint);
        canvas.drawCircle(cx, cy, thumbRadius * thumbScale, thumbPaint);

        // Chevron >
        float s = thumbRadius * 0.28f;
        canvas.drawLine(cx - s * 0.5f, cy - s, cx + s * 0.6f, cy, chevronPaint);
        canvas.drawLine(cx + s * 0.6f, cy, cx - s * 0.5f, cy + s, chevronPaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!enabledSlide) return false;
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                float thumbCx = trackHeight / 2f + offset;
                if (Math.abs(event.getX() - thumbCx) <= thumbRadius + ring + 8f * getResources().getDisplayMetrics().density) {
                    dragging = true;
                    animateThumb(1.1f);
                    downX = event.getX();
                    downOffset = offset;
                    if (backAnimator != null) backAnimator.cancel();
                    getParent().requestDisallowInterceptTouchEvent(true);
                    return true;
                }
                return false;
            case MotionEvent.ACTION_MOVE:
                if (dragging) {
                    offset = Math.min(maxTravel(), Math.max(0f, downOffset + event.getX() - downX));
                    invalidate();
                    return true;
                }
                return false;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                if (dragging) {
                    dragging = false;
                    animateThumb(1f);
                    getParent().requestDisallowInterceptTouchEvent(false);
                    if (event.getActionMasked() == MotionEvent.ACTION_UP && progress() >= CONFIRM_THRESHOLD) {
                        confirm();
                    } else {
                        springBack();
                    }
                    return true;
                }
                return false;
            default:
                return super.onTouchEvent(event);
        }
    }

    /** Le pouce grossit un peu quand on l'attrape et se rassoit quand on le relache. */
    private void animateThumb(float target) {
        if (scaleAnimator != null) scaleAnimator.cancel();
        scaleAnimator = ValueAnimator.ofFloat(thumbScale, target);
        scaleAnimator.setDuration(160);
        scaleAnimator.setInterpolator(new DecelerateInterpolator());
        scaleAnimator.addUpdateListener(a -> {
            thumbScale = (float) a.getAnimatedValue();
            invalidate();
        });
        scaleAnimator.start();
    }

    private void confirm() {
        performHapticFeedback(android.os.Build.VERSION.SDK_INT >= 30
                ? HapticFeedbackConstants.CONFIRM : HapticFeedbackConstants.LONG_PRESS);
        offset = maxTravel();
        invalidate();
        if (listener != null) listener.onConfirmed();
        springBack();
    }

    private void springBack() {
        if (backAnimator != null) backAnimator.cancel();
        backAnimator = ValueAnimator.ofFloat(offset, 0f);
        backAnimator.setDuration(260);
        backAnimator.setInterpolator(new DecelerateInterpolator());
        backAnimator.addUpdateListener(a -> {
            offset = (float) a.getAnimatedValue();
            invalidate();
        });
        backAnimator.start();
    }

    // ---- Accessibilite : action "valider" a la place du glissement ----
    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        if (enabledSlide) {
            info.addAction(new AccessibilityNodeInfo.AccessibilityAction(R.id.slide_confirm_action, text));
        }
    }

    @Override
    public boolean performAccessibilityAction(int action, Bundle arguments) {
        if (action == R.id.slide_confirm_action && enabledSlide) {
            confirm();
            return true;
        }
        return super.performAccessibilityAction(action, arguments);
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }
}
