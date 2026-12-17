package kp.game.entity.components;

import com.badlogic.gdx.math.MathUtils;

public class PlayerStats {

    private float health;
    private float maxHealth;

    private float mana;
    private float maxMana;

    public PlayerStats(float maxHealth, float maxMana) {
        this.maxHealth = maxHealth;
        this.health = maxHealth;

        this.maxMana = maxMana;
        this.mana = maxMana;
    }

    // =========================
    // HEALTH
    // =========================

    public float getHealth() {
        return health;
    }

    public float getMaxHealth() {
        return maxHealth;
    }

    public void takeDamage(float damage) {
        health = MathUtils.clamp(
            health - damage,
            0f,
            maxHealth
        );
    }

    public void heal(float amount) {
        health = MathUtils.clamp(
            health + amount,
            0f,
            maxHealth
        );
    }

    public boolean isDead() {
        return health <= 0f;
    }


    // =========================
    // MANA
    // =========================

    public float getMana() {
        return mana;
    }

    public float getMaxMana() {
        return maxMana;
    }

    public boolean useMana(float amount) {

        if (mana < amount) {
            return false;
        }

        mana -= amount;

        return true;
    }

    public void restoreMana(float amount) {
        mana = MathUtils.clamp(
            mana + amount,
            0f,
            maxMana
        );
    }

    public boolean hasMana(float amount) {
        return mana >= amount;
    }
}
