package io.github.fishing_away.fish;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Pool;

public class Fish implements Pool.Poolable {
    public Rectangle bounds = new Rectangle();
    public float vx;
    public boolean fromLeft;
    public Texture tex;
    public boolean attached = false;
    public Vector2 pos = new Vector2();
    public Vector2 vel = new Vector2();
    public float angle = 0f;
    public float angVel = 0f;
    public float bobPhaseDeg = 0f;
    public float bobAmp = 0f;
    public float bobFreqHz = 0f;
    public boolean isTrash = false;
    public float headLocalX;
    public float headLocalY;
    public int typeIndex = -1;
    public int price = 0;
    private float attachTimer = 0f;
    private float attachDuration = 1f;
    private float attachStartAngle = 0f;
    private float attachTargetBaseAngle = 90f;
    private boolean attachTargetSet = false;
    private float swingPhaseDeg = 0f;
    private float swingAmpDeg = 0f;
    private float swingFreqHz = 0.6f;

    public void init(Texture tex, float x, float y, float w, float h, float vx, boolean fromLeft, boolean isTrash, int typeIndex, int price) {
        this.tex = tex;
        this.bounds.set(x, y, w, h);
        this.vx = vx;
        this.fromLeft = fromLeft;
        this.isTrash = isTrash;
        this.typeIndex = typeIndex;
        this.price = price;

        this.attached = false;
        this.pos.set(x, y);
        this.vel.set(vx, 0f);
        this.angle = 0f;

        float headW = w * 0.35f;
        this.headLocalX = w - headW * 0.5f;
        this.headLocalY = h * 0.5f;

        if (isTrash) {
            this.angVel = MathUtils.random(-140f, 140f);
            this.bobPhaseDeg = MathUtils.random(0f, 360f);
            this.bobAmp = MathUtils.random(4f, 18f);
            this.bobFreqHz = MathUtils.random(0.8f, 1.8f);
        } else {
            this.angVel = 0f;
            this.bobAmp = 0f;
            this.bobFreqHz = 0f;
        }

        this.attachTimer = 0f;
        this.attachTargetSet = false;
        this.swingPhaseDeg = 0f;
        this.swingAmpDeg = 0f;
    }

    public void update(float dt) {
        bounds.x += vx * dt;

        if (isTrash && !attached) {
            angle += angVel * dt;
            bobPhaseDeg += bobFreqHz * 360f * dt;
            float bob = MathUtils.sinDeg(bobPhaseDeg) * bobAmp;
            bounds.y += bob * dt * 0.5f;
        }

        if (!attached) {
            pos.x = bounds.x;
            pos.y = bounds.y;
        }

        if (!Float.isFinite(pos.x)) pos.x = 0f;
        if (!Float.isFinite(pos.y)) pos.y = 0f;
        if (!Float.isFinite(angle)) angle = 0f;
    }

    public void onAttach() {
        attached = true;
        pos.set(bounds.x, bounds.y);
        vel.set(0f, 0f);

        angVel = 0f;
        attachStartAngle = this.angle;
        attachTimer = 0f;
        attachTargetSet = false;

        swingPhaseDeg = 0f;
        swingAmpDeg = 0f;
        bobPhaseDeg = MathUtils.random(0f, 360f);

        attachDuration = isTrash ? 0.36f : 1f;
    }

    public void updateAttached(float dt, float anchorX, float anchorY) {
        if (!attached) return;

        bobPhaseDeg += 0.8f * 360f * dt;

        boolean flipX = !this.fromLeft;

        if (!attachTargetSet) {
            float baseHang = flipX ? -90f : 90f;

            if (isTrash) {
                attachTargetBaseAngle = 90f;
                swingAmpDeg = 0f;
            } else {
                float centerX = bounds.x + bounds.width * 0.5f;
                float diff = anchorX - centerX;
                float sign = diff >= 0f ? 1f : -1f;

                float tilt = 9f + MathUtils.random(-2f, 2f);
                attachTargetBaseAngle = baseHang + sign * tilt + MathUtils.random(-3f, 3f);
                swingFreqHz = 0.6f;
                swingPhaseDeg = 0f;
            }

            attachTargetSet = true;
        }

        float baseAngleDeg;
        if (isTrash) {
            baseAngleDeg = attachStartAngle;
            attachTimer = attachDuration;
        } else {
            if (attachTimer < attachDuration) {
                attachTimer += dt;
                float t = attachTimer / attachDuration;
                if (t > 1f) t = 1f;
                float easeT = 1f - (1f - t) * (1f - t);
                baseAngleDeg = attachStartAngle + (attachTargetBaseAngle - attachStartAngle) * easeT;
            } else {
                baseAngleDeg = attachTargetBaseAngle;
            }
        }

        float swingDeg = 0f;
        if (!isTrash) {
            swingDeg = MathUtils.sinDeg(swingPhaseDeg) * swingAmpDeg;
            swingPhaseDeg += swingFreqHz * 360f * dt;
        }

        float desiredAngle = baseAngleDeg + swingDeg;
        this.angle = Float.isFinite(desiredAngle) ? desiredAngle : baseAngleDeg;

        if (bounds.width == 0f || bounds.height == 0f || Float.isNaN(headLocalY) || Float.isNaN(headLocalX)) {
            bounds.x = pos.x;
            bounds.y = pos.y;
            return;
        }

        float cx = bounds.width * 0.5f;
        float cy = bounds.height * 0.5f;
        float effectiveHeadLocalX = flipX ? (bounds.width - headLocalX) : headLocalX;

        float localHX = effectiveHeadLocalX - cx;
        float localHY = headLocalY - cy;

        float cos = MathUtils.cosDeg(this.angle);
        float sin = MathUtils.sinDeg(this.angle);

        float rotatedHX = localHX * cos - localHY * sin;
        float rotatedHY = localHX * sin + localHY * cos;

        pos.x = anchorX - (cx + rotatedHX);
        pos.y = anchorY - (cy + rotatedHY);

        pos.y += MathUtils.sinDeg(bobPhaseDeg) * 4f;

        bounds.x = pos.x;
        bounds.y = pos.y;

        if (!Float.isFinite(bounds.x)) bounds.x = 0f;
        if (!Float.isFinite(bounds.y)) bounds.y = 0f;
    }

    public void drawAttached(SpriteBatch batch) {
        if (tex == null) return;

        float ox = this.bounds.width * 0.5f;
        float oy = this.bounds.height * 0.5f;
        boolean flipX = !this.fromLeft;

        batch.draw(this.tex,
                this.pos.x, this.pos.y,
                ox, oy,
                this.bounds.width, this.bounds.height,
                1f, 1f,
                this.angle,
                0, 0,
                this.tex.getWidth(), this.tex.getHeight(),
                flipX, false);
    }

    @Override
    public void reset() {
        tex = null;
        vx = 0f;
        fromLeft = true;
        bounds.set(0f, 0f, 0f, 0f);
        attached = false;
        pos.set(0f, 0f);
        vel.set(0f, 0f);
        angle = 0f;
        angVel = 0f;
        headLocalX = headLocalY = 0f;
        isTrash = false;
        bobPhaseDeg = bobAmp = bobFreqHz = 0f;
        typeIndex = -1;
        price = 0;
        attachTimer = 0f;
        attachDuration = 1f;
        attachStartAngle = 0f;
        attachTargetBaseAngle = 90f;
        attachTargetSet = false;
        swingPhaseDeg = 0f;
        swingAmpDeg = 0f;
        swingFreqHz = 0.6f;
    }
}
