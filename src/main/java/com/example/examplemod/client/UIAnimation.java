package com.example.examplemod.client;

/**
 * Lightweight interpolation and easing utilities for UI animations.
 * Uses tick-based time (client ticks) for frame-independent animations.
 */
public final class UIAnimation {
    private UIAnimation() {}

    /**
     * Linear interpolation between two values.
     */
    public static float lerp(float start, float end, float t) {
        return start + (end - start) * clamp(t);
    }

    /**
     * Linear interpolation between two int values.
     */
    public static int lerpInt(int start, int end, float t) {
        return (int) Math.round(start + (end - start) * clamp(t));
    }

    /**
     * Linear interpolation between two colors (ARGB).
     */
    public static int lerpColor(int start, int end, float t) {
        t = clamp(t);
        int a = lerpInt((start >> 24) & 0xFF, (end >> 24) & 0xFF, t);
        int r = lerpInt((start >> 16) & 0xFF, (end >> 16) & 0xFF, t);
        int g = lerpInt((start >> 8) & 0xFF, (end >> 8) & 0xFF, t);
        int b = lerpInt(start & 0xFF, end & 0xFF, t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    /**
     * Clamp value to [0, 1].
     */
    public static float clamp(float v) {
        return v < 0 ? 0 : (v > 1 ? 1 : v);
    }

    // ===== EASING FUNCTIONS =====

    /** Ease out cubic: t^3 -> 1 - (1-t)^3 */
    public static float easeOutCubic(float t) {
        t = clamp(t);
        float f = 1 - t;
        return 1 - f * f * f;
    }

    /** Ease in cubic: t^3 */
    public static float easeInCubic(float t) {
        t = clamp(t);
        return t * t * t;
    }

    /** Ease in-out cubic */
    public static float easeInOutCubic(float t) {
        t = clamp(t);
        return t < 0.5f ? 4 * t * t * t : 1 - (float) Math.pow(-2 * t + 2, 3) / 2;
    }

    /** Ease out quad */
    public static float easeOutQuad(float t) {
        t = clamp(t);
        return 1 - (1 - t) * (1 - t);
    }

    /** Ease in quad */
    public static float easeInQuad(float t) {
        t = clamp(t);
        return t * t;
    }

    /** Ease out quart */
    public static float easeOutQuart(float t) {
        t = clamp(t);
        float f = 1 - t;
        return 1 - f * f * f * f;
    }

    /** Ease in quart */
    public static float easeInQuart(float t) {
        t = clamp(t);
        return t * t * t * t;
    }

    /** Ease out bounce (for playful effects) */
    public static float easeOutBounce(float t) {
        t = clamp(t);
        final float n1 = 7.5625f;
        final float d1 = 2.75f;
        if (t < 1f / d1) {
            return n1 * t * t;
        } else if (t < 2f / d1) {
            return n1 * (t -= 1.5f / d1) * t + 0.75f;
        } else if (t < 2.5f / d1) {
            return n1 * (t -= 2.25f / d1) * t + 0.9375f;
        } else {
            return n1 * (t -= 2.625f / d1) * t + 0.984375f;
        }
    }

    /** Ease out elastic (for springy effects) */
    public static float easeOutElastic(float t) {
        t = clamp(t);
        if (t == 0) return 0;
        if (t == 1) return 1;
        float p = 0.3f;
        return (float) (Math.pow(2, -10 * t) * Math.sin((t - p / 4) * (2 * Math.PI) / p) + 1);
    }

    /** Smoothstep (cubic hermite) */
    public static float smoothstep(float t) {
        t = clamp(t);
        return t * t * (3 - 2 * t);
    }

    /** Smootherstep (quintic hermite) */
    public static float smootherstep(float t) {
        t = clamp(t);
        return t * t * t * (t * (t * 6 - 15) + 10);
    }

    // ===== ANIMATION HELPERS =====

    /**
     * Simple animation state tracker for tick-based animations.
     * Usage: call update() each tick, then use getProgress() for 0-1 progress.
     */
    public static class Animation {
        private final int durationTicks;
        private int currentTick = 0;
        private boolean running = false;
        private boolean reversed = false;

        public Animation(int durationTicks) {
            this.durationTicks = Math.max(1, durationTicks);
        }

        public void start() {
            this.running = true;
            this.currentTick = 0;
            this.reversed = false;
        }

        public void startReversed() {
            this.running = true;
            this.currentTick = durationTicks;
            this.reversed = true;
        }

        public void stop() {
            this.running = false;
        }

        public void reset() {
            this.running = false;
            this.currentTick = 0;
            this.reversed = false;
        }

        /**
         * Call once per client tick.
         * @return true if animation is still running
         */
        public boolean update() {
            if (!running) return false;
            if (reversed) {
                currentTick--;
                if (currentTick <= 0) {
                    currentTick = 0;
                    running = false;
                }
            } else {
                currentTick++;
                if (currentTick >= durationTicks) {
                    currentTick = durationTicks;
                    running = false;
                }
            }
            return running;
        }

        /** Get progress as 0-1 float. */
        public float getProgress() {
            return (float) currentTick / durationTicks;
        }

        /** Get progress with easing applied. */
        public float getProgressEased() {
            return easeOutCubic(getProgress());
        }

        /** Get progress with ease-in-out cubic. */
        public float getProgressSmooth() {
            return easeInOutCubic(getProgress());
        }

        public boolean isRunning() { return running; }
        public boolean isReversed() { return reversed; }
        public int getCurrentTick() { return currentTick; }
        public int getDurationTicks() { return durationTicks; }
    }

    /**
     * Looping animation (ping-pong or repeat).
     */
    public static class LoopAnimation {
        private final int durationTicks;
        private int currentTick = 0;
        private boolean running = false;
        private boolean forward = true;

        public LoopAnimation(int durationTicks) {
            this.durationTicks = Math.max(1, durationTicks);
        }

        public void start() {
            this.running = true;
            this.currentTick = 0;
            this.forward = true;
        }

        public void stop() {
            this.running = false;
        }

        public boolean update() {
            if (!running) return false;
            if (forward) {
                currentTick++;
                if (currentTick >= durationTicks) {
                    currentTick = durationTicks;
                    forward = false;
                }
            } else {
                currentTick--;
                if (currentTick <= 0) {
                    currentTick = 0;
                    forward = true;
                }
            }
            return true; // always running
        }

        public float getProgress() {
            return (float) currentTick / durationTicks;
        }

        public float getProgressEased() {
            return easeInOutCubic(getProgress());
        }

        public boolean isForward() { return forward; }
    }

    /**
     * Pulse animation (0->1->0 loop) for glowing effects.
     */
    public static class PulseAnimation extends LoopAnimation {
        public PulseAnimation(int durationTicks) {
            super(durationTicks);
        }

        /** Get pulse value (0-1-0) for alpha/scale modulation. */
        public float getPulse() {
            float p = getProgress();
            return isForward() ? p : 1 - p;
        }

        /** Get pulse with easing. */
        public float getPulseEased() {
            float p = getPulse();
            return easeInOutCubic(p);
        }
    }
}