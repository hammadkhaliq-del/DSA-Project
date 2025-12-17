package com.dsa.visualizer.visual;

import java.util.LinkedList;
import java.util. Queue;
import java.util. function.Consumer;

/**
 * Animation engine for managing timed animations
 * Ported from C++ AnimationEngine class
 */
public class AnimationEngine {

    /**
     * Represents a single animation step
     */
    public static class AnimationStep {
        private Runnable action;
        private float duration; // in seconds

        public AnimationStep(Runnable action, float duration) {
            this.action = action;
            this.duration = duration;
        }

        public Runnable getAction() {
            return action;
        }

        public float getDuration() {
            return duration;
        }
    }

    private Queue<AnimationStep> steps;
    private float currentTime;
    private float speed;
    private boolean paused;
    private boolean isPlaying;

    public AnimationEngine() {
        this.steps = new LinkedList<>();
        this.currentTime = 0.0f;
        this.speed = 1.0f;
        this.paused = false;
        this.isPlaying = false;
    }

    /**
     * Add an animation step to the queue
     * @param action The action to execute
     * @param duration Duration in seconds
     */
    public void addStep(Runnable action, float duration) {
        steps.add(new AnimationStep(action, duration));
    }

    /**
     * Add an animation step to the queue
     * @param step The animation step
     */
    public void addStep(AnimationStep step) {
        steps.add(step);
    }

    /**
     * Update animations (call every frame)
     * @param deltaTime Time since last frame in seconds
     */
    public void update(float deltaTime) {
        if (paused || steps.isEmpty()) {
            isPlaying = false;
            return;
        }

        isPlaying = true;
        currentTime += deltaTime * speed;

        AnimationStep currentStep = steps.peek();
        if (currentStep == null) {
            return;
        }

        if (currentTime >= currentStep.getDuration()) {
            // Execute action
            if (currentStep.getAction() != null) {
                currentStep. getAction().run();
            }

            // Move to next step
            steps.poll();
            currentTime = 0.0f;
        }
    }

    /**
     * Check if animations are running
     * @return true if animating
     */
    public boolean isAnimating() {
        return ! steps.isEmpty() || isPlaying;
    }

    /**
     * Clear all pending animations
     */
    public void clear() {
        steps.clear();
        currentTime = 0.0f;
        isPlaying = false;
    }

    /**
     * Set animation speed multiplier
     * @param speed Speed multiplier (1.0 = normal)
     */
    public void setSpeed(float speed) {
        this.speed = Math.max(0.1f, speed);
    }

    /**
     * Get current animation speed
     * @return Current speed multiplier
     */
    public float getSpeed() {
        return speed;
    }

    /**
     * Pause animations
     */
    public void pause() {
        paused = true;
    }

    /**
     * Resume animations
     */
    public void resume() {
        paused = false;
    }

    /**
     * Check if paused
     * @return true if paused
     */
    public boolean isPaused() {
        return paused;
    }

    /**
     * Skip current animation step
     */
    public void skip() {
        if (!steps.isEmpty()) {
            AnimationStep currentStep = steps.poll();
            if (currentStep != null && currentStep.getAction() != null) {
                currentStep.getAction().run();
            }
            currentTime = 0.0f;
        }
    }

    /**
     * Skip all animations
     */
    public void skipAll() {
        while (!steps.isEmpty()) {
            AnimationStep step = steps.poll();
            if (step != null && step.getAction() != null) {
                step.getAction().run();
            }
        }
        currentTime = 0.0f;
        isPlaying = false;
    }

    /**
     * Get number of pending animation steps
     * @return Number of steps in queue
     */
    public int getStepCount() {
        return steps.size();
    }
}

/**
 * Utility class for linear interpolation
 */
class Lerp {

    /**
     * Linear interpolation between two values
     * @param start Starting value
     * @param end Ending value
     * @param t Interpolation factor (0.0 to 1.0)
     * @return Interpolated value
     */
    public static float linear(float start, float end, float t) {
        t = Math.max(0.0f, Math. min(1.0f, t));
        return start + (end - start) * t;
    }

    /**
     * Ease-in-out interpolation
     * @param start Starting value
     * @param end Ending value
     * @param t Interpolation factor (0.0 to 1.0)
     * @return Interpolated value
     */
    public static float easeInOut(float start, float end, float t) {
        t = Math.max(0.0f, Math. min(1.0f, t));
        float t2 = t < 0.5f ? 2.0f * t * t :
                1.0f - (float)Math.pow(-2.0f * t + 2.0f, 2.0f) / 2.0f;
        return start + (end - start) * t2;
    }

