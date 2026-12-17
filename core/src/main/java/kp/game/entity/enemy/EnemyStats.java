package kp.game.entity.enemy;

public class EnemyStats {

    private final int level;

    private float health;
    private final float maxHealth;

    private final float attackDamage;


    public EnemyStats(
        int level,
        float baseHealth,
        float baseDamage
    ) {

        this.level = level;

        // Level scaling
        this.maxHealth =
            baseHealth + ((level - 1) * 10f);

        this.health = maxHealth;

        this.attackDamage =
            baseDamage + ((level - 1) * 2f);
    }


    // ================================
    // DAMAGE
    // ================================

    public void takeDamage(float damage) {

        health -= damage;

        if (health < 0f) {
            health = 0f;
        }
    }


    // ================================
    // GETTERS
    // ================================

    public float getHealth() {
        return health;
    }


    public float getMaxHealth() {
        return maxHealth;
    }


    public float getAttackDamage() {
        return attackDamage;
    }


    public int getLevel() {
        return level;
    }


    public boolean isDead() {
        return health <= 0f;
    }
}
