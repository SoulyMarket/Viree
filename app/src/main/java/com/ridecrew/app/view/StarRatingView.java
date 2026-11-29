/*
 * Projet       : Viree
 * Fichier      : StarRatingView.java
 * Description  : Note de 1 a 5 etoiles dessinee par l'application (pas de RatingBar systeme) : toucher une etoile pour noter.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.ridecrew.app.R;

/**
 * Cinq etoiles de 36dp espacees de 8dp. Les etoiles jusqu'a la note sont pleines (rose), les autres vides (verre).
 * Remplace le RatingBar du systeme, dont le rendu des etoiles etait rogne. Accessible : la description annonce la note.
 */
public class StarRatingView extends View {
    private static final int STARS = 5;

    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint empty = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint outline = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path star = new Path();
    private final float size;
    private final float gap;
    private float rating;

    public StarRatingView(Context context) {
        this(context, null);
    }

    public StarRatingView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        float density = getResources().getDisplayMetrics().density;
        size = 36f * density;
        gap = 8f * density;
        fill.setColor(ContextCompat.getColor(context, R.color.accent));
        fill.setStyle(Paint.Style.FILL);
        empty.setColor(ContextCompat.getColor(context, R.color.glass_fill));
        empty.setStyle(Paint.Style.FILL);
        outline.setColor(ContextCompat.getColor(context, R.color.selected_border));
        outline.setStyle(Paint.Style.STROKE);
        outline.setStrokeWidth(1.5f * density);
        outline.setStrokeJoin(Paint.Join.ROUND);
        fill.setStrokeJoin(Paint.Join.ROUND);
        setClickable(true);
        setFocusable(true);
        describe();
    }

    public float getRating() {
        return rating;
    }

    public void setRating(float value) {
        rating = Math.max(0f, Math.min(STARS, Math.round(value)));
        describe();
        invalidate();
    }

    private void describe() {
        setContentDescription(getContext().getString(R.string.history_stars_description, (int) rating));
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int w = (int) Math.ceil(STARS * size + (STARS - 1) * gap) + getPaddingLeft() + getPaddingRight();
        int h = (int) Math.ceil(size) + getPaddingTop() + getPaddingBottom();
        setMeasuredDimension(resolveSize(w, widthMeasureSpec), resolveSize(h, heightMeasureSpec));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float cy = getPaddingTop() + size / 2f;
        for (int i = 0; i < STARS; i++) {
            float cx = getPaddingLeft() + i * (size + gap) + size / 2f;
            buildStar(cx, cy, size / 2f - outline.getStrokeWidth());
            if (i < rating) {
                canvas.drawPath(star, fill);
            } else {
                canvas.drawPath(star, empty);
                canvas.drawPath(star, outline);
            }
        }
    }

    /** Etoile a cinq branches : dix points alternes sur deux cercles (pointes et creux). */
    private void buildStar(float cx, float cy, float outer) {
        float inner = outer * 0.45f;
        star.reset();
        for (int k = 0; k < STARS * 2; k++) {
            double angle = -Math.PI / 2 + k * Math.PI / STARS;
            float r = k % 2 == 0 ? outer : inner;
            float x = cx + (float) Math.cos(angle) * r;
            float y = cy + (float) Math.sin(angle) * r;
            if (k == 0) star.moveTo(x, y);
            else star.lineTo(x, y);
        }
        star.close();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_MOVE:
            case MotionEvent.ACTION_UP:
                int index = (int) ((event.getX() - getPaddingLeft()) / (size + gap));
                setRating(Math.max(0, Math.min(STARS - 1, index)) + 1);
                if (event.getActionMasked() == MotionEvent.ACTION_UP) performClick();
                return true;
            default:
                return super.onTouchEvent(event);
        }
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }
}