    /**
     * Ease-in interpolation (slow start)
     * @param start Starting value
     * @param end Ending value
     * @param t Interpolation factor (0.0 to 1.0)
     * @return Interpolated value
     */
    public static float easeIn(float start, float end, float t) {
        t = Math.max(0.0f, Math.min(1.0f, t));
        return start + (end - start) * t * t;
    }

    /**
     * Ease-out interpolation (slow end)
     * @param start Starting value
     * @param end Ending value
     * @param t Interpolation factor (0.0 to 1.0)
     * @return Interpolated value
     */
    public static float easeOut(float start, float end, float t) {
        t = Math.max(0.0f, Math.min(1.0f, t));
        return start + (end - start) * (1.0f - (1.0f - t) * (1.0f - t));
    }

    /**
     * Linear interpolation for integers
     * @param start Starting value
     * @param end Ending value
     * @param t Interpolation factor (0.0 to 1.0)
     * @return Interpolated integer value
     */
    public static int linearInt(int start, int end, float t) {
        return (int) linear(start, end, t);
    }

    /**
     * Linear interpolation for Point (x, y coordinates)
     * @param startX Starting X
     * @param startY Starting Y
     * @param endX Ending X
     * @param endY Ending Y
     * @param t Interpolation factor
     * @return Array with [x, y]
     */
    public static float[] point(float startX, float startY, float endX, float endY, float t) {
        return new float[] {
                linear(startX, endX, t),
                linear(startY, endY, t)
        };
    }

    /**
     * Linear interpolation for Color (RGB)
     * @param startR Starting red (0-255)
     * @param startG Starting green (0-255)
     * @param startB Starting blue (0-255)
     * @param endR Ending red (0-255)
     * @param endG Ending green (0-255)
     * @param endB Ending blue (0-255)
     * @param t Interpolation factor
     * @return Array with [r, g, b]
     */
    public static int[] color(int startR, int startG, int startB,
                              int endR, int endG, int endB, float t) {
        return new int[] {
                linearInt(startR, endR, t),
                linearInt(startG, endG, t),
                linearInt(startB, endB, t)
        };
    }

    /**
     * Linear interpolation for java.awt.Color
     * @param start Starting color
     * @param end Ending color
     * @param t Interpolation factor
     * @return Interpolated Color
     */
    public static java.awt.Color color(java.awt.Color start, java. awt.Color end, float t) {
        int[] rgb = color(
                start. getRed(), start.getGreen(), start.getBlue(),
                end.getRed(), end.getGreen(), end.getBlue(),
                t
        );
        return new java.awt.Color(rgb[0], rgb[1], rgb[2]);
    }
}

/**
 * Highlight animation for nodes
 */
class HighlightAnimation {
    private java.awt.Color baseColor;
    private java.awt.Color highlightColor;
    private float time;
    private float duration;
    private boolean active;

    public HighlightAnimation(java.awt. Color baseColor, java.awt. Color highlightColor) {
        this.baseColor = baseColor;
        this.highlightColor = highlightColor;
        this.time = 0.0f;
        this.duration = 0.5f;
        this.active = false;
    }

    /**
     * Start the highlight animation
     * @param duration Duration in seconds
     */
    public void start(float duration) {
        this.duration = duration;
        this.time = 0.0f;
        this.active = true;
    }

    /**
     * Update animation
     * @param deltaTime Time since last update
     */
    public void update(float deltaTime) {
        if (!active) return;

        time += deltaTime;
        if (time >= duration) {
            active = false;
            time = 0.0f;
        }
    }

    /**
     * Get current color
     * @return Current interpolated color
     */
    public java.awt.Color getCurrentColor() {
        if (!active) return baseColor;

        float t = time / duration;
        // Pulse effect:  go to highlight then back to base
        if (t < 0.5f) {
            return Lerp.color(baseColor, highlightColor, t * 2.0f);
        } else {
            return Lerp.color(highlightColor, baseColor, (t - 0.5f) * 2.0f);
        }
    }

    /**
     * Check if animation is active
     * @return true if active
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Stop the animation
     */
    public void stop() {
        active = false;
        time = 0.0f;
    }
}

/**
 * Pulsing scale animation
 */
class PulseAnimation {
    private float minScale;
    private float maxScale;
    private float time;
    private boolean active;

    public PulseAnimation(float minScale, float maxScale) {
        this.minScale = minScale;
        this.maxScale = maxScale;
        this.time = 0.0f;
        this.active = false;
    }

    /**
     * Start pulsing
     */
    public void start() {
        active = true;
        time = 0.0f;
    }

    /**
     * Stop pulsing
     */
    public void stop() {
        active = false;
        time = 0.0f;
    }

    /**
     * Update animation
     * @param deltaTime Time since last update
     */
    public void update(float deltaTime) {
        if (!active) return;
        time += deltaTime * 3.0f; // Speed of pulsing
    }

    /**
     * Get current scale
     * @return Current scale value
     */
    public float getCurrentScale() {
        if (!active) return 1.0f;

        // Sinusoidal pulsing
        float t = ((float)Math.sin(time) + 1.0f) / 2.0f;
        return minScale + (maxScale - minScale) * t;
    }

    /**
     * Check if animation is active
     * @return true if active
     */
    public boolean isActive() {
        return active;
    }
}

/**
 * Fade animation for transparency effects
 */
class FadeAnimation {
    private float startAlpha;
    private float endAlpha;
    private float time;
    private float duration;
    private boolean active;

    public FadeAnimation() {
        this.startAlpha = 1.0f;
        this.endAlpha = 0.0f;
        this.time = 0.0f;
        this.duration = 1.0f;
        this.active = false;
    }

    /**
     * Start fade animation
     * @param from Starting alpha (0.0 to 1.0)
     * @param to Ending alpha (0.0 to 1.0)
     * @param duration Duration in seconds
     */
    public void start(float from, float to, float duration) {
        this.startAlpha = from;
        this. endAlpha = to;
        this.duration = duration;
        this.time = 0.0f;
        this.active = true;
    }

    /**
     * Fade in (0.0 to 1.0)
     * @param duration Duration in seconds
     */
    public void fadeIn(float duration) {
        start(0.0f, 1.0f, duration);
    }

    /**
     * Fade out (1.0 to 0.0)
     * @param duration Duration in seconds
     */
    public void fadeOut(float duration) {
        start(1.0f, 0.0f, duration);
    }

    /**
     * Update animation
     * @param deltaTime Time since last update
     */
    public void update(float deltaTime) {
        if (!active) return;

        time += deltaTime;
        if (time >= duration) {
            active = false;
            time = duration;
        }
    }

    /**
     * Get current alpha value
     * @return Current alpha (0.0 to 1.0)
     */
    public float getCurrentAlpha() {
        if (!active) return endAlpha;

        float t = time / duration;
        return Lerp.linear(startAlpha, endAlpha, t);
    }

    /**
     * Get current alpha as integer (0-255)
     * @return Alpha value for AWT Color
     */
    public int getCurrentAlphaInt() {
        return (int)(getCurrentAlpha() * 255);
    }

    /**
     * Check if animation is active
     * @return true if active
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Check if animation is complete
     * @return true if complete
     */
    public boolean isComplete() {
        return !active && time >= duration;
    }
}

/**
 * Movement animation for smooth transitions
 */
class MoveAnimation {
    private float startX, startY;
    private float endX, endY;
    private float currentX, currentY;
    private float time;
    private float duration;
    private boolean active;

    public MoveAnimation() {
        this.time = 0.0f;
        this.duration = 1.0f;
        this.active = false;
    }

    /**
     * Start movement animation
     * @param fromX Starting X
     * @param fromY Starting Y
     * @param toX Ending X
     * @param toY Ending Y
     * @param duration Duration in seconds
     */
    public void start(float fromX, float fromY, float toX, float toY, float duration) {
        this.startX = fromX;
        this. startY = fromY;
        this.endX = toX;
        this.endY = toY;
        this.currentX = fromX;
        this.currentY = fromY;
        this.duration = duration;
        this.time = 0.0f;
        this.active = true;
    }

    /**
     * Update animation
     * @param deltaTime Time since last update
     */
    public void update(float deltaTime) {
        if (!active) return;

        time += deltaTime;
        if (time >= duration) {
            active = false;
            time = duration;
            currentX = endX;
            currentY = endY;
        } else {
            float t = time / duration;
            float[] pos = Lerp.point(startX, startY, endX, endY, t);
            currentX = pos[0];
            currentY = pos[1];
        }
    }

    /**
     * Get current X position
     * @return Current X
     */
    public float getCurrentX() {
        return currentX;
    }

    /**
     * Get current Y position
     * @return Current Y
     */
    public float getCurrentY() {
        return currentY;
    }

    /**
     * Check if animation is active
     * @return true if active
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Check if animation is complete
     * @return true if complete
     */
    public boolean isComplete() {
        return !active && time >= duration;
    }
}